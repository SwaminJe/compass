import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-icon-switch-button',
  imports: [CommonModule],
  templateUrl: './icon-switch-button.html',
  styleUrl: './icon-switch-button.css',
})
export class IconSwitchButton {
  viewState: string = 'graph';

  toggleViewState(): void {
    this.viewState = this.viewState === 'graph' ? 'list' : 'graph';
  }
}
