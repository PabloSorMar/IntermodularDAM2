import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Injectable, InjectionToken, inject } from '@angular/core';
import { createClient, type AuthResponse, type Session, type SupabaseClient } from '@supabase/supabase-js';
import { catchError, map, of, type Observable } from 'rxjs';

import { environment } from '../../../environments/environment';
import type { SupabaseConfig } from '../../../environments/environment.model';
import type { ConnectionCheckResult, SupabaseHealthResponse } from '../models/database.types';

export const SUPABASE_CONFIG = new InjectionToken<SupabaseConfig>('SUPABASE_CONFIG', {
  providedIn: 'root',
  factory: () => environment.supabase,
});

@Injectable({
  providedIn: 'root',
})
export class SupabaseService {
  private readonly http = inject(HttpClient);
  private readonly config = inject(SUPABASE_CONFIG);
  private readonly supabaseClient: SupabaseClient;

  constructor() {
    this.supabaseClient = createClient(this.config.url, this.config.publishableKey, {
      auth: {
        persistSession: true,
        autoRefreshToken: true,
        detectSessionInUrl: true,
      },
    });
  }

  get client(): SupabaseClient {
    return this.supabaseClient;
  }

  get projectUrl(): string {
    return this.config.url;
  }

  get isConfigured(): boolean {
    return Boolean(this.config.url?.trim() && this.config.publishableKey?.trim());
  }

  async getSession(): Promise<Session | null> {
    const { data, error } = await this.supabaseClient.auth.getSession();
    if (error) {
      return null;
    }
    return data.session;
  }

  signInWithPassword(email: string, password: string): Promise<AuthResponse> {
    return this.supabaseClient.auth.signInWithPassword({ email, password });
  }

  signOut(): Promise<{ error: Error | null }> {
    return this.supabaseClient.auth.signOut();
  }

  checkConnection(): Observable<ConnectionCheckResult> {
    const checkedAt = new Date().toISOString();

    if (!this.isConfigured) {
      return of({
        connected: false,
        status: 'unconfigured',
        message: 'Falta configurar la URL o la clave pública de Supabase.',
        checkedAt,
      });
    }

    const baseUrl = this.config.url.replace(/\/+$/, '');
    const headers = new HttpHeaders({
      apikey: this.config.publishableKey,
    });

    return this.http.get<SupabaseHealthResponse>(`${baseUrl}/auth/v1/health`, { headers }).pipe(
      map((health) => ({
        connected: true,
        status: 'connected' as const,
        serviceVersion: health.version,
        message: `Conectado a Supabase (${health.name} ${health.version}).`,
        checkedAt,
      })),
      catchError(() =>
        of({
          connected: false,
          status: 'error' as const,
          message: 'No se pudo conectar con el servicio de Supabase.',
          checkedAt,
        }),
      ),
    );
  }
}
