import { ComponentFixture, TestBed } from '@angular/core/testing';

import { IconSwitchButton } from './icon-switch-button';

describe('IconSwitchButton', () => {
  let component: IconSwitchButton;
  let fixture: ComponentFixture<IconSwitchButton>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [IconSwitchButton]
    })
    .compileComponents();

    fixture = TestBed.createComponent(IconSwitchButton);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
