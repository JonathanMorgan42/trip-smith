import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

@Component({
  selector: 'app-delete-modal',
  templateUrl: './delete-modal.component.html',
  styleUrl: './delete-modal.component.scss',
  standalone: true,
  imports: [CommonModule],
})
export class DeleteModalComponent {
  @Input() elementToDelete: string;

  constructor(public modal: NgbActiveModal) {}
}
