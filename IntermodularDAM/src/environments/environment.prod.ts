import type { AppEnvironment } from './environment.model';

export const environment: AppEnvironment = {
  production: true,
  apiBaseUrl: '/api',
  nativeApiBaseUrl: 'https://api.example.com/api',
  supabase: {
    url: 'https://mbazxdioiaoupvfufbxs.supabase.co',
    publishableKey: 'sb_publishable_ffPl4i152t27lCpK08oRKA_5VhqvToC',
  },
};
