import { Component } from '@angular/core';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

@Component({
  selector: 'app-delete-confirmation-modal',
  template: `
    <div class="modal-header">
      <h4 class="modal-title">Confirm Delete</h4>
      <button
        type="button"
        class="btn-close"
        aria-label="Close"
        (click)="modal.dismiss('Cross click')"
      ></button>
    </div>
    <div class="modal-body">
      <p>Are you sure you want to delete this trip?</p>
    </div>
    <div class="modal-footer">
      <button type="button" class="btn btn-secondary" (click)="modal.dismiss('cancel')">
        Cancel
      </button>
      <button type="button" class="btn btn-danger" (click)="modal.close('delete')">Delete</button>
    </div>
  `,
  standalone: true,
})
export class DeleteConfirmationModalComponent {
  constructor(public modal: NgbActiveModal) {}
}
