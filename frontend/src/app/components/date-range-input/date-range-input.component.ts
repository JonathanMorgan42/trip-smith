import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatIcon } from '@angular/material/icon';
import { NgIf } from '@angular/common';
import { DateFormat } from '../../shared/format-date';

@Component({
  selector: 'app-date-range-input',
  imports: [FormsModule, MatIcon, NgIf],
  templateUrl: './date-range-input.component.html',
  styleUrl: './date-range-input.component.scss',
})
export class DateRangeInputComponent implements OnInit {
  @Input() dateRangeDefault = true;
  @Input() switchable = true;
  @Input() placeholder = 'Select date';
  @Input() includeTime = false;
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
  @Output() touched = new EventEmitter<boolean>();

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

  currentStartDate: string = null;
  currentEndDate: string = null;

  ngOnInit(): void {
    this.dateRange = this.dateRangeDefault;

    if (this.includeTime) {
      this.currentStartDate = this.startDate
        ? DateFormat.formatYYYYMMDDWithTime(this.startDate)
        : '';
      this.currentEndDate = this.endDate ? DateFormat.formatYYYYMMDDWithTime(this.endDate) : '';
    } else {
      this.currentStartDate = this.startDate ? DateFormat.formatYYYYMMDD(this.startDate) : '';
      this.currentEndDate = this.endDate ? DateFormat.formatYYYYMMDD(this.endDate) : '';
    }
    if (this.dateTouched) {
      this.touched.emit(this.dateTouched);
    }
  }

  onChangeDate(event: any) {
    let start = this.currentStartDate;
    let end = this.currentEndDate;

    if (!this.dateRange) {
      end = start;
    }

    this.startDateChange.emit(start === '' ? null : new Date(start));
    this.endDateChange.emit(end === '' ? null : new Date(end));
    if (this.dateTouched) {
      this.touched.emit(this.dateTouched);
    }
  }

  get dateTouched(): boolean {
    return this.currentStartDate !== '' && !(this.dateRange && this.currentEndDate === '');
  }
}
