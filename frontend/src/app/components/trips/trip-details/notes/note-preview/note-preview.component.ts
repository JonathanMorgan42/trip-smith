import { Component, Input } from '@angular/core';
import { MatIcon } from '@angular/material/icon';
import { NgIf } from '@angular/common';
import { NoteLockDto } from '../../../../../dtos/NoteLockDto';
import { MatTooltip } from '@angular/material/tooltip';

@Component({
  selector: 'app-note-preview',
  imports: [MatIcon, NgIf, MatTooltip],
  templateUrl: './note-preview.component.html',
  styleUrl: './note-preview.component.scss',
  standalone: true,
})
export class NotePreviewComponent {
  @Input() openNoteView!: (openOnly: boolean, openEdit: boolean) => void;
  @Input() notePreview!: string;
  @Input() deleteNote!: () => void;
  @Input() noteLock?: NoteLockDto;
}
