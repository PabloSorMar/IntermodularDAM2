-- ============================================================================
-- VulnFollowUp · schema.sql reproducible (compatible PostgreSQL / H2)
-- Equivalente portable a database/001_supabase_schema.sql (sin dependencias
-- internas de auth.users para permitir ejecución local y tests automáticos).
-- ============================================================================

create table if not exists profiles (
  id uuid primary key,
  email varchar(255) unique,
  nombre_completo varchar(255) not null default '',
  rol varchar(20) not null default 'VIEWER'
    check (rol in ('ADMIN', 'ANALYST', 'VIEWER')),
  activo boolean not null default true,
  fecha_creacion timestamp with time zone not null default current_timestamp
);

create table if not exists providers (
  id uuid primary key,
  nombre varchar(255) not null check (length(trim(nombre)) > 0),
  servicio_prestado text not null,
  criticidad varchar(20) not null
    check (criticidad in ('BAJA', 'MEDIA', 'ALTA', 'CRITICA')),
  contrato varchar(255),
  fecha_revision date,
  contacto varchar(255),
  fecha_creacion timestamp with time zone not null default current_timestamp
);

create table if not exists assets (
  id uuid primary key,
  nombre varchar(255) not null check (length(trim(nombre)) > 0),
  tipo varchar(120) not null,
  responsable varchar(255) not null check (length(trim(responsable)) > 0),
  entorno varchar(30) not null
    check (entorno in ('PRODUCCION', 'PREPRODUCCION', 'DESARROLLO', 'PRUEBAS')),
  estado varchar(20) not null default 'ACTIVO'
    check (estado in ('ACTIVO', 'INACTIVO')),
  proveedor_id uuid references providers (id) on delete set null,
  fecha_creacion timestamp with time zone not null default current_timestamp
);

create table if not exists vulnerabilities (
  id uuid primary key,
  identificador varchar(120) not null unique check (length(trim(identificador)) > 0),
  titulo varchar(255) not null check (length(trim(titulo)) > 0),
  descripcion text not null,
  referencias text,
  estado varchar(30) not null default 'ABIERTA'
    check (estado in ('ABIERTA', 'PENDIENTE_REMEDIACION', 'RESUELTA', 'CERRADA')),
  version_cvss varchar(10) not null check (version_cvss in ('3.1', '4.0')),
  vector_cvss varchar(255) not null,
  puntuacion_base numeric(3, 1) not null check (puntuacion_base >= 0 and puntuacion_base <= 10),
  severidad varchar(20) not null check (severidad in ('NINGUNA', 'BAJA', 'MEDIA', 'ALTA', 'CRITICA')),
  responsable_id uuid references profiles (id) on delete set null,
  fecha_objetivo date,
  version integer not null default 0,
  fecha_creacion timestamp with time zone not null default current_timestamp,
  fecha_actualizacion timestamp with time zone not null default current_timestamp,
  constraint chk_vuln_vector_version check (
    (version_cvss = '3.1' and vector_cvss like 'CVSS:3.1/%')
    or (version_cvss = '4.0' and vector_cvss like 'CVSS:4.0/%')
  ),
  constraint chk_vuln_puntuacion_severidad check (
    (puntuacion_base = 0 and severidad = 'NINGUNA')
    or (puntuacion_base > 0 and puntuacion_base < 4 and severidad = 'BAJA')
    or (puntuacion_base >= 4 and puntuacion_base < 7 and severidad = 'MEDIA')
    or (puntuacion_base >= 7 and puntuacion_base < 9 and severidad = 'ALTA')
    or (puntuacion_base >= 9 and puntuacion_base <= 10 and severidad = 'CRITICA')
  )
);

create table if not exists vulnerability_assets (
  vulnerabilidad_id uuid not null references vulnerabilities (id) on delete cascade,
  activo_id uuid not null references assets (id) on delete cascade,
  primary key (vulnerabilidad_id, activo_id)
);

create table if not exists vulnerability_assessments (
  id uuid primary key,
  vulnerabilidad_id uuid not null references vulnerabilities (id) on delete cascade,
  version_cvss varchar(10) not null check (version_cvss in ('3.1', '4.0')),
  vector_cvss varchar(255) not null,
  puntuacion_base numeric(3, 1) not null check (puntuacion_base >= 0 and puntuacion_base <= 10),
  severidad varchar(20) not null check (severidad in ('NINGUNA', 'BAJA', 'MEDIA', 'ALTA', 'CRITICA')),
  evaluado_por uuid references profiles (id) on delete set null,
  fecha_valoracion timestamp with time zone not null default current_timestamp,
  constraint chk_eval_vector_version check (
    (version_cvss = '3.1' and vector_cvss like 'CVSS:3.1/%')
    or (version_cvss = '4.0' and vector_cvss like 'CVSS:4.0/%')
  ),
  constraint chk_eval_puntuacion_severidad check (
    (puntuacion_base = 0 and severidad = 'NINGUNA')
    or (puntuacion_base > 0 and puntuacion_base < 4 and severidad = 'BAJA')
    or (puntuacion_base >= 4 and puntuacion_base < 7 and severidad = 'MEDIA')
    or (puntuacion_base >= 7 and puntuacion_base < 9 and severidad = 'ALTA')
    or (puntuacion_base >= 9 and puntuacion_base <= 10 and severidad = 'CRITICA')
  )
);

create table if not exists remediation_events (
  id uuid primary key,
  vulnerabilidad_id uuid not null references vulnerabilities (id) on delete cascade,
  autor_id uuid references profiles (id) on delete set null,
  estado_anterior varchar(30) check (estado_anterior in ('ABIERTA', 'PENDIENTE_REMEDIACION', 'RESUELTA', 'CERRADA')),
  estado_nuevo varchar(30) not null check (estado_nuevo in ('ABIERTA', 'PENDIENTE_REMEDIACION', 'RESUELTA', 'CERRADA')),
  comentario text,
  evidencia text,
  fecha_creacion timestamp with time zone not null default current_timestamp
);

create table if not exists audit_log (
  id bigint generated by default as identity primary key,
  usuario_id uuid references profiles (id) on delete set null,
  accion varchar(120) not null,
  tipo_entidad varchar(120) not null,
  entidad_id varchar(120),
  detalle text not null default '{}',
  fecha_creacion timestamp with time zone not null default current_timestamp
);
