import type { AppEnvironment } from './environment.model';

// This file can be replaced during build by using the `fileReplacements` array.
// `ng build` replaces `environment.ts` with `environment.prod.ts`.
// The list of file replacements can be found in `angular.json`.

export const environment: AppEnvironment = {
  production: false,
  apiBaseUrl: 'http://localhost:8080/api',
  supabase: {
    url: 'https://mbazxdioiaoupvfufbxs.supabase.co',
    publishableKey: 'sb_publishable_ffPl4i152t27lCpK08oRKA_5VhqvToC',
  },
};
