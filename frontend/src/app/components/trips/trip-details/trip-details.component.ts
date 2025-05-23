import {
  Component,
  ComponentRef,
  CUSTOM_ELEMENTS_SCHEMA,
  ElementRef,
  inject,
  OnInit,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { GoogleMap, GoogleMapsModule } from '@angular/google-maps';
import { environment } from '../../../../environments/environment';
import { ActivatedRoute, Router } from '@angular/router';
import { TripService } from '../../../services/trip.service';
import { TripDto } from '../../../dtos/TripDto';
import { TripUpdateComponent } from '../trip-update/trip-update.component';
import { NgIf, NgStyle } from '@angular/common';
import { ToastrService } from 'ngx-toastr';
import { LocationService } from '../../../services/location.service';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap';
import { ConfirmDialogComponent } from './confirm-dialog/confirm-dialog.component';
import { NoteViewComponent } from './note-view/note-view.component';
import { NoteDto } from '../../../dtos/NoteDto';
import { NotePreviewComponent } from './note-preview/note-preview.component';
import { CountryComponent } from './locations/country/country.component';
import { MarkerClusterer, SuperClusterAlgorithm } from '@googlemaps/markerclusterer';
import { LocationDto } from '../../../dtos/LocationDto';
import { MatIcon } from '@angular/material/icon';
import { MatDialog } from '@angular/material/dialog';
import { DocumentsDialogComponent } from '../documents-dialog/documents-dialog.component';
import { DocumentsService } from '../../../services/documents.service';
import { DeleteConfirmationModalComponent } from '../../delete-confirmation-modal/delete-confirmation-modal.component';

@Component({
  selector: 'app-trip-details',
  imports: [
    GoogleMapsModule,
    NgIf,
    TripUpdateComponent,
    NgStyle,
    CountryComponent,
    MatIcon,
    NotePreviewComponent,
  ],
  templateUrl: './trip-details.component.html',
  standalone: true,
  styleUrl: './trip-details.component.scss',
  schemas: [CUSTOM_ELEMENTS_SCHEMA],
})
export class TripDetailsComponent implements OnInit {
  @ViewChild('search', { static: true, read: ElementRef })
  searchElement!: ElementRef<HTMLElement>;
  @ViewChild(GoogleMap, { static: true })
  map!: GoogleMap;

  @ViewChild('modalContainer', { read: ViewContainerRef }) container!: ViewContainerRef;
  modalRef: ComponentRef<TripUpdateComponent> | null = null;
  isModalOpen = false;

  readonly dialog = inject(MatDialog);

  trip: TripDto = {
    id: 0,
    name: '',
    startDate: new Date(),
    endDate: new Date(),
    ownerName: null,
  };

  openTripNote = false;
  tripNoteExists = false;
  tripNotePreview = '';

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private trips: TripService,
    private toastr: ToastrService,
    private locationService: LocationService,
    private modalService: NgbModal,
    private documentsService: DocumentsService,
  ) {
    //this loads the google maps api and allows for dynamic library import at runtime
    //has been copied 1 to 1 from maps api docs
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

  mapOptions: google.maps.MapOptions = {
    center: { lat: 48.2082, lng: 16.3738 },
    zoom: 12,
    fullscreenControl: false,
    streetViewControl: false,
    mapTypeControl: false,
    cameraControl: false,
    mapId: environment.googleMapsMapId,
  };

  async onMapReady(map: google.maps.Map) {
    await google.maps.importLibrary('places');
    map.controls[google.maps.ControlPosition.TOP_LEFT].push(this.searchElement.nativeElement);

    //add event listener when element is selected in search
    this.searchElement.nativeElement.addEventListener('gmp-select', async (ev: any) => {
      const placePrediction = ev.placePrediction;

      let place = await placePrediction.toPlace();
      await place.fetchFields({ fields: ['displayName', 'formattedAddress', 'location'] });

      const modalRef = this.modalService.open(ConfirmDialogComponent);
      modalRef.componentInstance.placeName = place.displayName;

      try {
        const confirmed = await modalRef.result;
        if (confirmed) {
          const startDate = new Date(confirmed.startDate);
          const endDate = new Date(confirmed.endDate);

          const mockEvent = {
            latLng: place.location,
          } as google.maps.MapMouseEvent;

          await this.addMarker(mockEvent, startDate, endDate, place.displayName);

          if (place.viewport) {
            map.fitBounds(place.viewport);
          } else {
            map.setCenter(place.location);
            map.setZoom(15);
          }
        }
      } catch (error) {
        if (error === 'cancel' || error === 'backdrop click') {
          this.toastr.error('Failed to add location to trip');
          console.error('Error adding location:', error);
        }
      }
    });
  }

  async onMapClick(event: google.maps.MapMouseEvent) {
    if (!event.latLng) return;

    const geocoder = new google.maps.Geocoder();
    try {
      const response = await geocoder.geocode({
        location: event.latLng,
      });

      if (response.results[0]) {
        const place = response.results[0];
        const modalRef = this.modalService.open(ConfirmDialogComponent);
        modalRef.componentInstance.placeName = place.formatted_address;

        try {
          const confirmed = await modalRef.result;
          if (confirmed) {
            const startDate = new Date(confirmed.startDate);
            const endDate = new Date(confirmed.endDate);
            await this.addMarker(event, startDate, endDate, place.formatted_address);
          }
        } catch (error) {
          if (error === 'cancel' || error === 'backdrop click') {
            this.toastr.error('Failed to add location to trip');
            console.error('Error adding location:', error);
          }
        }
      }
    } catch (error) {
      console.error('Geocoding failed:', error);
    }
  }

  markers: google.maps.marker.AdvancedMarkerElement[] = [];

  async addMarker(
    event: google.maps.MapMouseEvent,
    startDate: Date,
    endDate: Date,
    locationName: string,
  ) {
    const locationObservable = this.locationService.createLocation(
      event,
      this.trip.id,
      startDate,
      endDate,
      locationName,
    );

    if (locationObservable) {
      locationObservable.subscribe({
        next: async location => {
          const { AdvancedMarkerElement } = (await google.maps.importLibrary(
            'marker',
          )) as google.maps.MarkerLibrary;

          const marker = new AdvancedMarkerElement({
            position: { lat: location.latitude, lng: location.longitude },
            map: this.map.googleMap,
            title: location.locationName,
          });
          this.markers.push(marker);
        },
        error: error => {
          this.toastr.error('Failed to create location');
          console.error('Error creating location:', error);
        },
      });
    }
  }

  makers: MarkerClusterer | undefined;

  private async loadTripLocations(tripId: number) {
    this.trips.getAllLocationsOfTripById(tripId).subscribe({
      next: async nestedLocations => {
        try {
          const allPlaceLocations = this.extractPlaceLocations(nestedLocations);
          await this.processAndDisplayMarkers(allPlaceLocations);
        } catch (error) {
          console.error('Error creating markers:', error);
          this.toastr.error('Failed to display locations on map');
        }
      },
      error: error => {
        console.error('Error loading locations:', error);
        this.toastr.error('Failed to load trip locations');
      },
    });
  }

  private extractPlaceLocations(locations: LocationDto[]): LocationDto[] {
    const allPlaceLocations: LocationDto[] = [];

    const extractPlaces = (locations: LocationDto[]) => {
      locations.forEach(location => {
        if (location.type === 'PLACE') {
          allPlaceLocations.push(location);
        }
        if (location.children && location.children.length > 0) {
          extractPlaces(location.children);
        }
      });
    };

    extractPlaces(locations);
    return allPlaceLocations;
  }

  private async processAndDisplayMarkers(allPlaceLocations: any[]) {
    const { AdvancedMarkerElement } = (await google.maps.importLibrary(
      'marker',
    )) as google.maps.MarkerLibrary;

    this.clearPreviousMarkers();

    const { markers, bounds } = this.createMarkers(allPlaceLocations, AdvancedMarkerElement);

    if (this.map.googleMap) {
      this.configureMarkerClustering(markers);
      this.adjustMapView(allPlaceLocations, bounds);
    }
  }

  private createMarkers(
    allPlaceLocations: any[],
    AdvancedMarkerElement: any,
  ): { markers: google.maps.marker.AdvancedMarkerElement[]; bounds: google.maps.LatLngBounds } {
    const bounds = new google.maps.LatLngBounds();
    const markers: google.maps.marker.AdvancedMarkerElement[] = [];

    allPlaceLocations.forEach(location => {
      if (location.latitude != null && location.longitude != null && location.locationName) {
        const position = {
          lat: location.latitude,
          lng: location.longitude,
        };

        console.log(
          `Adding marker for: ${location.locationName} at lat: ${position.lat}, lng: ${position.lng}`,
        );

        const marker = new AdvancedMarkerElement({
          position,
          title: location.locationName,
        });

        markers.push(marker);
        bounds.extend(position);
      } else {
        console.warn('Skipping marker for location due to missing data:', location);
      }
    });

    console.log('Total AdvancedMarkerElements prepared:', markers.length);

    return { markers, bounds };
  }

  private clearPreviousMarkers() {
    if (this.makers) {
      this.makers.clearMarkers();
      this.makers = undefined;
    }
    this.markers = [];
  }

  private configureMarkerClustering(markers: google.maps.marker.AdvancedMarkerElement[]) {
    const algorithmOptions = {
      maxZoom: 15,
      radius: 60,
    };

    if (this.makers) {
      this.makers.clearMarkers();
      this.makers.addMarkers(markers);
    } else {
      this.makers = new MarkerClusterer({
        map: this.map.googleMap,
        markers: markers,
        algorithm: new SuperClusterAlgorithm(algorithmOptions),
      });
    }
  }

  private adjustMapView(allPlaceLocations: any[], bounds: google.maps.LatLngBounds) {
    if (allPlaceLocations.length > 0) {
      this.map.googleMap?.fitBounds(bounds);

      if (allPlaceLocations.length === 1) {
        this.map.googleMap?.setZoom(15);
      }
    } else {
      this.map.googleMap?.setCenter(this.mapOptions.center);
      this.map.googleMap?.setZoom(this.mapOptions.zoom);
    }
  }

  ngOnInit() {
    this.fetchTrips();
    this.loadTripLocations(this.route.snapshot.params['id']);
    this.trips.receiveNote(this.route.snapshot.params['id']).subscribe({
      next: value => {
        this.tripNoteExists = value.content !== null;
        this.tripNotePreview = value.content;
      },
      error: err => {
        this.tripNoteExists = false;
      },
    });
  }

  fetchTrips() {
    const id = this.route.snapshot.params['id'];
    this.trips.getTripById(id).subscribe({
      next: trip => {
        this.trip = trip;
      },
      error: err => {
        this.toastr.error('The trip could not be found');
        this.router.navigate(['/trips/list']);
      },
    });
  }

  formatDate(dateInput: Date): string {
    const date = new Date(dateInput);
    const locale: string = 'de-at';
    const options: Intl.DateTimeFormatOptions = {
      day: '2-digit',
      month: '2-digit',
      year: 'numeric',
    };
    return new Intl.DateTimeFormat(locale, options).format(date);
  }

  toggleModal() {
    if (this.isModalOpen) {
      this.container.clear();
      this.modalRef = null;
    } else {
      this.modalRef = this.container.createComponent(TripUpdateComponent);
      this.modalRef.instance.loadedFromDetails = true;
      this.modalRef.instance.close?.subscribe(() => this.toggleModal());
      this.modalRef.instance.updateTrip?.subscribe(() => {
        this.fetchTrips();
        this.isModalOpen = false;
        this.container.clear();
        this.modalRef = null;
      });
    }
    this.isModalOpen = !this.isModalOpen;
  }

  /** Dragging Logic Section **/
  isDragging = false;
  offsetX = 0;
  offsetY = 0;
  position = { x: 100, y: 100 };

  onMouseDown(event: MouseEvent): void {
    this.isDragging = true;
    this.offsetX = event.clientX - this.position.x;
    this.offsetY = event.clientY - this.position.y;
  }

  onMouseMove(event: MouseEvent): void {
    if (this.isDragging) {
      this.position.x = event.clientX - this.offsetX;
      this.position.y = event.clientY - this.offsetY;
    }
  }

  onMouseUp(): void {
    this.isDragging = false;
  }

  get styles() {
    return {
      left: `${this.position.x}px`,
      top: `${this.position.y}px`,
    };
  }

  @ViewChild('tripNoteContainer', { read: ViewContainerRef, static: true })
  tripNoteContainer!: ViewContainerRef;

  openNoteView = (openOnly: boolean = false, openEdit: boolean = false) => {
    if (!openOnly) {
      this.openTripNote = !this.openTripNote;
    } else {
      this.openTripNote = true;
      this.tripNoteContainer.clear();
    }
    if (!this.openTripNote) {
      this.tripNoteContainer.clear();
    } else {
      const ref = this.tripNoteContainer.createComponent(NoteViewComponent);
      ref.instance.readOnly = this.tripNoteExists && !openEdit;
      ref.instance.name = 'Trip';
      ref.instance.noteParentId = this.trip.id;
      ref.instance.deleteNote = this.deleteNote;
      ref.instance.saveNote = (note: NoteDto) => {
        return this.trips.setNote(this.trip.id, note);
      };
      ref.instance.fetchNote = () => {
        return this.trips.receiveNote(this.trip.id);
      };
      ref.instance.close?.subscribe(() => this.openNoteView());
      ref.instance.updateNoteContent?.subscribe(content => this.passTripNotePreview(true, content));
      const rect = document.getElementById('trip-note-add').getBoundingClientRect();
      ref.instance.position = { x: rect.right + 10, y: rect.top };
    }
  };

  passTripNotePreview(exists, content) {
    this.tripNoteExists = exists && content !== null;
    this.tripNotePreview = content;
  }

  deleteNote = () => {
    console.log('Delete');
    const ref = this.modalService.open(DeleteConfirmationModalComponent);
    ref.componentInstance.message = 'Are you sure you want to delete the note of the Trip';

    ref.result.then(result => {
      if (result === 'delete') {
        this.trips.setNote(this.trip.id, { content: null }).subscribe({
          next: value => {
            this.passTripNotePreview(false, null);
            if (this.openTripNote) {
              this.openNoteView();
            }
            this.toastr.success('Note was deleted successfully');
          },
          error: err => {
            this.toastr.error('Note was not deleted');
          },
        });
      }
    });
  };

  openDocumentsPopup() {
    this.dialog.open(DocumentsDialogComponent, {
      width: '500px',
      height: '600px',
      data: {
        uploadFunction: (file: File) =>
          this.documentsService.uploadDocumentToTrip(this.trip.id, file),
      },
    });
  }
}
