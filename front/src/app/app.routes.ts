import { Routes } from '@angular/router';
import { LoginComponent } from './auth/login/login.component';
import { authGuard } from './guards/auth.guard';

export const routes: Routes = [
  { path: '', redirectTo: 'login', pathMatch: 'full' },
  { path: 'login', component: LoginComponent },
  {
    path: 'producto',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./producto/producto.component').then((m) => m.ProductoComponent),
  },
  {
    path: 'solicitudes',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./solicitudes/solicitudes.component').then((m) => m.SolicitudesComponent),
  },
  { path: '**', redirectTo: 'login' },
];
