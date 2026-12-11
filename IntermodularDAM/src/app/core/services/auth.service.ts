import { HttpClient, type HttpErrorResponse } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Capacitor } from '@capacitor/core';
import { catchError, of, tap, type Observable } from 'rxjs';

import { environment } from '../../../environments/environment';
import type { AppRole } from '../models/database.types';

export interface UsuarioSesion {
  id: string;
  email: string;
  nombre_completo: string;
  rol: AppRole;
}

export interface LoginResponse {
  autenticado: boolean;
  token?: string;
  usuario?: UsuarioSesion;
  mensaje: string;
}

@Injectable({
  providedIn: 'root',
})
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly apiBaseUrl = (Capacitor.isNativePlatform()
    ? environment.nativeApiBaseUrl
    : environment.apiBaseUrl
  ).replace(/\/+$/, '');

  private readonly usuarioState = signal<UsuarioSesion | null>(null);
  private readonly tokenState = signal<string | null>(null);

  readonly usuario = this.usuarioState.asReadonly();
  readonly token = this.tokenState.asReadonly();
  readonly autenticado = computed(() => this.usuarioState() !== null && this.tokenState() !== null);

  login(email: string, password: string): Observable<LoginResponse> {
    return this.http
      .post<LoginResponse>(`${this.apiBaseUrl}/auth/login`, {
        email: email.trim(),
        password,
      })
      .pipe(
        tap((response) => {
          if (response.autenticado && response.usuario && response.token) {
            this.usuarioState.set(response.usuario);
            this.tokenState.set(response.token);
          } else {
            this.logout();
          }
        }),
        catchError((error: HttpErrorResponse) => {
          this.logout();
          const backendMessage =
            typeof error.error === 'object' && error.error !== null && 'mensaje' in error.error
              ? String((error.error as { mensaje: unknown }).mensaje)
              : null;

          const mensaje =
            backendMessage ??
            (error.status === 0
              ? `No se puede conectar con el backend (${this.apiBaseUrl}). Arranca backend/run.ps1.`
              : 'No se ha podido iniciar sesión. Revisa tus credenciales.');

          return of<LoginResponse>({
            autenticado: false,
            mensaje,
          });
        }),
      );
  }

  logout(): void {
    this.usuarioState.set(null);
    this.tokenState.set(null);
  }
}
