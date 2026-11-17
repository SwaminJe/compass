import {
  Component,
  AfterViewInit,
  OnChanges,
  OnDestroy,
  SimpleChanges,
  PLATFORM_ID,
  Inject,
  Input,
  Output,
  EventEmitter,
  ViewChild,
  ElementRef,
  signal,
} from '@angular/core';
import { isPlatformBrowser } from '@angular/common';
import { forkJoin, of, Observable } from 'rxjs';
import * as d3 from 'd3';
import {
  GraphEntityService,
  SendsInternsResponse,
  SchoolResponse,
  CompanyResponse,
} from '../../services/graph-entity';
import { SearchService, SearchType } from '../../services/search';

export interface NodeSelection {
  type: 'SCHOOL' | 'COMPANY';
  id: string;
}

type EntityDetail = SchoolResponse | CompanyResponse;

// Static sample graph: renders without any API call (used on the landing page).
export interface DemoGraph {
  center: EntityDetail & { type: NodeSelection['type'] };
  neighbors: EntityDetail[];
}

interface Neighbor {
  id: string;
  name: string;
  weight: number;
}

interface GraphNode extends d3.SimulationNodeDatum {
  id: string;
  type: NodeSelection['type'];
  isCenter: boolean;
  nb: Neighbor | null;
  side: number;
  radius: number;
  // Gradient stops, light (top-left) to dark (bottom-right).
  gradient: [string, string];
  gradientId: string;
  textColor: string;
  // Resting position the node is gently pulled back to.
  homeX: number;
  homeY: number;
}

interface TextLine {
  text: string;
  className: string;
  size: number;
}

@Component({
  selector: 'app-flowchart-graph',
  imports: [],
  templateUrl: './flowchart-graph.html',
  styleUrl: './flowchart-graph.css',
})
export class FlowchartGraph implements AfterViewInit, OnChanges, OnDestroy {
  @Input() center: NodeSelection | null = null;
  @Input() selected: NodeSelection | null = null;
  @Input() demo: DemoGraph | null = null;
  @Output() nodeSelected = new EventEmitter<NodeSelection>();

  @ViewChild('graphContainer') graphContainer!: ElementRef<HTMLElement>;

  loading = signal(false);
  hasGraph = signal(false);

  private neighbors: Neighbor[] = [];
  private neighborType: NodeSelection['type'] = 'COMPANY';
  private centerDetail: EntityDetail | null = null;
  private centerType: NodeSelection['type'] = 'SCHOOL';
  private neighborDetails = new Map<string, EntityDetail>();
  private viewReady = false;

  private svg!: d3.Selection<SVGSVGElement, unknown, null, undefined>;
  private zoomLayer!: d3.Selection<SVGGElement, unknown, null, undefined>;
  private zoomBehavior!: d3.ZoomBehavior<SVGSVGElement, unknown>;
  private simulation: d3.Simulation<GraphNode, undefined> | null = null;
  private nodeGroups: d3.Selection<SVGGElement, GraphNode, SVGGElement, unknown> | null = null;
  private graphNodes: GraphNode[] = [];
  // Node currently reachable with Tab (roving tabindex) and used as the
  // starting point for keyboard navigation.
  private activeNode: GraphNode | null = null;
  // Prefix for SVG ids (filters, gradients) so they never clash with other SVGs on the page.
  private readonly uid = `fg-${Math.random().toString(36).slice(2, 8)}`;

  private readonly colorRamp = d3.interpolateRgb('#90C2E7', '#03045E');
  private readonly centerGradient: [string, string] = ['#0077B6', '#03045E'];
  private readonly centerSide = 170;
  private readonly edgeWidth = 3;
  // Extra gap (px) around nodes inside which they start repelling each other.
  private readonly magnetRange = 45;
  private readonly magnetStrength = 0.6;
  private readonly anchorStrength = 0.06;

  constructor(
    @Inject(PLATFORM_ID) private platformId: object,
    private graphService: GraphEntityService,
    private searchService: SearchService,
  ) {}

