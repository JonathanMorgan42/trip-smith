import {
  Component,
  ComponentRef,
  EventEmitter,
  Input,
  OnInit,
  Output,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { CommonModule } from '@angular/common';
import { LocationDto } from '../../../../../dtos/LocationDto';
import { PlaceComponent } from '../place/place.component';
import { DeleteConfirmationModalComponent } from '../../../../delete-confirmation-modal/delete-confirmation-modal.component';
import { LocationService } from '../../../../../services/location.service';
import { ToastrService } from 'ngx-toastr';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap';
import { LocationUpdateComponent } from '../location-update/location-update.component';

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
  error: string | null = null;

  @Output() cityUpdated = new EventEmitter<any>();

  expanded: boolean = true;

  @ViewChild('updateContainer', { read: ViewContainerRef }) container!: ViewContainerRef;
  modalRef: ComponentRef<LocationUpdateComponent> | null = null;
  isModalOpen = false;

  constructor(
    private locationService: LocationService,
    private toastr: ToastrService,
    private modalService: NgbModal,
  ) {}

  ngOnInit(): void {}

  toggleExpanded(): void {
    this.expanded = !this.expanded;
  }

  handleDocumentClick() {
    console.log('Document clicked');
    // document click logic here
  }

  handleFolderClick() {
    console.log('Folder clicked');
    // folder click logic here
  }

  handleEditClick() {
    this.toggleModal();
  }

  toggleModal() {
    if (this.isModalOpen) {
      this.container.clear();
      this.modalRef = null;
    } else {
      this.modalRef = this.container.createComponent(LocationUpdateComponent);
      this.modalRef.instance.location = this.city;
      this.modalRef.instance.updateLocation?.subscribe(() => {
        this.cityUpdated.emit();
        this.isModalOpen = false;
        this.container.clear();
        this.modalRef = null;
      });
    }
    this.isModalOpen = !this.isModalOpen;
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
