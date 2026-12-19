import { Routes } from '@angular/router';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'cuentas/1' },
  {
    path: 'cuentas/:cuentaId',
    loadComponent: () =>
      import('../Pages/Cuenta_Detalle/cuenta-detalle').then(
        (m) => m.CuentaDetallePage
      ),
  },
  { path: '**', redirectTo: 'cuentas/1' },
];
