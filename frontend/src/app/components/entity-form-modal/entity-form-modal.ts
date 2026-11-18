import {
  Component,
  EventEmitter,
  Input,
  OnChanges,
  Output,
  SimpleChanges,
  signal,
} from '@angular/core';
import { FormsModule } from '@angular/forms';
import {
  AdminEntityRecord,
  AdminEntityInput,
  SchoolAdminRecord,
  CompanyAdminRecord,
} from '../../services/backoffice-entities';
export interface EntityFormSaveEvent {
  mode: 'add' | 'edit';
  id?: string;
  record: AdminEntityInput;
}

@Component({
  selector: 'app-entity-form-modal',
  imports: [FormsModule],
  templateUrl: './entity-form-modal.html',
  styleUrl: './entity-form-modal.css',
})
export class EntityFormModal implements OnChanges {
  @Input() mode: 'add' | 'edit' = 'add';
  @Input() record: AdminEntityRecord | null = null;
  @Input() saving = false;
  @Input() errorMessage: string | null = null;
  @Output() close = new EventEmitter<void>();
  @Output() save = new EventEmitter<EntityFormSaveEvent>();

  entityType = signal<'SCHOOL' | 'COMPANY'>('SCHOOL');
  name = signal('');
  city = signal('');
  description = signal('');
  keyPointsText = signal('');
  image = signal('');

  domainsText = signal('');

  sector = signal('');
  siren = signal('');
  validated = signal(false);

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['record'] || changes['mode']) {
      this.populateForm();
    }
  }

  get isSchool(): boolean {
    return this.entityType() === 'SCHOOL';
  }

  get canSave(): boolean {
    return this.name().trim().length > 0 && this.city().trim().length > 0;
  }

  setEntityType(type: 'SCHOOL' | 'COMPANY'): void {
    this.entityType.set(type);
  }

  onCancel(): void {
    this.close.emit();
  }

  onSave(): void {
    if (!this.canSave || this.saving) {
      return;
    }
    const keyPoints = this.splitList(this.keyPointsText());
    const base = {
      name: this.name().trim(),
      city: this.city().trim(),
      description: this.description().trim(),
      keyPoints,
      image: this.image().trim() || null,
    };

    let record: AdminEntityInput;

    if (this.isSchool) {
      const schoolRecord: Omit<SchoolAdminRecord, 'id'> = {
        type: 'SCHOOL',
        ...base,
        domains: this.splitList(this.domainsText()),
      };
      record = schoolRecord;
    } else {
      const companyRecord: Omit<CompanyAdminRecord, 'id'> = {
        type: 'COMPANY',
        ...base,
        sector: this.sector().trim(),
        siren: this.siren().trim(),
        validated: this.validated(),
      };
      record = companyRecord;
    }

    this.save.emit({
      mode: this.mode,
      id: this.record?.id,
      record,
    });
  }

  private populateForm(): void {
    if (this.mode === 'edit' && this.record) {
      this.entityType.set(this.record.type);
      this.name.set(this.record.name);
      this.city.set(this.record.city);
      this.description.set(this.record.description);
      this.keyPointsText.set(this.record.keyPoints.join(', '));
      this.image.set(this.record.image ?? '');
      if (this.record.type === 'SCHOOL') {
        this.domainsText.set(this.record.domains.join(', '));
      } else {
        this.sector.set(this.record.sector);
        this.siren.set(this.record.siren);
        this.validated.set(this.record.validated);
      }
    } else {
      this.entityType.set('SCHOOL');
      this.name.set('');
      this.city.set('');
      this.description.set('');
      this.keyPointsText.set('');
      this.image.set('');
      this.domainsText.set('');
      this.sector.set('');
      this.siren.set('');
      this.validated.set(false);
    }
  }

  private splitList(value: string): string[] {
    return value
      .split(',')
      .map((v) => v.trim())
      .filter((v) => v.length > 0);
  }
}
