import { Routes } from '@angular/router';
import { Login } from './features/auth/login/login';
import { ShipmentList } from './features/shipments/shipment-list/shipment-list';
import { authGuard, guestGuard } from './core/auth/auth.guard';

export const routes: Routes = [
  { path: 'login', component: Login, canActivate: [guestGuard] },
  { path: 'shipments', component: ShipmentList, canActivate: [authGuard] },
  { path: '', redirectTo: 'shipments', pathMatch: 'full' },
  { path: '**', redirectTo: 'shipments' },
];