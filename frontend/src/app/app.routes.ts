import { Routes } from '@angular/router';
import { CarsPage } from './cars-page/cars-page';
import { LoginPage } from './login-page/login-page';
import { ReservationsPage } from './reservations-page/reservations-page';

export const routes: Routes = [
  { path: 'cars', component: CarsPage },
  { path: 'reservations', component: ReservationsPage },
  { path: 'login', component: LoginPage },
  { path: '', redirectTo: 'cars', pathMatch: 'full' },
];
