import { HttpErrorResponse } from '@angular/common/http';

export function errorMessage(err: unknown): string {
  if (err instanceof HttpErrorResponse) {
    if (err.status === 0) return 'Gateway injoignable';
    if (err.status === 401) return 'Non authentifié';
    if (err.status === 403) return 'Accès refusé (rôle ADMIN requis)';
    try {
      const body = typeof err.error === 'string' ? JSON.parse(err.error) : err.error;
      if (body?.error) return body.error;
    } catch { /* ignore */ }
    return `Erreur ${err.status}`;
  }
  return String(err);
}
