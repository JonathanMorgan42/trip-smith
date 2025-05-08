import { NgModule } from '@angular/core';
import { mapToCanActivate, RouterModule, Routes } from '@angular/router';
import { HomeComponent } from './components/home/home.component';
import { LoginComponent } from './components/login/login.component';
import { ListTripsComponent } from './components/trips/list-trips/list-trips.component';
import { AuthGuard } from './guards/auth.guard';
import { TripCreateComponent } from './components/trips/trip-create/trip-create.component';

const routes: Routes = [
  { path: '', component: HomeComponent },
  { path: 'login', component: LoginComponent },
  { path: 'trips/list', canActivate: mapToCanActivate([AuthGuard]), component: ListTripsComponent },
  {
    path: 'trips/create',
    canActivate: mapToCanActivate([AuthGuard]),
    component: TripCreateComponent,
  },
];

@NgModule({
  imports: [RouterModule.forRoot(routes, { useHash: true })],
  exports: [RouterModule],
})
export class AppRoutingModule {}
