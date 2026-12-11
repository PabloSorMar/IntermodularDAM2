import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Capacitor } from '@capacitor/core';
import { firstValueFrom } from 'rxjs';
import { vi } from 'vitest';

import { environment } from '../../../environments/environment';

import { AuthService } from './auth.service';

describe('AuthService', () => {
  let service: AuthService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });

    service = TestBed.inject(AuthService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should authenticate via POST /api/auth/login and store session state', async () => {
    const loginPromise = firstValueFrom(service.login('admin@vulnfollowup.local', 'secret'));

    const req = httpMock.expectOne(`${environment.apiBaseUrl}/auth/login`);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual({
      email: 'admin@vulnfollowup.local',
      password: 'secret',
    });

    req.flush({
      autenticado: true,
      token: 'jwt-token-demo',
      usuario: {
        id: 'user-1',
        email: 'admin@vulnfollowup.local',
        nombre_completo: 'Admin VulnFollowUp',
        rol: 'ADMIN',
      },
      mensaje: 'Te has logeado con éxito como Admin VulnFollowUp (ADMIN).',
    });

    const result = await loginPromise;
    expect(result.autenticado).toBe(true);
    expect(service.autenticado()).toBe(true);
    expect(service.usuario()?.rol).toBe('ADMIN');
  });

  it('should return error message and clear state on 401', async () => {
    const loginPromise = firstValueFrom(service.login('admin@vulnfollowup.local', 'wrong'));

    const req = httpMock.expectOne(`${environment.apiBaseUrl}/auth/login`);
    req.flush(
      {
        autenticado: false,
        mensaje: 'No se ha podido iniciar sesión: correo o contraseña incorrectos.',
      },
      { status: 401, statusText: 'Unauthorized' },
    );

    const result = await loginPromise;
    expect(result.autenticado).toBe(false);
    expect(result.mensaje).toContain('correo o contraseña incorrectos');
    expect(service.autenticado()).toBe(false);
    expect(service.usuario()).toBeNull();
  });

  it('should use the absolute API URL on native platforms', async () => {
    const nativePlatform = vi.spyOn(Capacitor, 'isNativePlatform').mockReturnValue(true);
    try {
      TestBed.resetTestingModule();
      TestBed.configureTestingModule({
        providers: [provideHttpClient(), provideHttpClientTesting()],
      });

      service = TestBed.inject(AuthService);
      httpMock = TestBed.inject(HttpTestingController);
      const loginPromise = firstValueFrom(service.login('admin@vulnfollowup.local', 'secret'));

      const req = httpMock.expectOne(`${environment.nativeApiBaseUrl}/auth/login`);
      expect(req.request.method).toBe('POST');
      req.flush(
        { autenticado: false, mensaje: 'No se ha podido iniciar sesión.' },
        { status: 401, statusText: 'Unauthorized' },
      );
      await loginPromise;
    } finally {
      nativePlatform.mockRestore();
    }
  });
});
