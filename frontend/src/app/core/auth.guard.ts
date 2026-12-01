import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from './auth.service';

export const authGuard: CanActivateFn = (_rota, estado) => {
  const auth = inject(AuthService);
  return auth.autenticado() || inject(Router).createUrlTree(['/login'], { queryParams: { retorno: estado.url } });
};

export const adminGuard: CanActivateFn = (_rota, estado) => {
  const auth = inject(AuthService);
  const router = inject(Router);
  if (!auth.autenticado()) return router.createUrlTree(['/login'], { queryParams: { retorno: estado.url } });
  return auth.admin() || router.createUrlTree(['/acesso-negado']);
};

export const clienteGuard: CanActivateFn = (_rota, estado) => {
  const auth=inject(AuthService); const router=inject(Router);
  if(!auth.autenticado())return router.createUrlTree(['/login'],{queryParams:{retorno:estado.url}});
  return !auth.admin() || router.createUrlTree(['/acesso-negado']);
};
