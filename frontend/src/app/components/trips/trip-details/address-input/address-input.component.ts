import { Component, OnInit, ViewChild, ElementRef, Input } from '@angular/core';
import { NgForOf, NgIf } from '@angular/common';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { MatIcon } from '@angular/material/icon';

@Component({
  selector: 'app-address-input',
  imports: [NgForOf, FormsModule, ReactiveFormsModule, MatIcon, NgIf],
  templateUrl: './address-input.component.html',
  styleUrl: './address-input.component.scss',
})
export class AddressInputComponent implements OnInit {
  inputValue: string;
  private autocompleteService = new google.maps.places.AutocompleteService();
  @ViewChild('inputElement') private inputElement!: ElementRef<HTMLInputElement>;
  @Input() placeholder: string;

  private predictions_: any[];
  get predictions(): any[] {
    console.log(this.predictions_);
    return this.predictions_;
  }
  set predictions(value: any[]) {
    this.predictions_ = value;
  }

  constructor() {}

  ngOnInit(): void {}

  refreshSuggestions(input: string) {
    if (input === '') {
      this.predictions = [];
      return;
    }

    this.autocompleteService.getPlacePredictions(
      {
        input: input,
      },
      (...args) => this.displaySuggestions(...args),
    );
  }

  displaySuggestions(
    predictions: google.maps.places.AutocompletePrediction[] | null,
    status: google.maps.places.PlacesServiceStatus,
  ) {
    if (status === google.maps.places.PlacesServiceStatus.OK && predictions) {
      this.predictions = predictions.map(prediction => prediction.structured_formatting);
    }
  }

  get showSuggestions(): boolean {
    return (
      this.predictions.length > 0 && document.activeElement === this.inputElement?.nativeElement
    );
  }
}
