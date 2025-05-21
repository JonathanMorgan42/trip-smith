import { Component, Input, OnInit, ViewChild, ViewContainerRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { LocationDto } from '../../../../../dtos/LocationDto';
import { PlaceComponent } from '../place/place.component';
import { NoteViewComponent } from '../../note-view/note-view.component';
import { NotePreviewComponent } from '../../note-preview/note-preview.component';
import { NoteDto } from '../../../../../dtos/NoteDto';
import { LocationService } from '../../../../../services/location.service';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap';
import { DeleteModalComponent } from '../../delete-modal/delete-modal.component';
import { ToastrService } from 'ngx-toastr';
import { MatIcon } from '@angular/material/icon';

@Component({
  selector: 'app-city',
  standalone: true,
  imports: [CommonModule, PlaceComponent, NotePreviewComponent, MatIcon],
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

  constructor(
    private location: LocationService,
    private modalService: NgbModal,
    private toastr: ToastrService,
  ) {}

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
      ref.instance.deleteNote = this.deleteNote;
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

  deleteNote = () => {
    console.log('Delete');
    const ref = this.modalService.open(DeleteModalComponent);
    ref.componentInstance.elementToDelete = 'the note of ' + (this.city.city || 'City');

    ref.result.then(result => {
      if (result === 'delete') {
        this.location.setNote(this.city.id, { content: null }).subscribe({
          next: value => {
            this.passCityNotePreview(false, null);
            if (this.openCityNote) {
              this.openNoteView();
            }
            this.toastr.success('Note was deleted successfully');
          },
          error: err => {
            this.toastr.error('Note was not deleted');
          },
        });
      }
    });
  };
}
