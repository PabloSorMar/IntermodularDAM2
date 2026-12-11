-- ============================================================================
-- VulnFollowUp · Esquema simplificado para Supabase / PostgreSQL
-- ----------------------------------------------------------------------------
-- Ejecutar completo en el SQL Editor de Supabase.
-- - Nombres de tablas en inglés (alineados con las rutas REST del apartado 8).
-- - Nombres de columnas en español (sin tildes ni ñ) y nomenclatura uniforme.
-- - Usa Supabase Auth (auth.users) enlazado con public.profiles.
-- - Sin ENUMs ni funciones complejas: solo tablas, PKs, FKs y CHECKs estándar
--   (100 % compatible con JDBC y JPA/Hibernate en el backend Java).
-- ============================================================================

create extension if not exists pgcrypto;

-- ----------------------------------------------------------------------------
-- 1. PERFILES DE USUARIO (enlazado 1:1 con Supabase Auth)
-- ----------------------------------------------------------------------------
create table if not exists public.profiles (
  id uuid primary key references auth.users (id) on delete cascade,
  email text unique,
  nombre_completo text not null default '',
  rol text not null default 'VIEWER'
    check (rol in ('ADMIN', 'ANALYST', 'VIEWER')),
  activo boolean not null default true,
  fecha_creacion timestamptz not null default now()
);

-- ----------------------------------------------------------------------------
-- 2. PROVEEDORES TIC (módulo SGE · normativa DORA)
-- ----------------------------------------------------------------------------
create table if not exists public.providers (
  id uuid primary key default gen_random_uuid(),
  nombre text not null check (length(trim(nombre)) > 0),
  servicio_prestado text not null,
  criticidad text not null
    check (criticidad in ('BAJA', 'MEDIA', 'ALTA', 'CRITICA')),
  contrato text,
  fecha_revision date,
  contacto text,
  fecha_creacion timestamptz not null default now()
);

-- ----------------------------------------------------------------------------
-- 3. ACTIVOS (vinculados a un proveedor TIC opcional)
-- ----------------------------------------------------------------------------
create table if not exists public.assets (
  id uuid primary key default gen_random_uuid(),
  nombre text not null check (length(trim(nombre)) > 0),
  tipo text not null,
  responsable text not null check (length(trim(responsable)) > 0),
  entorno text not null
    check (entorno in ('PRODUCCION', 'PREPRODUCCION', 'DESARROLLO', 'PRUEBAS')),
  estado text not null default 'ACTIVO'
    check (estado in ('ACTIVO', 'INACTIVO')),
  proveedor_id uuid references public.providers (id) on delete set null,
  fecha_creacion timestamptz not null default now()
);

-- ----------------------------------------------------------------------------
-- 4. VULNERABILIDADES (validación CVSS y columna version para concurrencia)
-- ----------------------------------------------------------------------------
create table if not exists public.vulnerabilities (
  id uuid primary key default gen_random_uuid(),
  identificador text not null unique check (length(trim(identificador)) > 0),
  titulo text not null check (length(trim(titulo)) > 0),
  descripcion text not null,
  referencias text,
  estado text not null default 'ABIERTA'
    check (estado in ('ABIERTA', 'PENDIENTE_REMEDIACION', 'RESUELTA', 'CERRADA')),
  version_cvss text not null
    check (version_cvss in ('3.1', '4.0')),
  vector_cvss text not null,
  puntuacion_base numeric(3, 1) not null
    check (puntuacion_base >= 0 and puntuacion_base <= 10),
  severidad text not null
    check (severidad in ('NINGUNA', 'BAJA', 'MEDIA', 'ALTA', 'CRITICA')),
  responsable_id uuid references public.profiles (id) on delete set null,
  fecha_objetivo date,
  version integer not null default 0,
  fecha_creacion timestamptz not null default now(),
  fecha_actualizacion timestamptz not null default now(),

  -- Coherencia entre versión CVSS y prefijo del vector
  constraint chk_vuln_vector_version check (
    (version_cvss = '3.1' and vector_cvss like 'CVSS:3.1/%')
    or (version_cvss = '4.0' and vector_cvss like 'CVSS:4.0/%')
  ),
  -- Coherencia entre puntuación Base y severidad cualitativa (Tabla 2 del enunciado)
  constraint chk_vuln_puntuacion_severidad check (
    (puntuacion_base = 0 and severidad = 'NINGUNA')
    or (puntuacion_base > 0 and puntuacion_base < 4 and severidad = 'BAJA')
    or (puntuacion_base >= 4 and puntuacion_base < 7 and severidad = 'MEDIA')
    or (puntuacion_base >= 7 and puntuacion_base < 9 and severidad = 'ALTA')
    or (puntuacion_base >= 9 and puntuacion_base <= 10 and severidad = 'CRITICA')
  )
);

