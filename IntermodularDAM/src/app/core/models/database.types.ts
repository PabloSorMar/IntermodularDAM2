export type AppRole = 'ADMIN' | 'ANALYST' | 'VIEWER';

export type EstadoActivo = 'ACTIVO' | 'INACTIVO';

export type EntornoActivo = 'PRODUCCION' | 'PREPRODUCCION' | 'DESARROLLO' | 'PRUEBAS';

export type EstadoVulnerabilidad = 'ABIERTA' | 'PENDIENTE_REMEDIACION' | 'RESUELTA' | 'CERRADA';

export type Severidad = 'NINGUNA' | 'BAJA' | 'MEDIA' | 'ALTA' | 'CRITICA';

export type NivelCriticidad = 'BAJA' | 'MEDIA' | 'ALTA' | 'CRITICA';

export type VersionCvss = '3.1' | '4.0';

export interface PerfilUsuario {
  id: string;
  email: string | null;
  nombre_completo: string;
  rol: AppRole;
  activo: boolean;
  fecha_creacion: string;
}

export interface Proveedor {
  id: string;
  nombre: string;
  servicio_prestado: string;
  criticidad: NivelCriticidad;
  contrato: string | null;
  fecha_revision: string | null;
  contacto: string | null;
  fecha_creacion: string;
}

export interface Activo {
  id: string;
  nombre: string;
  tipo: string;
  responsable: string;
  entorno: EntornoActivo;
  estado: EstadoActivo;
  proveedor_id: string | null;
  fecha_creacion: string;
}

export interface Vulnerabilidad {
  id: string;
  identificador: string;
  titulo: string;
  descripcion: string;
  referencias: string | null;
  estado: EstadoVulnerabilidad;
  version_cvss: VersionCvss;
  vector_cvss: string;
  puntuacion_base: number;
  severidad: Severidad;
  responsable_id: string | null;
  fecha_objetivo: string | null;
  version: number;
  fecha_creacion: string;
  fecha_actualizacion: string;
}

export interface ValoracionCvss {
  id: string;
  vulnerabilidad_id: string;
  version_cvss: VersionCvss;
  vector_cvss: string;
  puntuacion_base: number;
  severidad: Severidad;
  evaluado_por: string | null;
  fecha_valoracion: string;
}

export interface EventoRemediacion {
  id: string;
  vulnerabilidad_id: string;
  autor_id: string | null;
  estado_anterior: EstadoVulnerabilidad | null;
  estado_nuevo: EstadoVulnerabilidad;
  comentario: string | null;
  evidencia: string | null;
  fecha_creacion: string;
}

export interface RegistroAuditoria {
  id: number;
  usuario_id: string | null;
  accion: string;
  tipo_entidad: string;
  entidad_id: string | null;
  detalle: Record<string, unknown>;
  fecha_creacion: string;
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
