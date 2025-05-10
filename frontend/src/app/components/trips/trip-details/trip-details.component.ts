import { Component, CUSTOM_ELEMENTS_SCHEMA, ElementRef, ViewChild } from '@angular/core';
import { GoogleMap, GoogleMapsModule } from '@angular/google-maps';
import { NgForOf } from '@angular/common';
import { environment } from '../../../../environments/environment';

@Component({
  selector: 'app-trip-details',
  imports: [GoogleMapsModule, NgForOf],
  templateUrl: './trip-details.component.html',
  standalone: true,
  styleUrl: './trip-details.component.scss',
  schemas: [CUSTOM_ELEMENTS_SCHEMA],
})
export class TripDetailsComponent {
  @ViewChild('search', { static: true, read: ElementRef })
  searchElement!: ElementRef<HTMLElement>;

  @ViewChild(GoogleMap, { static: true })
  map!: GoogleMap;

  constructor() {
    //this loads the google maps api and allows for dynamic library import at runtime
    (g => {
      var h,
        a,
        k,
        p = 'The Google Maps JavaScript API',
        c = 'google',
        l = 'importLibrary',
        q = '__ib__',
        m = document,
        b = window;
      b = b[c] || (b[c] = {});
      // @ts-ignore
      var d = b.maps || (b.maps = {}),
        r = new Set(),
        e = new URLSearchParams(),
        u = () =>
          h ||
          (h = new Promise(async (f, n) => {
            await (a = m.createElement('script'));
            e.set('libraries', [...r] + 'places');
            for (k in g)
              e.set(
                k.replace(/[A-Z]/g, t => '_' + t[0].toLowerCase()),
                g[k],
              );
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
    center: { lat: 48.2082, lng: 16.3738 }, // Default centre (Vienna)
    zoom: 12,
    // === Disable the controls you don't want ===========
    fullscreenControl: false,
    streetViewControl: false,
    mapTypeControl: false,
    cameraControl: false,

    // leave other UI alone (zoom, map‐type, etc.).
  };

  async onMapReady(map: google.maps.Map) {
    console.log('called');
    await google.maps.importLibrary('places');

    map.controls[google.maps.ControlPosition.TOP_LEFT].push(this.searchElement.nativeElement);

    //add event listener when element is selected in search
    this.searchElement.nativeElement.addEventListener('gmp-select', async (ev: any) => {
      const placePrediction = ev.placePrediction;

      let place = await placePrediction.toPlace();
      await place.fetchFields({ fields: ['displayName', 'formattedAddress', 'location'] });

      if (place.viewport) {
        map.fitBounds(place.viewport);
      } else {
        map.setCenter(place.location);
        map.setZoom(15);
      }
    });
  }
}
