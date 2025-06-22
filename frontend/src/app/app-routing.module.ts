import { NgModule } from '@angular/core';
import { mapToCanActivate, RouterModule, Routes } from '@angular/router';
import { AuthGuard } from './guards/auth.guard';
import { ListTripsComponent } from './components/trips/list-trips/list-trips.component';
import { OAuthCallbackComponent } from './components/auth/login/google-login/oauth-callback/oauth-callback.component';
import { TripCreateComponent } from './components/trips/trip-create/trip-create.component';
import { TripCreateUpdateComponent } from './components/trips/trip-create-update/trip-create-update.component';
import { TripDetailsComponent } from './components/trips/trip-details/trip-details.component';
import { ErrorComponent } from './components/error/error.component';
import { NotAuthGuard } from './guards/not-auth.guard';
import { AuthComponent } from './components/auth/auth.component';
import { InviteComponent } from './components/trips/invite/invite.component';
import { PasswordResetComponent } from './components/auth/password-reset/password-reset.component';
import { ForgotPasswordComponent } from './components/auth/forgot-password/forgot-password.component';

const routes: Routes = [
  { path: '', redirectTo: 'trips', pathMatch: 'full' },
  { path: 'login', component: AuthComponent, canActivate: mapToCanActivate([NotAuthGuard]) },
  { path: 'register', component: AuthComponent, canActivate: mapToCanActivate([NotAuthGuard]) },
  {
    path: 'forgot-password',
    component: ForgotPasswordComponent,
    canActivate: mapToCanActivate([NotAuthGuard]),
  },
  {
    path: 'reset-password',
    component: PasswordResetComponent,
    canActivate: mapToCanActivate([NotAuthGuard]),
  },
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
        path: 'invite/:token',
        component: InviteComponent,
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
        component: TripCreateUpdateComponent,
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
  imports: [RouterModule.forRoot(routes, { useHash: true })],
  exports: [RouterModule],
})
export class AppRoutingModule {}
