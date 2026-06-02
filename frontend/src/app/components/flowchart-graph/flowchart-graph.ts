import { Component, AfterViewInit, PLATFORM_ID, Inject } from '@angular/core';
import { isPlatformBrowser } from '@angular/common';
import mermaid from 'mermaid';

@Component({
  selector: 'app-flowchart-graph',
  imports: [],
  templateUrl: './flowchart-graph.html',
  styleUrl: './flowchart-graph.css',
})
export class FlowchartGraph implements AfterViewInit {
  constructor(@Inject(PLATFORM_ID) private platformId: object) {}

  ngAfterViewInit() {
    if (isPlatformBrowser(this.platformId)) {
      mermaid.initialize({
        startOnLoad: true,
        theme: 'default',
        fontFamily: 'Poppins, sans-serif',
        darkMode: true,
      });
      mermaid.run();
    }
  }

  items = ['Start', 'Validate', 'Save', 'Done'];
  centralNode = 'CENTRAL';

  get mermaidDefinition(): string {
    const lines = ['flowchart TD'];

    const ids = this.items.map((_, index) => `N${index + 1}`);

    this.items.forEach((label, index) => {
      lines.push(`${ids[index]}[${label}]`);
    });

    for (let index = 0; index < ids.length / 2; index++) {
      lines.push(`${this.centralNode} --- ${ids[index]}`);
    }

    for (let index = ids.length / 2; index < ids.length; index++) {
      lines.push(`${ids[index]} --- ${this.centralNode}`);
    }

    for (let index = 0; index < ids.length; index++) {
      lines.push(`click ${ids[index]} "https://google.com"`);
    }

    for (let index = 0; index < ids.length; index++) {
      lines.push(
        `style ${ids[index]} fill:#03045E,color:#fff,stroke-width:0px,rx:10px,font-size:1.6rem`,
      );
    }

    lines.push(
      `style ${this.centralNode} fill:#0077B6,color:#fff,stroke-width:0px,rx:10px,font-size:1.6rem`,
    );

    return lines.join('\n');
  }
}
