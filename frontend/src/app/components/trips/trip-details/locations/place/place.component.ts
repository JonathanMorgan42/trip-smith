import { Component, Input, OnInit, ViewChild, ViewContainerRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { LocationDto } from '../../../../../dtos/LocationDto';
import { NotePreviewComponent } from '../../note-preview/note-preview.component';
import { NoteViewComponent } from '../../note-view/note-view.component';
import { NoteDto } from '../../../../../dtos/NoteDto';
import { LocationService } from '../../../../../services/location.service';

@Component({
  selector: 'app-place',
  standalone: true,
  imports: [CommonModule, NotePreviewComponent],
  templateUrl: './place.component.html',
  styleUrls: ['./place.component.scss'],
})
export class PlaceComponent implements OnInit {
  @Input() place!: LocationDto;

  openPlaceNote = false;
  placeNoteExists = false;
  placeNotePreview = '';

  constructor(private location: LocationService) {}

  ngOnInit(): void {
    this.location.receiveNote(this.place.id).subscribe({
      next: value => {
        this.passPlaceNotePreview(value.content !== null, value.content);
      },
    });
  }

  handleDocumentClick() {
    console.log('Document clicked');
    this.openNoteView();
    // document click logic here
  }

  handleFolderClick() {
    console.log('Folder clicked');
    // folder click logic here
  }

  deletePlace() {
    console.log('delete clicked');
    // delete click logic here
  }

  @ViewChild('placeNoteContainer', { read: ViewContainerRef, static: true })
  placeNoteContainer!: ViewContainerRef;

  openNoteView = (openOnly: boolean = false, openEdit: boolean = false) => {
    if (!openOnly) {
      this.openPlaceNote = !this.openPlaceNote;
    } else {
      this.openPlaceNote = true;
      this.placeNoteContainer.clear();
    }
    if (!this.openPlaceNote) {
      this.placeNoteContainer.clear();
    } else {
      const ref = this.placeNoteContainer.createComponent(NoteViewComponent);
      ref.instance.readOnly = this.placeNoteExists && !openEdit;
      ref.instance.name = this.place.locationName || 'Place';
      ref.instance.noteParentId = this.place.id;
      ref.instance.saveNote = (note: NoteDto) => {
        return this.location.setNote(this.place.id, note);
      };
      ref.instance.fetchNote = () => {
        return this.location.receiveNote(this.place.id);
      };
      ref.instance.close?.subscribe(() => this.openNoteView());
      ref.instance.updateNoteContent?.subscribe(content =>
        this.passPlaceNotePreview(true, content),
      );
      const rect = document.getElementById(`place-${this.place.id}`).getBoundingClientRect();
      ref.instance.position = { x: rect.right + 10, y: rect.top };
    }
  };

  passPlaceNotePreview(exists, content) {
    this.placeNoteExists = exists && content !== null;
    this.placeNotePreview = content;
  }
}
