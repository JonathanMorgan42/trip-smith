import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { LocationDto } from '../../../../../dtos/LocationDto';
import { LocationService } from '../../../../../services/location.service';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap';

import { ToastrService } from 'ngx-toastr';
import { DeleteConfirmationModalComponent } from '../../../../delete-confirmation-modal/delete-confirmation-modal.component';

@Component({
  selector: 'app-place',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './place.component.html',
  styleUrls: ['./place.component.scss'],
})
export class PlaceComponent {
  @Input() place!: LocationDto;
  error: string | null = null;

  @Output() placeUpdated = new EventEmitter<any>();

  constructor(
    private locationService: LocationService,
    private toastr: ToastrService,
    private modalService: NgbModal,
  ) {}

  handleDocumentClick() {
    console.log('Document clicked');
    // document click logic here
  }

  handleFolderClick() {
    console.log('Folder clicked');
    // folder click logic here
  }

  deletePlace() {
    const modalRef = this.modalService.open(DeleteConfirmationModalComponent);
    modalRef.componentInstance.message =
      'Are you sure you want to delete the place: ' + this.place.locationName;

    modalRef.result.then(
      result => {
        if (result === 'delete') {
          this.locationService.deleteLocation(this.place.id).subscribe({
            next: () => {
              this.toastr.success('Trip deleted successfully');
              this.updatePlace();
            },
            error: error => {
              this.toastr.error('The id of the trip is malformed');
            },
          });
        }
      },
      reason => {},
    );
  }

  updatePlace() {
    this.placeUpdated.emit();
  }
}
