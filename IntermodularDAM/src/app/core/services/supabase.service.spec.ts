import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { firstValueFrom } from 'rxjs';

import type { ConnectionCheckResult } from '../models/database.types';

import { SUPABASE_CONFIG, SupabaseService } from './supabase.service';

describe('SupabaseService', () => {
  let service: SupabaseService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        {
          provide: SUPABASE_CONFIG,
          useValue: {
            url: 'https://example.supabase.co',
            publishableKey: 'sb_publishable_test_key',
          },
        },
      ],
    });

    service = TestBed.inject(SupabaseService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should be created and configured', () => {
    expect(service).toBeTruthy();
    expect(service.isConfigured).toBe(true);
    expect(service.projectUrl).toBe('https://example.supabase.co');
    expect(service.client).toBeTruthy();
  });

  it('should report connected when Supabase auth health responds 200', async () => {
    const resultPromise: Promise<ConnectionCheckResult> = firstValueFrom(service.checkConnection());

    const req = httpMock.expectOne('https://example.supabase.co/auth/v1/health');
    expect(req.request.method).toBe('GET');
    expect(req.request.headers.get('apikey')).toBe('sb_publishable_test_key');

    req.flush({
      version: 'v2.199.0',
      name: 'GoTrue',
      description: 'GoTrue is a user registration and authentication API',
    });

    const result = await resultPromise;
    expect(result.connected).toBe(true);
    expect(result.status).toBe('connected');
    expect(result.serviceVersion).toBe('v2.199.0');
  });

  it('should report error when Supabase auth health fails', async () => {
    const resultPromise: Promise<ConnectionCheckResult> = firstValueFrom(service.checkConnection());

    const req = httpMock.expectOne('https://example.supabase.co/auth/v1/health');
    req.flush('Unavailable', { status: 503, statusText: 'Service Unavailable' });

    const result = await resultPromise;
    expect(result.connected).toBe(false);
    expect(result.status).toBe('error');
  });
});
