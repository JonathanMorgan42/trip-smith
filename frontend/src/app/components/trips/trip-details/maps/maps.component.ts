import {
  Component,
  CUSTOM_ELEMENTS_SCHEMA,
  ElementRef,
  EventEmitter,
  Input,
  NgZone,
  OnChanges,
  OnInit,
  Output,
  SimpleChanges,
  ViewChild,
  ApplicationRef,
  ComponentFactoryResolver,
  Injector,
  ComponentRef as AngularComponentRef,
} from '@angular/core';
import { environment } from '../../../../../environments/environment';
import { ConfirmDialogComponent } from '../confirm-dialog/confirm-dialog.component';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap';
import { GoogleMap, GoogleMapsModule } from '@angular/google-maps';
import { ToastrService } from 'ngx-toastr';
import { MarkerClusterer, SuperClusterAlgorithm } from '@googlemaps/markerclusterer';
import { LocationDto } from '../../../../dtos/LocationDto';
import { TripDto } from '../../../../dtos/TripDto';

export interface AddLocationEvent {
  mouseEvent: google.maps.MapMouseEvent;
  startDate: Date;
  endDate: Date;
  locationName: string;
}

interface MapMouseEventWithPlaceId extends google.maps.MapMouseEvent {
  placeId?: string;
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

  private activeInfoWindow: google.maps.InfoWindow | null = null;
  private activeComponentRef: AngularComponentRef<ConfirmDialogComponent> | null = null;
  private tempMarker: google.maps.marker.AdvancedMarkerElement | null = null;

  markerClusterer: MarkerClusterer | undefined;

  @Input()
  placeLocations: LocationDto[] = [];

  @Input()
  trip: TripDto;

  @Input()
  private shouldRecenter = true;


  polylines: google.maps.Polyline[] = [];

  @Input()
  encodedPolyline?: string; // Add this input to receive the encoded polyline

  @ViewChild('search', { static: true, read: ElementRef })
  searchElement!: ElementRef<HTMLElement>;
  @ViewChild(GoogleMap, { static: true })
  map!: GoogleMap;

  @Output()
  addLocation = new EventEmitter<AddLocationEvent>();

  markers: google.maps.marker.AdvancedMarkerElement[] = [];


  private initDone: Promise<void>;
  private isMapReady = false;

