export interface SupabaseConfig {
  url: string;
  publishableKey: string;
}

export interface AppEnvironment {
  production: boolean;
  apiBaseUrl: string;
  nativeApiBaseUrl: string;
  supabase: SupabaseConfig;
}
