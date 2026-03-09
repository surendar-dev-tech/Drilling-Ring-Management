import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-settings',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="page-header">
      <h1>Settings</h1>
      <p>Application and account settings</p>
    </div>
    <div class="card">
      <p class="muted">Settings options will be available here.</p>
    </div>
  `,
  styles: [`
    .page-header { margin-bottom: 1.5rem; }
    .page-header h1 { margin: 0; }
    .page-header p { margin: 0.25rem 0 0 0; color: var(--text-secondary); }
    .muted { margin: 0; color: var(--text-secondary); }
  `],
})
export class SettingsComponent {}
