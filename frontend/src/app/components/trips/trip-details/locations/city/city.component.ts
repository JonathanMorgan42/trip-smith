import { Component, Input, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { LocationDto } from '../../../../../dtos/LocationDto';
import { PlaceComponent } from '../place/place.component';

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

  expanded: boolean = true;

  constructor() {}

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

  deleteCity() {
    console.log('Close clicked');
    // delete logic here
  }
}