-- ----------------------------------------------------------------------------
-- 5. RELACIÓN N:M ENTRE VULNERABILIDADES Y ACTIVOS
-- ----------------------------------------------------------------------------
create table if not exists public.vulnerability_assets (
  vulnerabilidad_id uuid not null references public.vulnerabilities (id) on delete cascade,
  activo_id uuid not null references public.assets (id) on delete cascade,
  primary key (vulnerabilidad_id, activo_id)
);

-- ----------------------------------------------------------------------------
-- 6. VALORACIONES CVSS (historial de valoraciones · POST /assessment)
-- ----------------------------------------------------------------------------
create table if not exists public.vulnerability_assessments (
  id uuid primary key default gen_random_uuid(),
  vulnerabilidad_id uuid not null references public.vulnerabilities (id) on delete cascade,
  version_cvss text not null check (version_cvss in ('3.1', '4.0')),
  vector_cvss text not null,
  puntuacion_base numeric(3, 1) not null check (puntuacion_base >= 0 and puntuacion_base <= 10),
  severidad text not null check (severidad in ('NINGUNA', 'BAJA', 'MEDIA', 'ALTA', 'CRITICA')),
  evaluado_por uuid references public.profiles (id) on delete set null,
  fecha_valoracion timestamptz not null default now(),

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

-- ----------------------------------------------------------------------------
-- 7. HISTORIAL DE REMEDIACIÓN (comentarios, evidencias y cambios de estado)
-- ----------------------------------------------------------------------------
create table if not exists public.remediation_events (
  id uuid primary key default gen_random_uuid(),
  vulnerabilidad_id uuid not null references public.vulnerabilities (id) on delete cascade,
  autor_id uuid references public.profiles (id) on delete set null,
  estado_anterior text check (estado_anterior in ('ABIERTA', 'PENDIENTE_REMEDIACION', 'RESUELTA', 'CERRADA')),
  estado_nuevo text not null check (estado_nuevo in ('ABIERTA', 'PENDIENTE_REMEDIACION', 'RESUELTA', 'CERRADA')),
  comentario text,
  evidencia text,
  fecha_creacion timestamptz not null default now()
);

-- ----------------------------------------------------------------------------
-- 8. AUDITORÍA
-- ----------------------------------------------------------------------------
create table if not exists public.audit_log (
  id bigserial primary key,
  usuario_id uuid references public.profiles (id) on delete set null,
  accion text not null,
  tipo_entidad text not null,
  entidad_id text,
  detalle jsonb not null default '{}'::jsonb,
  fecha_creacion timestamptz not null default now()
);

-- ----------------------------------------------------------------------------
-- 9. TRIGGER AUTOMÁTICO DE SUPABASE AUTH -> public.profiles
-- Crea la fila en profiles como VIEWER cada vez que se crea un usuario en Auth.
-- ----------------------------------------------------------------------------
create or replace function public.handle_new_user()
returns trigger
language plpgsql
security definer
set search_path = public
as $$
begin
  insert into public.profiles (id, email, nombre_completo, rol)
  values (
    new.id,
    new.email,
    coalesce(new.raw_user_meta_data ->> 'nombre_completo', split_part(coalesce(new.email, ''), '@', 1)),
    'VIEWER'
  )
  on conflict (id) do nothing;
  return new;
end;
$$;

drop trigger if exists on_auth_user_created on auth.users;
create trigger on_auth_user_created
after insert on auth.users
for each row execute function public.handle_new_user();

-- Sincroniza en public.profiles cualquier usuario que ya existiera en auth.users
insert into public.profiles (id, email, nombre_completo, rol)
select
  u.id,
  u.email,
  coalesce(u.raw_user_meta_data ->> 'nombre_completo', split_part(coalesce(u.email, ''), '@', 1)),
  'VIEWER'
from auth.users u
on conflict (id) do nothing;

-- ----------------------------------------------------------------------------
-- 10. SEGURIDAD MÍNIMA DE SUPABASE (RLS)
-- Bloquea acceso directo desde clientes anónimos; el backend Java entra por
-- JDBC/service_role. Cada usuario autenticado solo puede leer su propio perfil.
-- ----------------------------------------------------------------------------
alter table public.profiles enable row level security;
alter table public.providers enable row level security;
alter table public.assets enable row level security;
alter table public.vulnerabilities enable row level security;
alter table public.vulnerability_assets enable row level security;
alter table public.vulnerability_assessments enable row level security;
alter table public.remediation_events enable row level security;
alter table public.audit_log enable row level security;

drop policy if exists profiles_select_own on public.profiles;
create policy profiles_select_own
on public.profiles
for select
to authenticated
using (id = auth.uid());

grant usage on schema public to authenticated;
grant select on public.profiles to authenticated;
