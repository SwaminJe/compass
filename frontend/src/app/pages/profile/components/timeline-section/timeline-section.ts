import { Component, Input, OnChanges } from '@angular/core';
import { CommonModule } from '@angular/common';
import { SchoolEntry, CompanyEntry } from '../../../../models/profile.models';

interface TimelineItem {
  id: string;
  name: string;
  description: string;
  tags: string[];
  dateStart: string;
  dateEnd: string;
}

@Component({
  selector: 'app-timeline-section',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './timeline-section.html',
  styleUrl: './timeline-section.css',
})
export class TimelineSectionComponent implements OnChanges {
  @Input() title = '';
  @Input() items: SchoolEntry[] | CompanyEntry[] = [];
  @Input() type: 'school' | 'company' = 'school';

  timelineItems: TimelineItem[] = [];

  ngOnChanges(): void {
    if (this.type === 'school') {
      this.timelineItems = (this.items as SchoolEntry[]).map((s) => ({
        id: s.schoolId,
        name: s.schoolName,
        description: s.description,
        tags: s.domains,
        dateStart: s.dateStart,
        dateEnd: s.dateEnd,
      }));
    } else {
      this.timelineItems = (this.items as CompanyEntry[]).map((c) => ({
        id: c.companyId,
        name: c.companyName,
        description: c.description,
        tags: [c.sector],
        dateStart: c.dateStart,
        dateEnd: c.dateEnd,
      }));
    }
  }
}
