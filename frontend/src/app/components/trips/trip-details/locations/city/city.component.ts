import { Component, Input, OnInit, ViewChild, ViewContainerRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { LocationDto } from '../../../../../dtos/LocationDto';
import { PlaceComponent } from '../place/place.component';
import { NoteViewComponent } from '../../note-view/note-view.component';
import { NotePreviewComponent } from '../../note-preview/note-preview.component';
import { NoteDto } from '../../../../../dtos/NoteDto';
import { LocationService } from '../../../../../services/location.service';

@Component({
  selector: 'app-city',
  standalone: true,
  imports: [CommonModule, PlaceComponent, NotePreviewComponent],
  templateUrl: './city.component.html',
  styleUrls: ['./city.component.scss'],
})
export class CityComponent implements OnInit {
  @Input() city!: LocationDto;
  @Input() places: LocationDto[] = [];

  expanded: boolean = true;
  openCityNote = false;
  cityNoteExists = false;
  cityNotePreview = '';

  constructor(private location: LocationService) {}

  ngOnInit(): void {
    this.location.receiveNote(this.city.id).subscribe({
      next: value => {
        this.passCityNotePreview(value.content !== null, value.content);
      },
    });
  }

  toggleExpanded(): void {
    this.expanded = !this.expanded;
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

  deleteCity() {
    console.log('Close clicked');
    // delete logic here
  }

  @ViewChild('cityNoteContainer', { read: ViewContainerRef, static: true })
  cityNoteContainer!: ViewContainerRef;

  openNoteView = (openOnly: boolean = false, openEdit: boolean = false) => {
    if (!openOnly) {
      this.openCityNote = !this.openCityNote;
    } else {
      this.openCityNote = true;
      this.cityNoteContainer.clear();
    }
    if (!this.openCityNote) {
      this.cityNoteContainer.clear();
    } else {
      const ref = this.cityNoteContainer.createComponent(NoteViewComponent);
      ref.instance.readOnly = this.cityNoteExists && !openEdit;
      ref.instance.name = this.city.city || 'City';
      ref.instance.noteParentId = this.city.id;
      ref.instance.saveNote = (note: NoteDto) => {
        return this.location.setNote(this.city.id, note);
      };
      ref.instance.fetchNote = () => {
        return this.location.receiveNote(this.city.id);
      };
      ref.instance.close?.subscribe(() => this.openNoteView());
      ref.instance.updateNoteContent?.subscribe(content => this.passCityNotePreview(true, content));
      const rect = document.getElementById(`city-${this.city.id}`).getBoundingClientRect();
      ref.instance.position = { x: rect.right + 10, y: rect.top };
    }
  };

  passCityNotePreview(exists, content) {
    this.cityNoteExists = exists && content !== null;
    this.cityNotePreview = content;
  }
}
