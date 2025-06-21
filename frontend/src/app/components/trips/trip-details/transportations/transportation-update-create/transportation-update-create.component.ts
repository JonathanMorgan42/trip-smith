import { AfterViewInit, Component, ElementRef, inject, OnInit, ViewChild } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { TransportationService } from '../../../../../services/transportation.service';
import { TransportationMode } from 'src/app/dtos/TransportationMode';
import { GasType } from 'src/app/dtos/GasType';
import { TransportationCreateDto } from '../../../../../dtos/TransportationCreateDto';
import {
  MAT_DIALOG_DATA,
  MatDialogClose,
  MatDialogRef,
  MatDialogTitle,
} from '@angular/material/dialog';
import { firstValueFrom } from 'rxjs';
import { ToastrService } from 'ngx-toastr';
import { MatIcon } from '@angular/material/icon';
import { environment } from '../../../../../../environments/environment';
import { TransportationDto } from '../../../../../dtos/TransportationDto';

@Component({
  selector: 'app-transportation-create',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, MatDialogClose, MatDialogTitle, MatIcon],
  templateUrl: './transportation-update-create.component.html',
  styleUrl: './transportation-update-create.component.scss',
})
export class TransportationUpdateCreateComponent implements OnInit, AfterViewInit {
  private transportationService = inject(TransportationService);
  private data = inject(MAT_DIALOG_DATA);
  private dialogRef = inject(MatDialogRef<TransportationUpdateCreateComponent>);
  private toastr = inject(ToastrService);

  tripId: number;
  cityId: number;
  public transportationForm: FormGroup;
  @ViewChild('startAutocomplete') startAutocompleteRef!: ElementRef;
  @ViewChild('endAutocomplete') endAutocompleteRef!: ElementRef;
  isLoading = false;
  transportationToEdit: TransportationDto | null = null;
  isUpdateMode = false;

  TransportationMode = TransportationMode;
  GasType = GasType;

  constructor(private fb: FormBuilder) {
    this.transportationForm = this.fb.group(
      {
        transportationMode: [TransportationMode.DRIVE, [Validators.required]],
        startAddress: ['', Validators.required],
        endAddress: ['', Validators.required],
        estimatedCost: [null, [Validators.min(0), Validators.max(999999.99)]],
        fuelPrice: [null, [Validators.min(0), Validators.max(99.999)]],
        gasType: [null],
        departureTime: [null],
        arrivalTime: [null],
        avoidTolls: [false],
        avoidHighways: [false],
        avoidFerries: [false],
      },
      { validators: this.dateTimeRangeValidator },
    );

    // prettier-ignore
    (g => {
      var h, a, k, p = 'The Google Maps JavaScript API', c = 'google', l = 'importLibrary', q = '__ib__', m = document,
        b = window;
      b = b[c] || (b[c] = {});
      // @ts-ignore
      var d = b.maps || (b.maps = {}), r = new Set(), e = new URLSearchParams(),
        u = () => h || (h = new Promise(async (f, n) => {
          await (a = m.createElement('script'));
          e.set('libraries', [...r] + 'places');
          for (k in g) e.set(k.replace(/[A-Z]/g, t => '_' + t[0].toLowerCase()), g[k]);
          e.set('callback', c + '.maps.' + q);
          a.src = `https://maps.${c}apis.com/maps/api/js?` + e;
          d[q] = f;
          a.onerror = () => (h = n(Error(p + ' could not load.')));
          // @ts-ignore
          a.nonce = m.querySelector('script[nonce]')?.nonce || '';
          m.head.append(a);
        }));
      d[l]
        ? console.warn(p + ' only loads once. Ignoring:', g)
        : (d[l] = (f, ...n) => r.add(f) && u().then(() => d[l](f, ...n)));
    })({
      v: 'weekly',
      key: environment.googleMapsApiKey,
    });
  }

