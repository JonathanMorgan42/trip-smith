// confirm-dialog.component.ts
import { Component, Input, OnInit } from '@angular/core';
import { NgbActiveModal, NgbModule } from '@ng-bootstrap/ng-bootstrap';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { NgIf } from '@angular/common';

@Component({
  selector: 'app-confirm-dialog',
  templateUrl: './confirm-dialog.component.html',
  styleUrls: ['./confirm-dialog.component.scss'],
  standalone: true,
  imports: [NgbModule, ReactiveFormsModule, NgIf],
})
export class ConfirmDialogComponent implements OnInit {
  @Input() placeName: string = '';
  locationForm: FormGroup;

  constructor(
    public modal: NgbActiveModal,
    private fb: FormBuilder,
  ) {
    this.locationForm = this.fb.group(
      {
        startDate: ['', [Validators.required]],
        endDate: ['', [Validators.required]],
      },
      { validators: this.dateDifferenceValidator },
    );
  }

  ngOnInit() {
    const today = new Date();
    const todayStr = today.toISOString().split('T')[0];
    this.locationForm.patchValue({
      startDate: todayStr,
      endDate: todayStr,
    });
  }

  private dateDifferenceValidator(group: FormGroup): { [key: string]: any } | null {
    const start = group.get('startDate')?.value;
    const end = group.get('endDate')?.value;

    if (!start || !end) return null;

    const startDate = new Date(start);
    const endDate = new Date(end);
    const today = new Date();
    today.setHours(0, 0, 0, 0);

    if (startDate < today) {
      return { startInPast: true };
    }

    if (endDate < startDate) {
      return { dateInvalid: true };
    }

    return null;
  }

  onConfirm() {
    if (this.locationForm.valid) {
      this.modal.close({
        confirmed: true,
        startDate: this.locationForm.get('startDate')?.value,
        endDate: this.locationForm.get('endDate')?.value,
      });
    } else {
      this.markFormGroupTouched(this.locationForm);
    }
  }

  markFormGroupTouched(formGroup: FormGroup) {
    Object.values(formGroup.controls).forEach(control => {
      control.markAsTouched();
      if (control instanceof FormGroup) {
        this.markFormGroupTouched(control);
      }
    });
  }
}
