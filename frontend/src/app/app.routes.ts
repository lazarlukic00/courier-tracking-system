import { Routes } from '@angular/router';
import { Login } from './features/auth/login/login';
import { ShipmentList } from './features/shipments/shipment-list/shipment-list';
import { MainLayout } from './core/layout/main-layout/main-layout';
import { authGuard, guestGuard } from './core/auth/auth.guard';

export const routes: Routes = [
  { path: 'login', component: Login, canActivate: [guestGuard] },
  {
    path: '',
    component: MainLayout,
    canActivate: [authGuard],
    children: [
      { path: 'shipments', component: ShipmentList },
      { path: '', redirectTo: 'shipments', pathMatch: 'full' },
    ],
  },
  { path: '**', redirectTo: 'shipments' },
];