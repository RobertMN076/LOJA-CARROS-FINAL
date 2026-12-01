import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { AuthService } from './auth.service';

export const authInterceptor: HttpInterceptorFn = (requisicao, proximo) => {
  if (!requisicao.url.startsWith('/api/')) return proximo(requisicao);
  const token = inject(AuthService).token();
  return proximo(token ? requisicao.clone({ setHeaders: { Authorization: `Bearer ${token}` } }) : requisicao);
};