  constructor(
    private readonly modalService: NgbModal,
    private readonly toastr: ToastrService,
    private appRef: ApplicationRef,
    private injector: Injector,
    private resolver: ComponentFactoryResolver,
    private zone: NgZone,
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

  // function to detect POI clicks
  private isIconMouseEvent(
    event: google.maps.MapMouseEvent | google.maps.IconMouseEvent,
  ): event is google.maps.IconMouseEvent {
    return 'placeId' in event;
  }

  ngOnChanges(changes: SimpleChanges) {
    if (changes['placeLocations'] && this.isMapReady) {
      console.log('Place locations changed, updating markers');
      this.initDone.then(() => {
        this.processAndDisplayMarkers();
      });
    }

    // ADD THIS BLOCK:
    if (changes['encodedPolyline'] && this.isMapReady && this.encodedPolyline) {
      this.initDone.then(() => {
        this.displayEncodedPolyline(this.encodedPolyline!);
      });
    }
  }

  ngOnInit() {
    this.initDone = (async () => {
      await google.maps.importLibrary('places');
      await google.maps.importLibrary('marker');
      await google.maps.importLibrary('core');
      await google.maps.importLibrary('geometry'); // Add this line

    })();
  }

  async onMapReady(map: google.maps.Map) {
    this.isMapReady = true;

    // Process any existing markers
    if (this.placeLocations.length > 0) {
      await this.initDone;
      this.processAndDisplayMarkers();
    }

    if (this.encodedPolyline) {
      await this.initDone;
      this.displayEncodedPolyline(this.encodedPolyline);
    }

    map.controls[google.maps.ControlPosition.TOP_LEFT].push(this.searchElement.nativeElement);

    //add event listener when element is selected in search
    this.searchElement.nativeElement.addEventListener('gmp-select', async (ev: any) => {
      const placePrediction = ev.placePrediction;

      let place = await placePrediction.toPlace();
      await place.fetchFields({ fields: ['displayName', 'formattedAddress', 'location'] });

      const modalRef = this.modalService.open(ConfirmDialogComponent);
      modalRef.componentInstance.placeName = place.displayName;
      modalRef.componentInstance.trip = this.trip;

      try {
        const confirmed = await modalRef.result;
        if (confirmed) {
          const startDate = new Date(confirmed.startDate);
          const endDate = new Date(confirmed.endDate);

          const mockEvent = {
            latLng: place.location,
          } as google.maps.MapMouseEvent;

          this.addTemporaryMarker(place.location, place.displayName);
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

          this.toastr.success('Location added to trip successfully!');
        }
      } catch (error) {
        if (error === 'cancel' || error === 'backdrop click' || error === 0) {
          this.toastr.info('Adding location to trip cancelled.');
        } else {
          this.toastr.error('Failed to add location to trip');
          console.error('Error adding location:', error);
        }
      }
    });

    // poi case handling
    map.addListener('click', (event: google.maps.MapMouseEvent | google.maps.IconMouseEvent) => {
      //need to wrap this in zone, as the event happens outside angular context, so angular knows when the state changes and lifecycle is triggered properly
      this.zone.run(() => {
        if (this.isIconMouseEvent(event)) {
          console.log('POI click detected for placeId:', event.placeId);

          // Stop the default POI InfoWindow from showing
          event.stop();

          if (event.placeId) {
            this.handlePoiClick(event, map);
          }
        } else {
          console.log('Regular map click detected');
          this.onMapClick(event);
        }
      });
    });
  }

  private addTemporaryMarker(position: google.maps.LatLng, title: string) {
    if (!this.map.googleMap) return;

    const tempMarker = new google.maps.marker.AdvancedMarkerElement({
      position,
      title,
      map: this.map.googleMap,
    });

    this.markers.push(tempMarker);
    if (this.markerClusterer) {
      this.markerClusterer.addMarker(tempMarker);
    }
  }

  async onMapClick(event: google.maps.MapMouseEvent) {
    if ((event as any).placeId) return;

    if (!event.latLng || !this.map.googleMap) return;

    if (this.tempMarker) {
      this.tempMarker.map = null;
      this.tempMarker = null;
    }
    if (this.activeInfoWindow) {
      this.activeInfoWindow.close();
    }

    this.tempMarker = new google.maps.marker.AdvancedMarkerElement({
      position: event.latLng,
      map: this.map.googleMap,
      title: 'Temporary Location',
    });

    const geocoder = new google.maps.Geocoder();
    try {
      const response = await geocoder.geocode({
        location: event.latLng,
      });

      if (response.results[0]) {
        const place = response.results[0];
        const placeNameStr = place.formatted_address;

        const confirmedData = await this.openInfoWindow(
          this.tempMarker,
          this.map.googleMap,
          placeNameStr,
        );

        const startDate = new Date(confirmedData.startDate);
        const endDate = new Date(confirmedData.endDate);

        // Convert temp marker to permanent marker
        if (this.tempMarker) {
          this.tempMarker.title = placeNameStr;
          this.markers.push(this.tempMarker);
          if (this.markerClusterer) {
            this.markerClusterer.addMarker(this.tempMarker);
          }
          this.tempMarker = null;
        }

        this.addLocation.emit({
          mouseEvent: event,
          startDate,
          endDate,
          locationName: placeNameStr,
        });

        this.toastr.success('Location added to trip successfully!');
      } else {
        this.toastr.error('Could not find address for this location.');
        if (this.tempMarker) {
          this.tempMarker.map = null;
          this.tempMarker = null;
        }
      }
    } catch (error) {
      if (error === 'cancel' || error === 'closeclick') {
        this.toastr.info('Adding location to trip cancelled.');
      } else {
        this.toastr.error('Failed to add location to trip.');
        console.error('Error adding location:', error);
      }
      if (this.tempMarker) {
        this.tempMarker.map = null;
        this.tempMarker = null;
      }
    }
  }

  private openInfoWindow(
    marker: google.maps.marker.AdvancedMarkerElement,
    map: google.maps.Map,
    placeName: string,
  ): Promise<{ startDate: Date; endDate: Date }> {
    return new Promise((resolve, reject) => {
      try {
        if (this.activeInfoWindow) {
          this.activeInfoWindow.close();
        }
        if (this.activeComponentRef) {
          if (!this.activeComponentRef.hostView.destroyed) {
            this.appRef.detachView(this.activeComponentRef.hostView);
          }
          this.activeComponentRef.destroy();
          this.activeComponentRef = null;
        }

        console.log('Creating dynamic component for:', placeName);
        const factory = this.resolver.resolveComponentFactory(ConfirmDialogComponent);
        const componentRef = factory.create(this.injector);
        this.activeComponentRef = componentRef;

        componentRef.instance.placeName = placeName;
        componentRef.instance.trip = this.trip;

        const subscriptions = [
          componentRef.instance.confirmed.subscribe((data: { startDate: Date; endDate: Date }) => {
            console.log('Confirmed with data:', data);
            performCleanupAndClose();
            resolve(data);
          }),
          componentRef.instance.cancelled.subscribe(() => {
            console.log('Cancelled');
            performCleanupAndClose();
            reject('cancel');
          }),
        ];

        this.appRef.attachView(componentRef.hostView);
        componentRef.changeDetectorRef.detectChanges();
        const componentElement = (componentRef.hostView as any).rootNodes[0] as HTMLElement;

        const infoWindow = new google.maps.InfoWindow({
          content: componentElement,
          maxWidth: 350,
          ariaLabel: marker.title || 'Location Details',
        });
        this.activeInfoWindow = infoWindow;

        const performCleanupAndClose = (isInfoWindowCloseClick: boolean = false) => {
          subscriptions.forEach(sub => sub.unsubscribe());

          if (this.activeInfoWindow === infoWindow) {
            if (!isInfoWindowCloseClick) {
              this.activeInfoWindow.close();
            }
            this.activeInfoWindow = null;
          }
          if (this.activeComponentRef === componentRef) {
            if (!componentRef.hostView.destroyed) {
              this.appRef.detachView(componentRef.hostView);
            }
            componentRef.destroy();
            this.activeComponentRef = null;
          }
        };

        infoWindow.addListener('closeclick', () => {
          console.log('InfoWindow close clicked');
          if (!subscriptions.some(s => s.closed)) {
            reject('closeclick');
          }
          performCleanupAndClose(true);
        });

        console.log('Opening InfoWindow');
        infoWindow.open({
          anchor: marker,
          map: map,
        });
      } catch (error) {
        console.error('Error in openInfoWindow:', error);
        reject(error);
      }
    });
  }

  moveToPlaces(places: LocationDto[]) {
    const bounds = new google.maps.LatLngBounds();
    for (let place of places) {
      bounds.extend({ lat: place.latitude, lng: place.longitude });
    }
    this.adjustMapView(places, bounds);
  }

  private async handlePoiClick(event: google.maps.IconMouseEvent, map: google.maps.Map) {
    if (!event.latLng || !event.placeId) return;

    if (this.tempMarker) {
      this.tempMarker.map = null;
      this.tempMarker = null;
    }
    if (this.activeInfoWindow) {
      this.activeInfoWindow.close();
    }

    // Create temporary marker for the POI
    this.tempMarker = new google.maps.marker.AdvancedMarkerElement({
      position: event.latLng,
      map: map,
      title: 'POI Location',
    });

    try {
      const { Place } = (await google.maps.importLibrary('places')) as google.maps.PlacesLibrary;
      const place = new Place({
        id: event.placeId,
      });

      await place.fetchFields({
        fields: ['displayName', 'formattedAddress', 'location'],
      });

      const placeName = place.displayName || place.formattedAddress || 'Unknown Place';

      const confirmedData = await this.openInfoWindow(this.tempMarker, map, placeName);

      const startDate = new Date(confirmedData.startDate);
      const endDate = new Date(confirmedData.endDate);

      // Convert temp marker to permanent marker
      if (this.tempMarker) {
        this.tempMarker.title = placeName;
        this.markers.push(this.tempMarker);
        if (this.markerClusterer) {
          this.markerClusterer.addMarker(this.tempMarker);
        }
        this.tempMarker = null;
      }

      this.addLocation.emit({
        mouseEvent: event,
        startDate,
        endDate,
        locationName: placeName,
      });

      this.toastr.success('Location added to trip successfully!');
    } catch (error) {
      if (error === 'cancel' || error === 'closeclick') {
        this.toastr.info('Adding location to trip cancelled.');
      } else {
        this.toastr.error('Failed to add POI location to trip.');
        console.error('Error adding POI location:', error);
      }
      if (this.tempMarker) {
        this.tempMarker.map = null;
        this.tempMarker = null;
      }
    }
  }

  private createMarkers(allPlaceLocations: LocationDto[]): {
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
          map: this.map.googleMap,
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
    this.markers.forEach(marker => {
      marker.map = null;
    });

    if (this.markerClusterer) {
      this.markerClusterer.clearMarkers();
      this.markerClusterer = undefined;
    }
    this.markers = [];
  }

  private processAndDisplayMarkers() {
    this.clearPreviousMarkers();

    const { markers, bounds } = this.createMarkers(this.placeLocations);
    this.markers = markers;

    if (this.map.googleMap) {
      this.configureMarkerClustering(markers);
      if (this.shouldRecenter) {
        this.adjustMapView(this.placeLocations, bounds);
      }
      this.shouldRecenter = false;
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

  private displayEncodedPolyline(encodedPath: string, options?: google.maps.PolylineOptions) {
    if (!this.map.googleMap || !encodedPath) return;

    this.clearPolylines();
    const decodedPath = google.maps.geometry.encoding.decodePath(encodedPath);

    const polylineOptions: google.maps.PolylineOptions = {
      path: decodedPath,
      geodesic: true,
      strokeColor: '#4285F4',
      strokeOpacity: 0.8,
      strokeWeight: 4,
      ...options
    };

    const polyline = new google.maps.Polyline(polylineOptions);
    polyline.setMap(this.map.googleMap);
    this.polylines.push(polyline);

    // Add click listener to show route info
    polyline.addListener('click', (event: google.maps.MapMouseEvent) => {
      this.showRouteInfo(event.latLng!, polyline);
    });
  }

  private showRouteInfo(position: google.maps.LatLng, polyline: google.maps.Polyline) {
    if (this.activeInfoWindow) {
      this.activeInfoWindow.close();
    }

    const content = `
    <div style="padding: 8px; min-width: 120px;">
      <div style="font-weight: bold; color: #333; margin-bottom: 4px;">Route Info</div>
      <div style="color: #666; font-size: 14px;">
        <div>📍 34</div>}
        <div>🕒 234}</div>}
      </div>
    </div>
  `;

    this.activeInfoWindow = new google.maps.InfoWindow({
      content: content,
      position: position
    });

    this.activeInfoWindow.open(this.map.googleMap);
  }

  private clearPolylines() {
    this.polylines.forEach(polyline => {
      polyline.setMap(null);
    });
    this.polylines = [];
  }

}
