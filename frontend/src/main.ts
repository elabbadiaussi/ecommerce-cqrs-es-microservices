import { bootstrapApplication } from '@angular/platform-browser';
import { appConfig } from './app/app.config';
import { App } from './app/app';
import { initKeycloak } from './app/core/auth';

// Authentification Keycloak (OAuth2 / OIDC, PKCE) avant le démarrage d'Angular
initKeycloak()
  .then(() => bootstrapApplication(App, appConfig))
  .catch((err) => {
    console.error(err);
    document.body.innerHTML = '<p style="padding:24px;font-family:sans-serif">Keycloak injoignable sur http://localhost:8080</p>';
  });
