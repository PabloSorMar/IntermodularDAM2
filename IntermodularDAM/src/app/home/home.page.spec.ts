import type { ComponentFixture } from '@angular/core/testing';
import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { vi } from 'vitest';

import { SupabaseService } from '../core/services/supabase.service';

import { HomePage } from './home.page';

describe('HomePage', () => {
  let component: HomePage;
  let fixture: ComponentFixture<HomePage>;

  beforeEach(async () => {
    const supabaseServiceMock = {
      projectUrl: 'https://example.supabase.co',
      checkConnection: vi.fn(() =>
        of({
          connected: true,
          status: 'connected' as const,
          serviceVersion: 'v2.199.0',
          message: 'Conectado a Supabase (GoTrue v2.199.0).',
          checkedAt: '2026-12-08T13:00:00.000Z',
        }),
      ),
    };

    await TestBed.configureTestingModule({
      imports: [HomePage],
      providers: [{ provide: SupabaseService, useValue: supabaseServiceMock }],
    }).compileComponents();

    fixture = TestBed.createComponent(HomePage);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create and verify Supabase connection on init', () => {
    expect(component).toBeTruthy();
    expect(component.isChecking()).toBe(false);
    expect(component.connection()?.connected).toBe(true);
  });
});
