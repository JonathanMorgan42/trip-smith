import {
  Component,
  ElementRef,
  EventEmitter,
  Input,
  OnInit,
  Output,
  ViewChild,
} from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatIcon } from '@angular/material/icon';
import { NgIf } from '@angular/common';

@Component({
  selector: 'app-date-range-input',
  imports: [FormsModule, MatIcon, NgIf],
  templateUrl: './date-range-input.component.html',
  styleUrl: './date-range-input.component.scss',
})
export class DateRangeInputComponent implements OnInit {
  @Input() dateRangeDefault = true;
  @Input() isInvalid: boolean;
  @Input() isWarning: boolean = false;

  private _startDate!: Date;

  @Input()
  get startDate(): Date {
    return this._startDate;
  }
  set startDate(value: Date) {
    this._startDate = value;
  }

  @Output() startDateChange = new EventEmitter<Date>();

  private _endDate!: Date;

  @Input()
  get endDate(): Date {
    return this._endDate;
  }
  set endDate(value: Date) {
    this._endDate = value;
  }

  @Output() endDateChange = new EventEmitter<Date>();

  dateRange = false;

  currentStartDate: Date = new Date();
  currentEndDate: Date = new Date();

  ngOnInit(): void {
    this.dateRange = this.dateRangeDefault;
    this.currentStartDate = this.startDate;
    this.currentEndDate = this.endDate;
  }

  onChangeDate(event: any) {
    let start = this.currentStartDate;
    let end = this.currentEndDate;

    if (!end || !this.dateRange) {
      end = start;
    }

    this.startDateChange.emit(new Date(start));
    this.endDateChange.emit(new Date(end));
  }
}
