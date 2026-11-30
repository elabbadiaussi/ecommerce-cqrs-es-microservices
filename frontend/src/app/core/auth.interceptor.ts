import { HttpInterceptorFn } from '@angular/common/http';
import { from, switchMap } from 'rxjs';
import { API_URL } from './config';
import { keycloak } from './auth';

/** Ajoute le token JWT Keycloak (Bearer) à chaque appel vers la Gateway */
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  if (!req.url.startsWith(API_URL) || !keycloak.authenticated) {
    return next(req);
  }
  return from(keycloak.updateToken(30).catch(() => false)).pipe(
    switchMap(() =>
      next(req.clone({ setHeaders: { Authorization: `Bearer ${keycloak.token}` } }))
    )
  );
};
