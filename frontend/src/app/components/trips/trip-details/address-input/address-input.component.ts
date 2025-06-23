import {
  Component,
  OnInit,
  ViewChild,
  ElementRef,
  Input,
  Output,
  EventEmitter,
} from '@angular/core';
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
  @Input() initValue: string = '';
  active: number | undefined = undefined;
  @Output() placeChanged = new EventEmitter<any>();
  @Output() inputChanged = new EventEmitter<string>();

  private predictions_: any[] = [];
  get predictions(): any[] {
    return this.predictions_;
  }
  set predictions(value: any[]) {
    this.predictions_ = value;
  }

  constructor() {}

  ngOnInit(): void {
    this.inputValue = this.initValue;
  }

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
      this.predictions = predictions;

      if (this.active !== undefined) {
        this.active = Math.min(this.active, this.predictions.length - 1);
      }
    }
  }

  get showSuggestions(): boolean {
    return (
      this.predictions.length > 0 && document.activeElement === this.inputElement?.nativeElement
    );
  }

  onKeyPress(event): void {
    if (this.predictions === null || this.predictions === undefined) {
      return;
    }

    if (!this.showSuggestions) {
      return;
    }

    switch (event.key) {
      case 'ArrowDown':
        this.active =
          this.active === undefined ? 0 : Math.min(this.active + 1, this.predictions.length - 1);
        this.selectSuggestion(this.active);
        event.preventDefault();
        break;
      case 'ArrowUp':
        this.active =
          this.active === undefined ? this.predictions.length - 1 : Math.max(this.active - 1, 0);
        this.selectSuggestion(this.active);
        event.preventDefault();
        break;
      case 'Enter':
        if (this.active !== undefined) {
          this.selectSuggestion(this.active);
          this.predictions = [];
          this.active = undefined;
          event.preventDefault();
        }
        break;
    }
  }

  selectSuggestion(i) {
    this.inputValue = this.predictions[i].description;
    this.inputChanged.emit(this.inputValue);
    this.placeChanged.emit(this.predictions[i]);
  }
}
