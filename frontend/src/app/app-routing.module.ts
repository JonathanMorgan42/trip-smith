import { NgModule } from '@angular/core';
import { mapToCanActivate, RouterModule, Routes } from '@angular/router';
import { HomeComponent } from './components/home/home.component';
import { AuthGuard } from './guards/auth.guard';
import { ListTripsComponent } from './components/trips/list-trips/list-trips.component';
import { OAuthCallbackComponent } from './components/auth/oauth-callback/oauth-callback.component';
import { TripCreateComponent } from './components/trips/trip-create/trip-create.component';
import { TripUpdateComponent } from './components/trips/trip-update/trip-update.component';
import { TripDetailsComponent } from './components/trips/trip-details/trip-details.component';
import { ErrorComponent } from './components/error/error.component';

const routes: Routes = [
  { path: '', component: HomeComponent },
  { path: 'error/:code', component: ErrorComponent },
  { path: 'login/oauth2/success', component: OAuthCallbackComponent },
  {
    path: 'trips',
    canActivate: mapToCanActivate([AuthGuard]),
    children: [
      {
        path: 'create',
        component: TripCreateComponent,
      },
      {
        path: ':id/details',
        component: TripDetailsComponent,
      },
      {
        path: 'list',
        component: ListTripsComponent,
      },
      {
        path: ':id/update',
        component: TripUpdateComponent,
      },
      {
        path: '**',
        redirectTo: 'list',
      },
    ],
  },
  { path: '**', redirectTo: '/error/404' },
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule],
})
export class AppRoutingModule {}
