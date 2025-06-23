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
import { TransportationUpdateDto } from '../../../../../dtos/TransportationUpdateDto';
import { TransportationDto } from '../../../../../dtos/TransportationDto';
import { AddressInputComponent } from '../../address-input/address-input.component';
import { NgbTooltip } from '@ng-bootstrap/ng-bootstrap';
import { DateRangeInputComponent } from '../../../../date-range-input/date-range-input.component';

@Component({
  selector: 'app-transportation-create',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatDialogClose,
    MatDialogTitle,
    MatIcon,
    AddressInputComponent,
    NgbTooltip,
    DateRangeInputComponent,
  ],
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
  isUpdate = false;
  currentTransportation: TransportationDto | null = null;

  TransportationMode = TransportationMode;
  GasType = GasType;

  get departureTime() {
    return this.transportationForm.get('departureTime')?.value;
  }
  set departureTime(value) {
    this.transportationForm.patchValue({ departureTime: value });
  }
  get arrivalTime() {
    return this.transportationForm.get('arrivalTime')?.value;
  }
  set arrivalTime(value) {
    this.transportationForm.patchValue({ arrivalTime: value });
  }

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

  setTransportationMode(mode: TransportationMode) {
    this.transportationForm.patchValue({ transportationMode: mode });
  }

  getTransportationMode(): TransportationMode {
    return this.transportationForm.get('transportationMode')?.value;
  }

  setStartAddress(address: string) {
    this.transportationForm.patchValue({ startAddress: address });
  }

  setEndAddress(address: string) {
    this.transportationForm.patchValue({ endAddress: address });
  }

  filterNonDigit(event: any) {
    if (
      [
        'Backspace',
        'Delete',
        'Tab',
        'Escape',
        'Enter',
        'ArrowLeft',
        'ArrowRight',
        'ArrowUp',
        'ArrowDown',
        'Home',
        'End',
      ].includes(event.key) ||
      (['a', 'c', 'v', 'x'].includes(event.key.toLowerCase()) && event.ctrlKey === true)
    ) {
      return true;
    }

    if (event.key === '.') {
      return !(event.target as HTMLInputElement).value.includes('.');
    }

    return /^\d$/.test(event.key);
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
    this.isUpdate = this.data.isUpdate;
    this.currentTransportation = this.data.currentTransportation;

    if (this.isUpdate && this.currentTransportation) {
      this.transportationForm.patchValue({
        transportationMode:
          this.currentTransportation.transportationMode || TransportationMode.DRIVE,
        startAddress: this.currentTransportation.startAddress || '',
        endAddress: this.currentTransportation.endAddress || '',
        estimatedCost: this.currentTransportation.estimatedCost || null,
        fuelPrice: this.currentTransportation.fuelPrice || null,
        gasType: this.currentTransportation.gasType || null,
        departureTime: this.currentTransportation.departureTime || null,
        arrivalTime: this.currentTransportation.arrivalTime || null,
        avoidTolls: this.currentTransportation.avoidTolls || false,
        avoidHighways: this.currentTransportation.avoidHighways || false,
        avoidFerries: this.currentTransportation.avoidFerries || false,
      });

      this.arrivalTime = this.currentTransportation.arrivalTime;
      this.departureTime = this.currentTransportation.departureTime;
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
    if (this.isUpdate) {
      await this.updateTransportation();
    } else {
      await this.createTransportation();
    }
  }

  async createTransportation() {
    if (this.transportationForm.valid && !this.isLoading) {
      this.isLoading = true;

      try {
        const formValue = this.transportationForm.value;
        const transportationDto: TransportationCreateDto = {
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

        const result = await firstValueFrom(
          this.transportationService.createTransportation(this.tripId, transportationDto),
        );

        this.toastr.success('Transportation created successfully!');
        this.dialogRef.close(result);
      } catch (error) {
        console.error('Error creating transportation:', error);
        this.toastr.error('Failed to create transportation. Please try again.');
      } finally {
        this.isLoading = false;
      }
    } else {
      this.markFormGroupTouched(this.transportationForm);
    }
  }

  async updateTransportation() {
    if (this.transportationForm.valid && !this.isLoading) {
      this.isLoading = true;
    }

    try {
      const formValue = this.transportationForm.value;
      const transportationDto: TransportationUpdateDto = {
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
      const result = await firstValueFrom(
        this.transportationService.updateTransportation(
          this.currentTransportation.id,
          transportationDto,
        ),
      );
      this.toastr.success('Transportation created successfully!');
      this.dialogRef.close(result);
    } catch (error) {
      console.error('Error updating transportation:', error);
      this.toastr.error('Failed to update transportation. Please try again.');
    } finally {
      this.isLoading = false;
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
    return this.transportationForm.errors?.['dateTimeInvalid'];
  }
}
