import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { LocationDto } from '../../../../../dtos/LocationDto';

@Component({
  selector: 'app-place',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './place.component.html',
  styleUrls: ['./place.component.scss'],
})
export class PlaceComponent {
  @Input() place!: LocationDto;

  handleDocumentClick() {
    console.log('Document clicked');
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
}
