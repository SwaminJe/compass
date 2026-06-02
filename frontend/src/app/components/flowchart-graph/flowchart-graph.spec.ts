import { ComponentFixture, TestBed } from '@angular/core/testing';

import { FlowchartGraph } from './flowchart-graph';

describe('FlowchartGraph', () => {
  let component: FlowchartGraph;
  let fixture: ComponentFixture<FlowchartGraph>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [FlowchartGraph]
    })
    .compileComponents();

    fixture = TestBed.createComponent(FlowchartGraph);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
