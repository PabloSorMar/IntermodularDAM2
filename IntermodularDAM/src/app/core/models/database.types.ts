export type AppRole = 'ADMIN' | 'ANALYST' | 'VIEWER';

export type AssetStatus = 'ACTIVO' | 'INACTIVO';

export type AssetEnvironment = 'PRODUCCION' | 'PREPRODUCCION' | 'DESARROLLO' | 'PRUEBAS';

export type VulnerabilityStatus = 'ABIERTA' | 'PENDIENTE_REMEDIACION' | 'RESUELTA' | 'CERRADA';

export type Severity = 'NINGUNA' | 'BAJA' | 'MEDIA' | 'ALTA' | 'CRITICA';

export type CriticalityLevel = 'BAJA' | 'MEDIA' | 'ALTA' | 'CRITICA';

export type CvssVersion = '3.1' | '4.0';

export interface UserProfile {
  id: string;
  email: string | null;
  full_name: string;
  role: AppRole;
  active: boolean;
  created_at: string;
}

export interface Provider {
  id: string;
  name: string;
  service_description: string;
  criticality: CriticalityLevel;
  contract_reference: string | null;
  review_date: string | null;
  contact_info: string | null;
  created_at: string;
}

export interface Asset {
  id: string;
  name: string;
  asset_type: string;
  owner_name: string;
  environment: AssetEnvironment;
  status: AssetStatus;
  provider_id: string | null;
  created_at: string;
}

export interface Vulnerability {
  id: string;
  identifier: string;
  title: string;
  description: string;
  reference_links: string | null;
  status: VulnerabilityStatus;
  cvss_version: CvssVersion;
  cvss_vector: string;
  base_score: number;
  severity: Severity;
  owner_id: string | null;
  target_date: string | null;
  version: number;
  created_at: string;
  updated_at: string;
}

export interface VulnerabilityAssessment {
  id: string;
  vulnerability_id: string;
  cvss_version: CvssVersion;
  cvss_vector: string;
  base_score: number;
  severity: Severity;
  assessed_by: string | null;
  assessed_at: string;
}

export interface RemediationEvent {
  id: string;
  vulnerability_id: string;
  author_id: string | null;
  old_status: VulnerabilityStatus | null;
  new_status: VulnerabilityStatus;
  comment_text: string | null;
  evidence_text: string | null;
  created_at: string;
}

export interface AuditLogEntry {
  id: number;
  actor_id: string | null;
  action: string;
  entity_type: string;
  entity_id: string | null;
  detail: Record<string, unknown>;
  created_at: string;
}

export interface SupabaseHealthResponse {
  version: string;
  name: string;
  description: string;
}

export interface ConnectionCheckResult {
  connected: boolean;
  status: 'connected' | 'unconfigured' | 'error';
  serviceVersion?: string;
  message: string;
  checkedAt: string;
}
