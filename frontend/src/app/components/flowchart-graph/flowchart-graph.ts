import {
  Component,
  AfterViewInit,
  OnChanges,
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

interface Neighbor {
  id: string;
  name: string;
  weight: number;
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
export class FlowchartGraph implements AfterViewInit, OnChanges {
  @Input() center: NodeSelection | null = null;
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

  private readonly colorRamp = d3.interpolateRgb('#90C2E7', '#03045E');
  private readonly centerColor = '#03045E';
  private readonly centerSide = 170;
  private readonly edgeWidth = 3;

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
    this.viewReady = true;
    if (this.center != null) {
      this.loadGraph(this.center);
    } else {
      this.loadDefaultCenter();
    }
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['center'] && this.viewReady && this.center != null) {
      this.loadGraph(this.center);
    }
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

    this.zoomLayer = this.svg.append('g').attr('class', 'zoom-layer');

    this.zoomBehavior = d3
      .zoom<SVGSVGElement, unknown>()
      // Limit zoom-out (min 0.6) and zoom-in (max 2.5).
      .scaleExtent([0.6, 2.5])
      .on('zoom', (event) => {
        this.zoomLayer.attr('transform', event.transform.toString());
      });

    this.svg.call(this.zoomBehavior);
    this.centerView();
  }

  private dimensions(): { width: number; height: number } {
    const rect = this.graphContainer.nativeElement.getBoundingClientRect();
    return { width: rect.width || 800, height: rect.height || 600 };
  }

  private centerView(): void {
    const { width, height } = this.dimensions();
    this.svg
      .transition()
      .duration(300)
      .call(this.zoomBehavior.transform, d3.zoomIdentity.translate(width / 2, height / 2).scale(1));
  }

  private starString(rating: number): string {
    const filled = Math.max(0, Math.min(5, Math.round(rating)));
    return '★'.repeat(filled) + '☆'.repeat(5 - filled);
  }

  private render(center: NodeSelection): void {
    if (!this.svg) {
      return;
    }
    this.zoomLayer.selectAll('*').remove();

    const n = this.neighbors.length;
    const weights = this.neighbors.map((nb) => nb.weight);
    const minW = d3.min(weights) ?? 0;
    const maxW = d3.max(weights) ?? 1;

    const sideScale = d3.scaleLinear().domain([minW, maxW]).range([90, 140]);
    const radius = Math.max(300, 150 + n * 30);

    const nodes = this.neighbors.map((nb, i) => {
      const angle = (2 * Math.PI * i) / Math.max(n, 1) - Math.PI / 2;
      const side = minW === maxW ? 115 : sideScale(nb.weight);
      const t = minW === maxW ? 0.6 : (nb.weight - minW) / (maxW - minW);
      return {
        nb,
        x: radius * Math.cos(angle),
        y: radius * Math.sin(angle),
        side,
        fill: this.colorRamp(t),
        textColor: t > 0.5 ? '#ffffff' : '#03045E',
      };
    });

    // --- Edges (constant width, drawn first) ---
    const edges = this.zoomLayer.append('g').attr('class', 'edges');
    nodes.forEach((c) => {
      edges
        .append('line')
        .attr('x1', 0)
        .attr('y1', 0)
        .attr('x2', c.x)
        .attr('y2', c.y)
        .attr('stroke', '#0077B6')
        .attr('stroke-width', this.edgeWidth);

      // Label rotated to follow the link, sitting just above the line.
      let deg = (Math.atan2(c.y, c.x) * 180) / Math.PI;
      if (deg > 90) deg -= 180;
      else if (deg < -90) deg += 180;
      edges
        .append('text')
        .attr('transform', `translate(${c.x * 0.5}, ${c.y * 0.5}) rotate(${deg})`)
        .attr('text-anchor', 'middle')
        .attr('dy', -6)
        .attr('class', 'edge-label')
        .text(`${c.nb.weight} links`);
    });

    // --- Neighbor nodes ---
    nodes.forEach((c) => {
      const detail = this.neighborDetails.get(c.nb.id);
      const g = this.zoomLayer
        .append('g')
        .attr('class', 'node neighbor-node')
        .attr('transform', `translate(${c.x}, ${c.y})`)
        .style('cursor', 'pointer')
        .on('click', (event: MouseEvent) => {
          event.stopPropagation();
          this.focusNode(c.x, c.y);
          this.nodeSelected.emit({ type: this.neighborType, id: c.nb.id });
        });

      g.append('rect')
        .attr('x', -c.side / 2)
        .attr('y', -c.side / 2)
        .attr('width', c.side)
        .attr('height', c.side)
        .attr('rx', 16)
        .attr('fill', c.fill);

      const lines: TextLine[] = [{ text: c.nb.name, className: 'node-title', size: 16 }];
      if (detail) {
        lines.push({ text: this.starString(detail.ratingAvg), className: 'node-stars', size: 15 });
        lines.push({ text: `${detail.reviewCount} avis`, className: 'node-sub', size: 12 });
      }
      this.drawCenteredLines(g, lines, c.textColor, c.side - 16);
    });

    // --- Central node ---
    const name = this.centerDetail?.name ?? 'Center';
    const reviews = this.centerDetail?.reviewCount ?? 0;
    const rating = this.centerDetail?.ratingAvg ?? 0;
    const side = this.centerSide;
    const reviewLabel = `${reviews} avis`;

    const centerG = this.zoomLayer
      .append('g')
      .attr('class', 'node center-node')
      .attr('transform', 'translate(0, 0)')
      .style('cursor', 'pointer')
      .on('click', (event: MouseEvent) => {
        event.stopPropagation();
        this.focusNode(0, 0);
        this.nodeSelected.emit({ type: center.type, id: center.id });
      });

    centerG
      .append('rect')
      .attr('x', -side / 2)
      .attr('y', -side / 2)
      .attr('width', side)
      .attr('height', side)
      .attr('rx', 22)
      .attr('fill', this.centerColor);

    this.drawCenteredLines(
      centerG,
      [
        { text: name, className: 'school-name', size: 24 },
        { text: this.starString(rating), className: 'node-stars', size: 18 },
        { text: reviewLabel, className: 'school-sub', size: 14 },
      ],
      '#ffffff',
      side - 24,
    );

    this.centerView();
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
    const targetX = width * 0.32;
    const targetY = height * 0.5;
    const tx = targetX - k * x;
    const ty = targetY - k * y;
    this.svg
      .transition()
      .duration(500)
      .call(this.zoomBehavior.transform, d3.zoomIdentity.translate(tx, ty).scale(k));
  }
}
