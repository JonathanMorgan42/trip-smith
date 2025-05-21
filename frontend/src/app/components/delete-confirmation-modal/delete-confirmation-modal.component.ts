import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

@Component({
  selector: 'app-delete-confirmation-modal',
  templateUrl: './delete-confirmation-modal.component.html',
  styleUrls: ['./delete-confirmation-modal.component.scss'],
  standalone: true,
  imports: [CommonModule],
})
export class DeleteConfirmationModalComponent {
  @Input() message: string = 'Are you sure you want to delete this trip?';

  constructor(public modal: NgbActiveModal) {}
}
