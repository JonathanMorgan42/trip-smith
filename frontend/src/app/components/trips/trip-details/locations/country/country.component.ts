import {
  Component,
  inject,
  OnInit,
  QueryList,
  ViewChildren,
  ViewContainerRef,
} from '@angular/core';
import { CommonModule } from '@angular/common';
import { TripService } from '../../../../../services/trip.service';
import { ActivatedRoute, Router } from '@angular/router';
import { ToastrService } from 'ngx-toastr';
import { LocationDto } from '../../../../../dtos/LocationDto';
import { CityComponent } from '../city/city.component';
import { NoteViewComponent } from '../../note-view/note-view.component';
import { NoteDto } from '../../../../../dtos/NoteDto';
import { LocationService } from '../../../../../services/location.service';
import { NotePreviewComponent } from '../../note-preview/note-preview.component';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap';
import { MatIcon } from '@angular/material/icon';
import { DeleteConfirmationModalComponent } from '../../../../delete-confirmation-modal/delete-confirmation-modal.component';
import { MatDialog } from '@angular/material/dialog';
import { DocumentsService } from '../../../../../services/documents.service';
import { DocumentsDialogComponent } from '../../../documents-dialog/documents-dialog.component';

@Component({
  selector: 'app-country',
  standalone: true,
  imports: [CommonModule, CityComponent, NotePreviewComponent, MatIcon],
  templateUrl: './country.component.html',
  styleUrls: ['./country.component.scss'],
})
export class CountryComponent implements OnInit {
  locations: LocationDto[] = [];
  tripId: number;
  readonly dialog = inject(MatDialog);
  openCountryNote: boolean[] = [];
  countryNoteExists: boolean[] = [];
  countryNotePreview: string[] = [];

  constructor(
    private readonly trips: TripService,
    private readonly route: ActivatedRoute,
    private readonly toastr: ToastrService,
    private readonly router: Router,
    private readonly location: LocationService,
    private readonly modalService: NgbModal,
    private readonly documentsService: DocumentsService,
  ) {}

  ngOnInit() {
    this.fetchLocations();
  }

  fetchLocations() {
    this.tripId = this.route.snapshot.params['id'];
    this.trips.getAllLocationsOfTripById(this.tripId).subscribe({
      next: locations => {
        this.locations = locations;
        this.countryNoteExists = new Array(this.locations.length).fill(false);
        this.openCountryNote = new Array(this.locations.length).fill(false);
        this.countryNotePreview = new Array(this.locations.length).fill('');
        for (let i = 0; i < locations.length; i++) {
          const loc = locations[i];
          this.location.receiveNote(loc.id).subscribe({
            next: value => {
              this.passCountryNotePreview(i, value.content !== null, value.content);
            },
          });
        }
        console.log(locations);
      },
      error: err => {
        this.toastr.error('The trip could not be found');
        this.router.navigate(['/trips/list']);
      },
    });
  }

  handleDocumentClick(i: number) {
    console.log('Document clicked for country:');
    // document click logic here
    this.createOpenNoteView(i)();
  }

  handleFolderClick(countryId: number) {
    console.log('Folder clicked');
    this.dialog.open(DocumentsDialogComponent, {
      width: '500px',
      height: '600px',
      data: {
        uploadFunction: (file: File) =>
          this.documentsService.uploadDocumentForLocation(this.tripId, countryId, file),
        downloadFunction: (file: string) =>
          this.documentsService.downloadDocumentFromLocation(this.tripId, countryId, file),
        listFunction: () => this.documentsService.listDocumentsForLocation(this.tripId, countryId),
        deleteFunction: (fileName: string) =>
          this.documentsService.deleteDocumentFromLocation(this.tripId, countryId, fileName),
      },
    });
  }

  @ViewChildren(`countryNoteContainer`, { read: ViewContainerRef })
  countryNoteContainer!: QueryList<ViewContainerRef>;

  createOpenNoteView(i: number) {
    return (openOnly: boolean = false, openEdit: boolean = false) => {
      if (!openOnly) {
        this.openCountryNote[i] = !this.openCountryNote[i];
      } else {
        this.openCountryNote[i] = true;
        this.countryNoteContainer.toArray()[i].clear();
      }
      if (!this.openCountryNote[i]) {
        this.countryNoteContainer.toArray()[i].clear();
      } else {
        const ref = this.countryNoteContainer.toArray()[i].createComponent(NoteViewComponent);
        ref.instance.readOnly = this.countryNoteExists[i] && !openEdit;
        ref.instance.name = this.locations[i].country || 'Country';
        ref.instance.noteParentId = this.locations[i].id;
        ref.instance.deleteNote = this.createDeleteNote(i);
        ref.instance.saveNote = (note: NoteDto) => {
          return this.location.setNote(this.locations[i].id, note);
        };
        ref.instance.fetchNote = () => {
          return this.location.receiveNote(this.locations[i].id);
        };
        ref.instance.close?.subscribe(() => this.createOpenNoteView(i)());
        ref.instance.updateNoteContent?.subscribe(content =>
          this.passCountryNotePreview(i, true, content),
        );
        const rect = document.getElementById(`country-${i}`).getBoundingClientRect();
        ref.instance.position = { x: rect.right + 10, y: rect.top };
      }
    };
  }

  passCountryNotePreview(i, exists, content) {
    this.countryNoteExists[i] = exists && content !== null;
    this.countryNotePreview[i] = content;
  }

  createDeleteNote(i: number) {
    return () => {
      console.log('Delete');
      const ref = this.modalService.open(DeleteConfirmationModalComponent);
      ref.componentInstance.message =
        'Are you sure you want to delete the note of ' + (this.locations[i].country || 'Country');

      ref.result.then(result => {
        if (result === 'delete') {
          this.location.setNote(this.locations[i].id, { content: null }).subscribe({
            next: value => {
              this.passCountryNotePreview(i, false, null);
              if (this.openCountryNote[i]) {
                this.createOpenNoteView(i)();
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

  onCityUpdated() {
    this.fetchLocations();
  }
}
