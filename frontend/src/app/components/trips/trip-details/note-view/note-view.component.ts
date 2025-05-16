import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { NoteDto } from '../../../../dtos/NoteDto';
import { TripService } from '../../../../services/trip.service';
import { FormsModule } from '@angular/forms';
import { ToastrService } from 'ngx-toastr';

@Component({
  selector: 'app-note-view',
  templateUrl: './note-view.component.html',
  styleUrl: './note-view.component.scss',
  standalone: true,
  imports: [CommonModule, FormsModule],
})
export class NoteViewComponent implements OnInit {
  readOnly = false;
  note: NoteDto = {
    content: '',
  };
  name = 'Trip';
  isDragging = false;
  offsetX = 0;
  offsetY = 0;
  position = { x: 100, y: 100 };
  onMouseMoveBound = this.onMouseMove.bind(this);
  onMouseUpBound = this.onMouseUp.bind(this);
  @Input() noteParentEntityIsTrip!: boolean;
  @Input() noteParentId!: number;
  @Output() close = new EventEmitter();
  @Output() noteExists = new EventEmitter();

  constructor(
    private trips: TripService,
    private toastr: ToastrService,
  ) {}

  ngOnInit() {
    document.documentElement.style.setProperty('--textarea-width', `${window.innerWidth * 0.2}px`);
    this.receiveNote();
  }

  onMouseDown(event: MouseEvent): void {
    const target = event.target as HTMLElement;

    // Prevent dragging if clicked inside an input, textarea, button, or similar
    const tag = target.tagName.toLowerCase();
    const isInteractive = ['input', 'textarea', 'button', 'select', 'label'].includes(tag);

    if (isInteractive) {
      return;
    }
    this.isDragging = true;
    this.offsetX = event.clientX - this.position.x;
    this.offsetY = event.clientY - this.position.y;

    document.addEventListener('mousemove', this.onMouseMoveBound);
    document.addEventListener('mouseup', this.onMouseUpBound);
  }

  onMouseMove(event: MouseEvent): void {
    if (this.isDragging) {
      console.log(this.position);
      this.position.x = event.clientX - this.offsetX;
      this.position.y = event.clientY - this.offsetY;
    }
  }

  onMouseUp(): void {
    this.isDragging = false;

    document.removeEventListener('mousemove', this.onMouseMoveBound);
    document.removeEventListener('mouseup', this.onMouseUpBound);
  }

  get styles() {
    return {
      left: `${this.position.x}px`,
      top: `${this.position.y}px`,
    };
  }

  onCreateEditSubmit() {
    if (this.noteParentEntityIsTrip) {
      this.trips.setNote(this.noteParentId, this.note).subscribe({
        next: response => {
          this.toastr.info('Note was updated successfully');
          this.receiveNote();
          this.readOnly = true;
          this.noteExists.emit(this.note.content);
        },
        error: error => {
          this.toastr.error('Note was not updated');
          console.log(error);
        },
      });
    } else {
      //TODO: When implementing notes for locations
    }
  }

  receiveNote() {
    //TODO: When implementing fetching of notes
  }
}
