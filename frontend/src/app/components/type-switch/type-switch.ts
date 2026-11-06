import { Component, EventEmitter, Input, Output } from '@angular/core';
import { SegmentedSwitch, SwitchOption } from '../segmented-switch/segmented-switch';

export type EntityTypeFilter = 'ALL' | 'School' | 'Company';

@Component({
  selector: 'app-type-switch',
  imports: [SegmentedSwitch],
  templateUrl: './type-switch.html',
})
export class TypeSwitch {
  @Input() value: EntityTypeFilter = 'ALL';
  @Output() valueChange = new EventEmitter<EntityTypeFilter>();

  readonly options: SwitchOption<EntityTypeFilter>[] = [
    { value: 'ALL', label: 'Tout' },
    { value: 'School', label: 'Écoles' },
    { value: 'Company', label: 'Entreprises' },
  ];
}
