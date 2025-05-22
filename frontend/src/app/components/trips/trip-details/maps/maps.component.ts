import {
  Component,
  CUSTOM_ELEMENTS_SCHEMA,
  ElementRef,
  EventEmitter,
  Input,
  OnChanges,
  OnInit,
  Output,
  SimpleChanges,
  ViewChild,
} from '@angular/core';
import { environment } from '../../../../../environments/environment';
import { ConfirmDialogComponent } from '../confirm-dialog/confirm-dialog.component';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap';
import { GoogleMap, GoogleMapsModule } from '@angular/google-maps';
import { ToastrService } from 'ngx-toastr';
import { MarkerClusterer, SuperClusterAlgorithm } from '@googlemaps/markerclusterer';
import { LocationDto } from '../../../../dtos/LocationDto';

export interface AddLocationEvent {
  mouseEvent: google.maps.MapMouseEvent;
  startDate: Date;
  endDate: Date;
  locationName: string;
}

@Component({
  selector: 'app-maps',
  imports: [GoogleMapsModule],
  standalone: true,
  templateUrl: './maps.component.html',
  styleUrl: './maps.component.scss',
  schemas: [CUSTOM_ELEMENTS_SCHEMA],
})
export class MapsComponent implements OnInit, OnChanges {
  mapOptions: google.maps.MapOptions = {
    center: { lat: 48.2082, lng: 16.3738 },
    zoom: 12,
    fullscreenControl: false,
    streetViewControl: false,
    mapTypeControl: false,
    cameraControl: false,
    mapId: environment.googleMapsMapId,
  };

  markerClusterer: MarkerClusterer | undefined;

  @Input()
  placeLocations: LocationDto[] = [];

  @ViewChild('search', { static: true, read: ElementRef })
  searchElement!: ElementRef<HTMLElement>;
  @ViewChild(GoogleMap, { static: true })
  map!: GoogleMap;

  @Output()
  addLocation = new EventEmitter<AddLocationEvent>();

  markers: google.maps.marker.AdvancedMarkerElement[];

  private initDone: Promise<void>;

  constructor(
    private readonly modalService: NgbModal,
    private readonly toastr: ToastrService,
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

  ngOnChanges(changes: SimpleChanges) {
    console.log('on changes called');
    if (this.initDone) {
      this.initDone.then(() => {
        this.processAndDisplayMarkers();
      });
    }
  }

  ngOnInit() {
    console.log('on init called');
    this.initDone = (async () => {
      await google.maps.importLibrary('places');
      await google.maps.importLibrary('marker');
      await google.maps.importLibrary('core');
    })();
  }

  async onMapReady(map: google.maps.Map) {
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

          this.addLocation.emit({
            mouseEvent: mockEvent,
            startDate,
            endDate,
            locationName: place.displayName,
          });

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

            this.addLocation.emit({
              mouseEvent: event,
              startDate,
              endDate,
              locationName: place.formatted_address,
            });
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

  private createMarkers(allPlaceLocations: any[]): {
    markers: google.maps.marker.AdvancedMarkerElement[];
    bounds: google.maps.LatLngBounds;
  } {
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

        const marker = new google.maps.marker.AdvancedMarkerElement({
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
    if (this.markerClusterer) {
      this.markerClusterer.clearMarkers();
      this.markerClusterer = undefined;
    }
    this.markers = [];
  }

  private processAndDisplayMarkers() {
    this.clearPreviousMarkers();

    const { markers, bounds } = this.createMarkers(this.placeLocations);

    if (this.map.googleMap) {
      this.configureMarkerClustering(markers);
      this.adjustMapView(this.placeLocations, bounds);
    }
  }

  private configureMarkerClustering(markers: google.maps.marker.AdvancedMarkerElement[]) {
    const algorithmOptions = {
      maxZoom: 15,
      radius: 60,
    };

    if (this.markerClusterer) {
      this.markerClusterer.clearMarkers();
      this.markerClusterer.addMarkers(markers);
    } else {
      this.markerClusterer = new MarkerClusterer({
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
}
