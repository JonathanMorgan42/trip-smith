// confirm-dialog.component.ts
import { Component, Input } from '@angular/core';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

@Component({
  selector: 'app-confirm-dialog',
  template: `
    <div class="modal-header">
      <h4 class="modal-title">Add Location to Trip</h4>
      <button type="button" class="btn-close" aria-label="Close" (click)="modal.dismiss()"></button>
    </div>
    <div class="modal-body">
      <p class="mb-0">
        Would you like to add <strong>{{ placeName }}</strong> to your trip?
      </p>
    </div>
    <div class="modal-footer">
      <button type="button" class="btn btn-outline-secondary" (click)="modal.dismiss()">
        Cancel
      </button>
      <button type="button" class="btn btn-primary" (click)="modal.close(true)">
        Add Location
      </button>
    </div>
  `,
  styles: [
    `
      .modal-header {
        background-color: #f8f9fa;
        border-bottom: 1px solid #dee2e6;
      }
      .modal-footer {
        background-color: #f8f9fa;
        border-top: 1px solid #dee2e6;
      }
      .modal-body {
        padding: 1.5rem;
      }
    `,
  ],
  standalone: true,
})
export class ConfirmDialogComponent {
  @Input() placeName: string = '';

  constructor(public modal: NgbActiveModal) {}
}
