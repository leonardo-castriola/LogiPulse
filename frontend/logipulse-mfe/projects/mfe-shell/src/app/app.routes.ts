import { Routes } from '@angular/router';
import { loadRemoteModule } from '@angular-architects/native-federation';

export const routes: Routes = [
  {
    path: '',
    pathMatch: 'full',
    redirectTo: 'remessas',
  },
  {
    path: 'remessas',
    loadChildren: () =>
      loadRemoteModule('mfe-remessas', './Routes').then((m) => m.routes),
  },
  {
    path: 'dashboard-sla',
    loadChildren: () =>
      loadRemoteModule('mfe-dashboard-sla', './Routes').then((m) => m.routes),
  },
];