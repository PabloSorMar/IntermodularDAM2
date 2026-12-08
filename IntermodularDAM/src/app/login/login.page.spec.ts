import { signal } from '@angular/core';
import type { ComponentFixture } from '@angular/core/testing';
import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { vi } from 'vitest';

import { AuthService, type UsuarioSesion } from '../core/services/auth.service';

import { LoginPage } from './login.page';

describe('LoginPage', () => {
  let component: LoginPage;
  let fixture: ComponentFixture<LoginPage>;
  let usuarioSignal = signal<UsuarioSesion | null>(null);
  let loginSpy: ReturnType<typeof vi.fn>;
  let logoutSpy: ReturnType<typeof vi.fn>;

  beforeEach(async () => {
    usuarioSignal = signal<UsuarioSesion | null>(null);
    loginSpy = vi.fn();
    logoutSpy = vi.fn(() => usuarioSignal.set(null));

    await TestBed.configureTestingModule({
      imports: [LoginPage],
      providers: [
        {
          provide: AuthService,
          useValue: {
            usuario: usuarioSignal.asReadonly(),
            login: loginSpy,
            logout: logoutSpy,
          },
        },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(LoginPage);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create with invalid empty form', () => {
    expect(component).toBeTruthy();
    expect(component.form.invalid).toBe(true);
  });

  it('should display success message and user info after valid login', () => {
    const user: UsuarioSesion = {
      id: '1',
      email: 'analyst@vulnfollowup.local',
      nombre_completo: 'Analyst VulnFollowUp',
      rol: 'ANALYST',
    };
    loginSpy.mockImplementation(() => {
      usuarioSignal.set(user);
      return of({
        autenticado: true,
        token: 'jwt-123',
        usuario: user,
        mensaje: 'Te has logeado con éxito como Analyst VulnFollowUp (ANALYST).',
      });
    });

    component.form.setValue({
      email: 'analyst@vulnfollowup.local',
      password: 'Password123!',
    });
    component.iniciarSesion();
    fixture.detectChanges();

    const text = (fixture.nativeElement as HTMLElement).textContent ?? '';
    expect(text).toContain('Te has logeado con éxito');
    expect(text).toContain('Analyst VulnFollowUp');
    expect(text).toContain('ANALYST');
  });

  it('should display error message on failed login', () => {
    loginSpy.mockReturnValue(
      of({
        autenticado: false,
        mensaje: 'No se ha podido iniciar sesión: correo o contraseña incorrectos.',
      }),
    );

    component.form.setValue({
      email: 'viewer@vulnfollowup.local',
      password: 'wrong',
    });
    component.iniciarSesion();
    fixture.detectChanges();

    const text = (fixture.nativeElement as HTMLElement).textContent ?? '';
    expect(text).toContain('No te has podido logear');
    expect(text).toContain('correo o contraseña incorrectos');
  });
});
