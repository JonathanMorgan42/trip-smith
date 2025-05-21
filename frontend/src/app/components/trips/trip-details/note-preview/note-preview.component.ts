import { Component, Input } from '@angular/core';
import { NgIf } from '@angular/common';
import { MatIcon } from '@angular/material/icon';

@Component({
  selector: 'app-note-preview',
  imports: [MatIcon, NgIf],
  templateUrl: './note-preview.component.html',
  styleUrl: './note-preview.component.scss',
  standalone: true,
})
export class NotePreviewComponent {
  @Input() openNoteView!: (openOnly: boolean, openEdit: boolean) => void;
  @Input() notePreview!: string;
  @Input() deleteNote!: () => void;
}
