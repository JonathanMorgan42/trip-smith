import { NgModule } from '@angular/core';
import { mapToCanActivate, RouterModule, Routes } from '@angular/router';
import { HomeComponent } from './components/home/home.component';
import { AuthGuard } from './guards/auth.guard';
import { MessageComponent } from './components/message/message.component';
import { OAuthCallbackComponent } from './components/auth/oauth-callback/oauth-callback.component';

const routes: Routes = [
  { path: '', component: HomeComponent },
  { path: 'message', canActivate: mapToCanActivate([AuthGuard]), component: MessageComponent },
  { path: 'login/oauth2/success', component: OAuthCallbackComponent },
];

@NgModule({
  imports: [RouterModule.forRoot(routes, { useHash: true })],
  exports: [RouterModule],
})
export class AppRoutingModule {}
