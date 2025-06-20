import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { NoteDto } from '../../../../../dtos/NoteDto';
import { FormsModule } from '@angular/forms';
import { ToastrService } from 'ngx-toastr';
import { Observable } from 'rxjs';
import { HttpErrorHandler } from '../../../../../shared/http-error-handler.service';
import { MatIcon } from '@angular/material/icon';

@Component({
  selector: 'app-note-view',
  templateUrl: './note-view.component.html',
  styleUrls: ['./note-view.component.scss', '../../../style.scss'],
  standalone: true,
  imports: [CommonModule, FormsModule, MatIcon],
})
export class NoteViewComponent implements OnInit {
  readOnly = false;
  originalContent = '';
  note: NoteDto = {
    id: 0,
    content: '',
  };
  name = 'Trip';
  isDragging = false;
  offsetX = 0;
  offsetY = 0;
  position = { x: 100, y: 100 };
  readonly onMouseMoveBound = this.onMouseMove.bind(this);
  readonly onMouseUpBound = this.onMouseUp.bind(this);
  readonly maxCharacters = 10000;
  @Input() noteParentId!: number;
  @Input() saveNote!: (note: NoteDto) => Observable<NoteDto>;
  @Input() fetchNote!: () => Observable<NoteDto>;
  @Input() deleteNote!: () => void;
  @Output() close = new EventEmitter();
  @Output() updateNoteContent = new EventEmitter();

  constructor(
    private toastr: ToastrService,
    private readonly errorHandler: HttpErrorHandler,
  ) {}

  ngOnInit() {
    this.receiveNote();
  }

  onMouseDown(event: MouseEvent): void {
    const target = event.target as HTMLElement;
    if (target.classList.contains('not-draggable')) {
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
    this.note.content = this.note.content === '' ? null : this.note.content;
    this.saveNote(this.note).subscribe({
      next: response => {
        if (this.note.content === null) {
          this.toastr.info('Note was set to empty note');
          this.close.emit();
        } else {
          this.toastr.success('Note was updated successfully');
          this.readOnly = true;
        }
        this.updateNoteContent.emit(this.note.content);
      },
      error: error => {
        this.errorHandler.handleError('Updating note failed', error);
      },
    });
  }

  receiveNote() {
    this.fetchNote().subscribe({
      next: response => {
        this.note = response;
        this.originalContent = this.note.content;
        this.updateNoteContent.emit(this.note.content);
      },
      error: error => {
        this.errorHandler.handleError('Receiving note failed', error);
      },
    });
  }
}