  ngAfterViewInit(): void {
    if (!isPlatformBrowser(this.platformId)) {
      return;
    }
    this.initSvg();
    document.addEventListener('keydown', this.onKeydown);
    this.viewReady = true;
    if (this.demo) {
      this.loadDemo(this.demo);
    } else if (this.center != null) {
      this.loadGraph(this.center);
    } else {
      this.loadDefaultCenter();
    }
  }

  ngOnDestroy(): void {
    this.simulation?.stop();
    if (isPlatformBrowser(this.platformId)) {
      document.removeEventListener('keydown', this.onKeydown);
    }
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['center'] && this.viewReady && this.center != null) {
      this.loadGraph(this.center);
    }
    if (changes['selected'] && this.viewReady) {
      this.updateSelection();
    }
  }

  private loadDemo(demo: DemoGraph): void {
    const center: NodeSelection = { type: demo.center.type, id: demo.center.id };
    this.centerType = center.type;
    this.neighborType = center.type === 'SCHOOL' ? 'COMPANY' : 'SCHOOL';
    this.centerDetail = demo.center;
    this.neighbors = demo.neighbors.map((d) => ({ id: d.id, name: d.name, weight: 1 }));
    this.neighborDetails.clear();
    demo.neighbors.forEach((d) => this.neighborDetails.set(d.id, d));
    this.finishRender(center);
  }

  private loadDefaultCenter(): void {
    this.loading.set(true);
    this.searchService.search('EPITA', SearchType.SCHOOL).subscribe({
      next: (results) => {
        const epita = results.find((r) => r.type.toUpperCase() === 'SCHOOL') ?? results[0];
        if (epita) {
          this.loadGraph({ type: 'SCHOOL', id: epita.id });
        } else {
          this.loading.set(false);
        }
      },
      error: (err) => {
        console.error('Failed to resolve default center:', err);
        this.loading.set(false);
      },
    });
  }

  private loadGraph(center: NodeSelection): void {
    this.loading.set(true);
    this.centerType = center.type;
    this.neighborType = center.type === 'SCHOOL' ? 'COMPANY' : 'SCHOOL';

    const links$: Observable<SendsInternsResponse[]> =
      center.type === 'SCHOOL'
        ? this.graphService.getSchoolLinks(center.id)
        : this.graphService.getCompanyLinks(center.id);
    const detail$: Observable<EntityDetail> =
      center.type === 'SCHOOL'
        ? this.graphService.getSchool(center.id)
        : this.graphService.getCompany(center.id);

    forkJoin({ links: links$, detail: detail$ }).subscribe({
      next: ({ links, detail }) => {
        this.centerDetail = detail;
        this.neighbors = (links ?? []).map((l) =>
          center.type === 'SCHOOL'
            ? { id: l.companyId, name: l.companyName, weight: l.weight }
            : { id: l.schoolId, name: l.schoolName, weight: l.weight },
        );
        this.fetchNeighborsThenRender(center);
      },
      error: (err) => {
        console.error('Failed to load graph data:', err);
        this.loading.set(false);
      },
    });
  }

  private fetchNeighborsThenRender(center: NodeSelection): void {
    const requests = this.neighbors.map((nb) =>
      this.neighborType === 'COMPANY'
        ? this.graphService.getCompany(nb.id)
        : this.graphService.getSchool(nb.id),
    );
    const source = requests.length ? forkJoin(requests) : of([] as EntityDetail[]);
    source.subscribe({
      next: (details) => {
        this.neighborDetails.clear();
        details.forEach((d) => this.neighborDetails.set(d.id, d));
        this.finishRender(center);
      },
      error: (err) => {
        console.error('Failed to load neighbor details:', err);
        this.neighborDetails.clear();
        this.finishRender(center);
      },
    });
  }

  private finishRender(center: NodeSelection): void {
    this.loading.set(false);
    this.hasGraph.set(true);
    this.render(center);
  }

  private initSvg(): void {
    const host = this.graphContainer.nativeElement;
    this.svg = d3
      .select(host)
      .append('svg')
      .attr('width', '100%')
      .attr('height', '100%')
      .attr('class', 'graph-svg');

    this.initDefs();
    this.zoomLayer = this.svg.append('g').attr('class', 'zoom-layer');

    this.zoomBehavior = d3
      .zoom<SVGSVGElement, unknown>()
      // Limit zoom-out (min 0.2) and zoom-in (max 2.5).
      .scaleExtent([0.2, 2.5])
      // In demo mode the graph sits inside a scrolling page: keep the mouse
      // wheel for page scroll and only zoom with ctrl + wheel.
      .filter((event) => {
        if (event.type === 'wheel') {
          return !this.demo || event.ctrlKey;
        }
        return !event.ctrlKey && !event.button;
      })
      .on('zoom', (event) => {
        this.zoomLayer.attr('transform', event.transform.toString());
      });

    this.svg.call(this.zoomBehavior);
    this.centerView();
  }

  // Shared SVG effects: soft drop shadow and a subtle glossy sheen overlay.
  private initDefs(): void {
    const defs = this.svg.append('defs');

    defs
      .append('filter')
      .attr('id', `${this.uid}-shadow`)
      .attr('x', '-50%')
      .attr('y', '-50%')
      .attr('width', '200%')
      .attr('height', '200%')
      .append('feDropShadow')
      .attr('dx', 0)
      .attr('dy', 10)
      .attr('stdDeviation', 12)
      .attr('flood-color', '#03045E')
      .attr('flood-opacity', 0.28);

    const sheen = defs
      .append('linearGradient')
      .attr('id', `${this.uid}-sheen`)
      .attr('x1', 0)
      .attr('y1', 0)
      .attr('x2', 0)
      .attr('y2', 1);
    sheen
      .append('stop')
      .attr('offset', '0%')
      .attr('stop-color', '#ffffff')
      .attr('stop-opacity', 0.1);
    sheen
      .append('stop')
      .attr('offset', '45%')
      .attr('stop-color', '#ffffff')
      .attr('stop-opacity', 0.02);
    sheen
      .append('stop')
      .attr('offset', '100%')
      .attr('stop-color', '#ffffff')
      .attr('stop-opacity', 0);
  }

  private dimensions(): { width: number; height: number } {
    const rect = this.graphContainer.nativeElement.getBoundingClientRect();
    return { width: rect.width || 800, height: rect.height || 600 };
  }

  private centerView(): void {
    const { width, height } = this.dimensions();
    const scale = this.demo ? this.fitScale(width, height) : 1;
    this.svg
      .transition()
      .duration(300)
      .call(
        this.zoomBehavior.transform,
        d3.zoomIdentity.translate(width / 2, height / 2).scale(scale),
      );
  }

  // Scale that makes the whole graph fit in the container (never zooms in).
  private fitScale(width: number, height: number): number {
    const box = this.zoomLayer.node()?.getBBox();
    if (!box || !box.width || !box.height) {
      return 1;
    }
    const halfW = Math.max(Math.abs(box.x), Math.abs(box.x + box.width));
    const halfH = Math.max(Math.abs(box.y), Math.abs(box.y + box.height));
    return Math.min(1, (0.92 * width) / (2 * halfW), (0.92 * height) / (2 * halfH));
  }

  private starString(rating: number): string {
    const filled = Math.max(0, Math.min(5, Math.round(rating)));
    return '★'.repeat(filled) + '☆'.repeat(5 - filled);
  }

  private render(center: NodeSelection): void {
    if (!this.svg) {
      return;
    }
    this.simulation?.stop();
    this.zoomLayer.selectAll('*').remove();

    const n = this.neighbors.length;
    const reviewCounts = this.neighbors.map(
      (nb) => this.neighborDetails.get(nb.id)?.reviewCount ?? 0,
    );
    const minR = d3.min(reviewCounts) ?? 0;
    const maxR = d3.max(reviewCounts) ?? 1;

    const sideScale = d3.scaleLinear().domain([minR, maxR]).range([90, 140]);
    const unitRadius = Math.max(150, 90 + n * 14);

    const neighborNodes: GraphNode[] = this.neighbors.map((nb, i) => {
      const baseAngle = (2 * Math.PI * i) / Math.max(n, 1) - Math.PI / 2;
      // Small jitter so the layout doesn't look too mechanical, while still
      // reading as two rings with every other node further out.
      const angle = baseAngle + (Math.random() - 0.5) * 0.12;
      // Alternate distance from center: even index = 1 unit, odd index = 1.8 units.
      // With an odd count the last node would otherwise land at the same
      // distance as index 0, right next to it around the circle — use the
      // midpoint radius there to break that seam collision.
      const isOddSeam = n % 2 === 1 && i === n - 1;
      const baseFactor = isOddSeam ? 1.25 : i % 2 === 0 ? 1 : 1.5;
      const radius = unitRadius * baseFactor * (1 + (Math.random() - 0.5) * 0.1);
      const reviewCount = reviewCounts[i];
      const side = minR === maxR ? 115 : sideScale(reviewCount);
      const t = minR === maxR ? 0.6 : (reviewCount - minR) / (maxR - minR);
      const x = radius * Math.cos(angle);
      const y = radius * Math.sin(angle);
      const base = this.colorRamp(t);
      return {
        id: nb.id,
        type: this.neighborType,
        isCenter: false,
        nb,
        x,
        y,
        homeX: x,
        homeY: y,
        side,
        radius: side * 0.6,
        gradient: [
          d3.color(base)!.brighter(0.25).formatHex(),
          d3.interpolateRgb(base, '#03045E')(0.18),
        ],
        gradientId: `${this.uid}-grad-${i}`,
        textColor: t > 0.3 ? '#ffffff' : '#03045E',
      };
    });

    const centerNode: GraphNode = {
      id: center.id,
      type: center.type,
      isCenter: true,
      nb: null,
      x: 0,
      y: 0,
      homeX: 0,
      homeY: 0,
      side: this.centerSide,
      radius: this.centerSide * 0.6,
      gradient: this.centerGradient,
      gradientId: `${this.uid}-grad-center`,
      textColor: '#ffffff',
    };

    const allNodes = [...neighborNodes, centerNode];

    // --- Per-node diagonal gradients ---
    this.zoomLayer
      .append('defs')
      .selectAll('linearGradient')
      .data(allNodes)
      .join('linearGradient')
      .attr('id', (d) => d.gradientId)
      .attr('x1', 0)
      .attr('y1', 0)
      .attr('x2', 1)
      .attr('y2', 1)
      .call((grad) => {
        grad
          .append('stop')
          .attr('offset', '0%')
          .attr('stop-color', (d) => d.gradient[0]);
        grad
          .append('stop')
          .attr('offset', '100%')
          .attr('stop-color', (d) => d.gradient[1]);
      });

    // --- Edges (constant width, drawn first) ---
    const edges = this.zoomLayer
      .append('g')
      .attr('class', 'edges')
      .selectAll<SVGLineElement, GraphNode>('line')
      .data(neighborNodes)
      .join('line')
      .attr('stroke', '#0077B6')
      .attr('stroke-opacity', 0.45)
      .attr('stroke-linecap', 'round')
      .attr('stroke-width', this.edgeWidth);

    // --- Neighbor nodes ---
    const neighborGroups = this.zoomLayer
      .append('g')
      .attr('class', 'neighbors')
      .selectAll<SVGGElement, GraphNode>('g.neighbor-node')
      .data(neighborNodes)
      .join('g')
      .attr('class', 'node neighbor-node')
      .style('cursor', 'pointer')
      .on('click', (event: MouseEvent, d) => {
        event.stopPropagation();
        this.selectNode(d, event.currentTarget as SVGGElement);
      });

    neighborGroups.each((d, i, groups) => {
      const g = d3.select<SVGGElement, unknown>(groups[i]);
      const detail = this.neighborDetails.get(d.id);
      const lines: TextLine[] = [{ text: d.nb?.name ?? '', className: 'node-title', size: 16 }];
      if (detail) {
        lines.push({ text: this.starString(detail.ratingAvg), className: 'node-stars', size: 15 });
        lines.push({ text: `${detail.reviewCount} avis`, className: 'node-sub', size: 12 });
      }
      this.drawNode(g, d, 18, lines, d.side - 16);
    });

    // --- Central node ---
    const name = this.centerDetail?.name ?? '';
    const reviews = this.centerDetail?.reviewCount ?? 0;
    const rating = this.centerDetail?.ratingAvg ?? 0;
    const side = this.centerSide;

    const centerG = this.zoomLayer
      .selectAll<SVGGElement, GraphNode>('g.center-node')
      .data([centerNode])
      .join('g')
      .attr('class', 'node center-node')
      .style('cursor', 'pointer')
      .on('click', (event: MouseEvent, d) => {
        event.stopPropagation();
        this.selectNode(d, event.currentTarget as SVGGElement);
      });

    this.drawNode(
      d3.select<SVGGElement, unknown>(centerG.node()!),
      centerNode,
      24,
      [
        { text: name, className: 'school-name', size: 24 },
        { text: this.starString(rating), className: 'node-stars', size: 18 },
        { text: `${reviews} avis`, className: 'school-sub', size: 14 },
      ],
      side - 24,
    );

    // --- Physics: soft anchors + magnetic repulsion ---
    const simulation = d3
      .forceSimulation<GraphNode>(allNodes)
      .velocityDecay(0.3)
      .alpha(0.6)
      .force('anchorX', d3.forceX<GraphNode>((d) => d.homeX).strength(this.anchorStrength))
      .force('anchorY', d3.forceY<GraphNode>((d) => d.homeY).strength(this.anchorStrength))
      .force('magnet', this.magneticForce(allNodes));
    this.simulation = simulation;

    const nodeGroups = this.zoomLayer.selectAll<SVGGElement, GraphNode>('g.node');
    this.nodeGroups = nodeGroups;
    this.graphNodes = allNodes;
    this.activeNode = centerNode;
    nodeGroups
      .attr('role', 'button')
      .attr('aria-label', (d) => (d.isCenter ? name : (d.nb?.name ?? '')))
      .attr('tabindex', (d) => (d === centerNode ? 0 : -1));
    this.updateSelection();
    const ticked = () => {
      nodeGroups.attr('transform', (d) => `translate(${d.x ?? 0}, ${d.y ?? 0})`);
      edges
        .attr('x1', centerNode.x ?? 0)
        .attr('y1', centerNode.y ?? 0)
        .attr('x2', (d) => d.x ?? 0)
        .attr('y2', (d) => d.y ?? 0);
    };
    simulation.on('tick', ticked);
    ticked();

    // --- Drag ---
    const drag = d3
      .drag<SVGGElement, GraphNode>()
      // Small moves still count as a click (select node).
      .clickDistance(4)
      .on('start', (event, d) => {
        if (!event.active) simulation.alphaTarget(0.3).restart();
        d.fx = d.x;
        d.fy = d.y;
        nodeGroups.filter((n) => n === d).raise();
        this.graphContainer.nativeElement.classList.add('dragging');
      })
      .on('drag', (event, d) => {
        d.fx = event.x;
        d.fy = event.y;
      })
      .on('end', (event, d) => {
        if (!event.active) simulation.alphaTarget(0);
        // The dropped node stays where it was released; others drift back home.
        d.homeX = d.fx ?? d.homeX;
        d.homeY = d.fy ?? d.homeY;
        d.fx = null;
        d.fy = null;
        this.graphContainer.nativeElement.classList.remove('dragging');
      });

    nodeGroups.call(drag);

    this.centerView();
  }

  // Node body (gradient + shadow + glossy sheen + text) and its hidden
  // white border trace, which only shows when a click plays it.
  private drawNode(
    g: d3.Selection<SVGGElement, unknown, null, undefined>,
    d: GraphNode,
    rx: number,
    lines: TextLine[],
    maxTextWidth: number,
  ): void {
    const half = d.side / 2;
    const body = g.append('g').attr('class', 'node-body');
    const bodyRect = (cls: string) =>
      body
        .append('rect')
        .attr('class', cls)
        .attr('x', -half)
        .attr('y', -half)
        .attr('width', d.side)
        .attr('height', d.side)
        .attr('rx', rx);

    bodyRect('node-bg')
      .attr('fill', `url(#${d.gradientId})`)
      .attr('filter', `url(#${this.uid}-shadow)`);
    bodyRect('node-sheen').attr('fill', `url(#${this.uid}-sheen)`);
    this.drawCenteredLines(body, lines, d.textColor, maxTextWidth);

    // White trace drawn on the node's edge, hidden until a click plays it once.
    // pathLength=100 lets the animation ignore the node's real size.
    const inset = 1.5;
    g.append('rect')
      .attr('class', 'node-trace')
      .attr('x', -half + inset)
      .attr('y', -half + inset)
      .attr('width', d.side - inset * 2)
      .attr('height', d.side - inset * 2)
      .attr('rx', rx - inset)
      .attr('pathLength', 100);
  }

  /** Resets pan/zoom so the whole graph is centered again. */
  resetView(): void {
    if (this.svg) {
      this.centerView();
    }
  }

  // ← / → cycle through nodes (center, then neighbors clockwise).
  // Tab / Shift+Tab do the same but let focus leave the graph at either end.
  // Arrows also work when nothing on the page has focus.
  // Bound by hand (not @HostListener): Angular's dev-server HMR can swap in a
  // stale component definition that silently drops host listeners.
  private readonly onKeydown = (event: KeyboardEvent): void => {
    if (
      !this.nodeGroups ||
      !this.graphNodes.length ||
      event.altKey ||
      event.ctrlKey ||
      event.metaKey
    ) {
      return;
    }
    const active = document.activeElement;
    const inGraph = this.graphContainer.nativeElement.contains(active);
    const pageIdle = active == null || active === document.body;

    if ((event.key === 'ArrowRight' || event.key === 'ArrowLeft') && (inGraph || pageIdle)) {
      event.preventDefault();
      this.stepFocus(event.key === 'ArrowRight' ? 1 : -1, true);
    } else if (event.key === 'Tab' && inGraph) {
      if (this.stepFocus(event.shiftKey ? -1 : 1, false)) {
        event.preventDefault();
      }
    }
  };

  // Moves to the next/previous node. Returns false when `wrap` is off and
  // there is no node in that direction.
  private stepFocus(delta: number, wrap: boolean): boolean {
    const order = this.navigationOrder();
    const current = this.activeNode ? order.indexOf(this.activeNode) : -1;
    let next = current + delta;
    if (next < 0 || next >= order.length) {
      if (!wrap) return false;
      next = (next + order.length) % order.length;
    }
    this.selectNode(order[next]);
    return true;
  }

  // Center first, then neighbors clockwise starting from the top, based on
  // live positions so the order follows nodes the user dragged around.
  private navigationOrder(): GraphNode[] {
    const center = this.graphNodes.find((n) => n.isCenter);
    const cx = center?.x ?? 0;
    const cy = center?.y ?? 0;
    const angle = (n: GraphNode) => {
      const a = Math.atan2((n.y ?? 0) - cy, (n.x ?? 0) - cx) + Math.PI / 2;
      return a < 0 ? a + 2 * Math.PI : a;
    };
    const neighbors = this.graphNodes
      .filter((n) => !n.isCenter)
      .sort((a, b) => angle(a) - angle(b));
    return center ? [center, ...neighbors] : neighbors;
  }

  // Shared by click and keyboard: focus, feedback animation, pan, open details.
  private selectNode(d: GraphNode, el?: SVGGElement): void {
    const nodeEl = el ?? this.nodeGroups?.filter((n) => n === d).node();
    if (!nodeEl) return;
    this.activeNode = d;
    this.nodeGroups?.attr('tabindex', (n) => (n === d ? 0 : -1));
    nodeEl.focus({ preventScroll: true });
    this.pulse(nodeEl);
    this.focusNode(d.x ?? 0, d.y ?? 0);
    this.nodeSelected.emit({ type: d.type, id: d.id });
  }

  private updateSelection(): void {
    const sel = this.selected;
    this.nodeGroups?.classed(
      'selected',
      (d) => sel != null && d.id === sel.id && d.type === sel.type,
    );
  }

  // Click feedback: quick squash-and-bounce, and a white segment
  // that runs once around the node's border before fading out.
  private pulse(nodeEl: SVGGElement): void {
    if (window.matchMedia('(prefers-reduced-motion: reduce)').matches) {
      return;
    }
    nodeEl
      .querySelector<SVGGElement>('.node-body')
      ?.animate(
        [
          { transform: 'scale(1)' },
          { transform: 'scale(0.95)', offset: 0.3 },
          { transform: 'scale(1.03)', offset: 0.7 },
          { transform: 'scale(1)' },
        ],
        { duration: 380, easing: 'ease-out' },
      );

    const trace = nodeEl.querySelector<SVGRectElement>('.node-trace');
    trace?.getAnimations().forEach((a) => a.cancel());
    trace?.animate(
      [
        { strokeDashoffset: 0, opacity: 0 },
        { opacity: 1, offset: 0.1 },
        { opacity: 1, offset: 0.85 },
        { strokeDashoffset: -100, opacity: 0 },
      ],
      { duration: 900, easing: 'ease-in-out' },
    );
  }

  // Pushes nodes apart when they come within `magnetRange` of each other.
  // The push grows as they get closer, and bigger nodes move less.
  // Pinned nodes (being dragged) are treated as immovable.
  private magneticForce(nodes: GraphNode[]): d3.Force<GraphNode, undefined> {
    const range = this.magnetRange;
    const strength = this.magnetStrength;
    return (alpha: number) => {
      for (let i = 0; i < nodes.length; i++) {
        const a = nodes[i];
        for (let j = i + 1; j < nodes.length; j++) {
          const b = nodes[j];
          let dx = (b.x ?? 0) - (a.x ?? 0);
          let dy = (b.y ?? 0) - (a.y ?? 0);
          let dist = Math.hypot(dx, dy);
          if (dist < 1e-6) {
            dx = Math.random() - 0.5;
            dy = Math.random() - 0.5;
            dist = Math.hypot(dx, dy);
          }
          const reach = a.radius + b.radius + range;
          if (dist >= reach) continue;

          // 0 at the edge of the field, 1 when centers overlap.
          const closeness = (reach - dist) / reach;
          const push = (reach - dist) * closeness * strength * alpha;
          const ux = (dx / dist) * push;
          const uy = (dy / dist) * push;

          const aPinned = a.fx != null;
          const bPinned = b.fx != null;
          if (aPinned && bPinned) continue;
          const ma = a.side * a.side;
          const mb = b.side * b.side;
          const wa = aPinned ? 0 : bPinned ? 1 : mb / (ma + mb);
          const wb = bPinned ? 0 : aPinned ? 1 : ma / (ma + mb);

          a.vx = (a.vx ?? 0) - ux * wa;
          a.vy = (a.vy ?? 0) - uy * wa;
          b.vx = (b.vx ?? 0) + ux * wb;
          b.vy = (b.vy ?? 0) + uy * wb;
        }
      }
    };
  }

  // Stacks lines centered both vertically and horizontally around (0,0).
  // If maxWidth is given, lines wider than it get their font-size shrunk to fit.
  private drawCenteredLines(
    g: d3.Selection<SVGGElement, unknown, null, undefined>,
    lines: TextLine[],
    fill: string,
    maxWidth?: number,
  ): void {
    const gap = 4;
    const heights = lines.map((l) => l.size * 1.2);
    const total = heights.reduce((a, b) => a + b, 0) + gap * (lines.length - 1);
    let y = -total / 2;
    lines.forEach((line, i) => {
      const h = heights[i];
      const text = g
        .append('text')
        .attr('x', 0)
        .attr('y', y + h / 2)
        .attr('text-anchor', 'middle')
        .attr('dominant-baseline', 'central')
        .attr('fill', fill)
        .attr('class', line.className)
        .style('font-size', `${line.size}px`)
        .text(line.text);

      if (maxWidth) {
        const node = text.node();
        const actualWidth = node?.getComputedTextLength() ?? 0;
        if (actualWidth > maxWidth) {
          const scaledSize = Math.max(line.size * (maxWidth / actualWidth), line.size * 0.5);
          text.style('font-size', `${scaledSize}px`);
        }
      }

      y += h + gap;
    });
  }

  private focusNode(x: number, y: number): void {
    const { width, height } = this.dimensions();
    const k = 1.3;
    // The entity card covers the right side on the main page; demo has none.
    const targetX = width * (this.demo ? 0.5 : 0.32);
    const targetY = height * 0.5;
    const tx = targetX - k * x;
    const ty = targetY - k * y;
    this.svg
      .transition()
      .duration(500)
      .call(this.zoomBehavior.transform, d3.zoomIdentity.translate(tx, ty).scale(k));
  }
}
