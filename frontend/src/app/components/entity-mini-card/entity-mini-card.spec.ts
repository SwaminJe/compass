import { ComponentFixture, TestBed } from '@angular/core/testing';

import { EntityMiniCard } from './entity-mini-card';

describe('EntityMiniCard', () => {
  let component: EntityMiniCard;
  let fixture: ComponentFixture<EntityMiniCard>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [EntityMiniCard]
    })
    .compileComponents();

    fixture = TestBed.createComponent(EntityMiniCard);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