  async ngAfterViewInit() {
    const { PlaceAutocompleteElement } = await (google.maps as any).importLibrary('places');

    const start = new PlaceAutocompleteElement();
    const end = new PlaceAutocompleteElement();

    this.startAutocompleteRef.nativeElement.appendChild(start);
    this.endAutocompleteRef.nativeElement.appendChild(end);

    start.addEventListener('gmp-select', async (event: any) => {
      const place = event.placePrediction.toPlace();
      await place.fetchFields({ fields: ['formattedAddress'] });
      const address = place.formattedAddress;
      this.transportationForm.patchValue({ startAddress: address });
    });

    end.addEventListener('gmp-select', async (event: any) => {
      const place = event.placePrediction.toPlace();
      await place.fetchFields({ fields: ['formattedAddress'] });
      const address = place.formattedAddress;
      this.transportationForm.patchValue({ endAddress: address });
    });
  }

  ngOnInit() {
    this.tripId = this.data.tripId;
    this.cityId = this.data.cityId;

    this.transportationToEdit = this.data.transportation ?? null;
    this.isUpdateMode = this.data.isUpdateMode ?? !!this.transportationToEdit;

    if (this.isUpdateMode) {
      this.transportationForm.patchValue({
        transportationMode: this.transportationToEdit.transportationMode,
        startAddress: this.transportationToEdit.startAddress,
        endAddress: this.transportationToEdit.endAddress,
        estimatedCost: this.transportationToEdit.estimatedCost,
        fuelPrice: this.transportationToEdit.fuelPrice,
        gasType: this.transportationToEdit.gasType,
        departureTime: this.transportationToEdit.departureTime,
        arrivalTime: this.transportationToEdit.arrivalTime,
        avoidTolls: this.transportationToEdit.avoidTolls,
        avoidHighways: this.transportationToEdit.avoidHighways,
        avoidFerries: this.transportationToEdit.avoidFerries,
      });
    }
  }

  private dateTimeRangeValidator(group: FormGroup): { [key: string]: any } | null {
    const departureTime = group.get('departureTime')?.value;
    const arrivalTime = group.get('arrivalTime')?.value;

    if (departureTime && arrivalTime && new Date(arrivalTime) <= new Date(departureTime)) {
      return { dateTimeInvalid: true };
    }
    return null;
  }

  async submitTransportation() {
    if (this.transportationForm.valid && !this.isLoading) {
      this.isLoading = true;

      try {
        const formValue = this.transportationForm.value;
        const baseDto: any = {
          cityId: this.cityId,
          transportationMode: formValue.transportationMode,
          startAddress: formValue.startAddress,
          endAddress: formValue.endAddress,
          ...(formValue.estimatedCost !== null && { estimatedCost: formValue.estimatedCost }),
          ...(formValue.fuelPrice !== null && { fuelPrice: formValue.fuelPrice }),
          ...(formValue.gasType && { gasType: formValue.gasType }),
          ...(formValue.departureTime && { departureTime: formValue.departureTime }),
          ...(formValue.arrivalTime && { arrivalTime: formValue.arrivalTime }),
          ...(formValue.avoidTolls && { avoidTolls: formValue.avoidTolls }),
          ...(formValue.avoidHighways && { avoidHighways: formValue.avoidHighways }),
          ...(formValue.avoidFerries && { avoidFerries: formValue.avoidFerries }),
        };

        let result;

        if (this.isUpdateMode && this.transportationToEdit) {
          result = await firstValueFrom(
            this.transportationService.updateTransportation({
              ...this.transportationToEdit,
              ...baseDto,
            }),
          );
          this.toastr.success('Transportation updated successfully!');
        } else {
          result = await firstValueFrom(
            this.transportationService.createTransportation(this.tripId, baseDto),
          );
          this.toastr.success('Transportation created successfully!');
        }

        this.dialogRef.close(result);
      } catch (error) {
        console.error('Error saving transportation:', error);
        this.toastr.error('Failed to save transportation. Please try again.');
      } finally {
        this.isLoading = false;
      }
    } else {
      this.markFormGroupTouched(this.transportationForm);
    }
  }

  private markFormGroupTouched(formGroup: FormGroup) {
    Object.values(formGroup.controls).forEach(control => {
      control.markAsTouched();
      if (control instanceof FormGroup) {
        this.markFormGroupTouched(control);
      }
    });
  }

  cancel() {
    this.dialogRef.close(false);
  }

  get isDateTimeInvalid(): boolean {
    return this.transportationForm.errors?.['dateTimeInvalid'] && this.transportationForm.touched;
  }
}
