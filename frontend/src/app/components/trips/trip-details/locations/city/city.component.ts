import { Component, EventEmitter, inject, Input, OnInit, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { LocationDto } from '../../../../../dtos/LocationDto';
import { PlaceComponent } from '../place/place.component';
import { DeleteConfirmationModalComponent } from '../../../../delete-confirmation-modal/delete-confirmation-modal.component';
import { LocationService } from '../../../../../services/location.service';
import { ToastrService } from 'ngx-toastr';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap';
import { DocumentsService } from '../../../../../services/documents.service';
import { MatDialog } from '@angular/material/dialog';
import { DocumentsDialogComponent } from '../../../documents-dialog/documents-dialog.component';

@Component({
  selector: 'app-city',
  standalone: true,
  imports: [CommonModule, PlaceComponent],
  templateUrl: './city.component.html',
  styleUrls: ['./city.component.scss'],
})
export class CityComponent implements OnInit {
  @Input() city!: LocationDto;
  @Input() places: LocationDto[] = [];
  @Input() tripId: number;
  error: string | null = null;

  @Output() cityUpdated = new EventEmitter<any>();

  expanded: boolean = true;
  readonly dialog = inject(MatDialog);

  constructor(
    private readonly locationService: LocationService,
    private readonly documentsService: DocumentsService,
    private readonly toastr: ToastrService,
    private readonly modalService: NgbModal,
  ) {}

  ngOnInit(): void {}

  toggleExpanded(): void {
    this.expanded = !this.expanded;
  }

  handleDocumentClick() {
    this.dialog.open(DocumentsDialogComponent, {
      width: '500px',
      height: '600px',
      data: {
        uploadFunction: (file: File) =>
          this.documentsService.uploadDocumentForLocation(this.tripId, this.city.id, file),
      },
    });
  }

  handleFolderClick() {
    console.log('Folder clicked');
    // folder click logic here
  }

  deleteCity() {
    const modalRef = this.modalService.open(DeleteConfirmationModalComponent);
    modalRef.componentInstance.message =
      'Are you sure you want to delete the city: ' +
      this.city.city +
      '. The city and ALL its places will be deleted.';

    modalRef.result.then(
      result => {
        if (result === 'delete') {
          this.locationService.deleteLocation(this.city.id).subscribe({
            next: () => {
              this.toastr.success('City and all its places deleted successfully');
              this.onPlaceUpdated();
            },
            error: error => {
              this.toastr.error('The id of the city is malformed');
            },
          });
        }
      },
      reason => {},
    );
  }

  onPlaceUpdated() {
    this.cityUpdated.emit();
  }
}
