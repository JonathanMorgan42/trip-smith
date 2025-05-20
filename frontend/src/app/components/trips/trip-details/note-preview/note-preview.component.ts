import { Component, Input } from '@angular/core';
import { NgIf } from '@angular/common';

@Component({
  selector: 'app-note-preview',
  imports: [],
  templateUrl: './note-preview.component.html',
  styleUrl: './note-preview.component.scss',
  standalone: true,
})
export class NotePreviewComponent {
  @Input() openNoteView!: (openOnly: boolean, openEdit: boolean) => void;
  @Input() notePreview!: string;
  @Input() deleteNote!: () => void;
}
