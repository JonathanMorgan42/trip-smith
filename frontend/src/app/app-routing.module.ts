import { NgModule } from '@angular/core';
import { mapToCanActivate, RouterModule, Routes } from '@angular/router';
import { HomeComponent } from './components/home/home.component';
import { AuthGuard } from './guards/auth.guard';
import { MessageComponent } from './components/message/message.component';

const routes: Routes = [
  { path: '', component: HomeComponent },
  { path: 'message', canActivate: mapToCanActivate([AuthGuard]), component: MessageComponent },
];

@NgModule({
  imports: [RouterModule.forRoot(routes, { useHash: true })],
  exports: [RouterModule],
})
export class AppRoutingModule {}
