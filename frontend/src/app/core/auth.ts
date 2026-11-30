import Keycloak from 'keycloak-js';
import { KEYCLOAK_CONFIG } from './config';

export const keycloak = new Keycloak(KEYCLOAK_CONFIG);

export async function initKeycloak(): Promise<void> {
  await keycloak.init({
    onLoad: 'login-required',
    pkceMethod: 'S256',
    checkLoginIframe: false,
  });
}

export function username(): string {
  return (keycloak.tokenParsed as any)?.preferred_username ?? '';
}

export function hasRole(role: string): boolean {
  return keycloak.hasRealmRole(role);
}

export function isAdmin(): boolean {
  return hasRole('ADMIN');
}

export function logout(): void {
  keycloak.logout({ redirectUri: window.location.origin });
}
