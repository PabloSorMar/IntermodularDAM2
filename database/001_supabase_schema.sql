-- ============================================================================
-- VulnFollowUp · Esquema simplificado para Supabase / PostgreSQL
-- ----------------------------------------------------------------------------
-- Ejecutar completo en el SQL Editor de Supabase.
-- - Usa Supabase Auth (auth.users) enlazado con public.profiles.
-- - Sin ENUMs ni funciones complejas: solo tablas, PKs, FKs y CHECKs estándar
--   (100 % compatible con JDBC y JPA/Hibernate en el backend Java).
-- - RLS activado para bloquear acceso anónimo directo; el backend Java accede
--   por JDBC/service_role y controla los permisos de negocio.
-- ============================================================================

create extension if not exists pgcrypto;

-- ----------------------------------------------------------------------------
-- 1. PERFILES DE USUARIO (enlazado 1:1 con Supabase Auth)
-- ----------------------------------------------------------------------------
create table if not exists public.profiles (
  id uuid primary key references auth.users (id) on delete cascade,
  email text unique,
  full_name text not null default '',
  role text not null default 'VIEWER'
    check (role in ('ADMIN', 'ANALYST', 'VIEWER')),
  active boolean not null default true,
  created_at timestamptz not null default now()
);

-- ----------------------------------------------------------------------------
-- 2. PROVEEDORES TIC (módulo SGE · normativa DORA)
-- ----------------------------------------------------------------------------
create table if not exists public.providers (
  id uuid primary key default gen_random_uuid(),
  name text not null check (length(trim(name)) > 0),
  service_description text not null,
  criticality text not null
    check (criticality in ('BAJA', 'MEDIA', 'ALTA', 'CRITICA')),
  contract_reference text,
  review_date date,
  contact_info text,
  created_at timestamptz not null default now()
);

-- ----------------------------------------------------------------------------
-- 3. ACTIVOS (vinculados a un proveedor TIC opcional)
-- ----------------------------------------------------------------------------
create table if not exists public.assets (
  id uuid primary key default gen_random_uuid(),
  name text not null check (length(trim(name)) > 0),
  asset_type text not null,
  owner_name text not null check (length(trim(owner_name)) > 0),
  environment text not null
    check (environment in ('PRODUCCION', 'PREPRODUCCION', 'DESARROLLO', 'PRUEBAS')),
  status text not null default 'ACTIVO'
    check (status in ('ACTIVO', 'INACTIVO')),
  provider_id uuid references public.providers (id) on delete set null,
  created_at timestamptz not null default now()
);

-- ----------------------------------------------------------------------------
-- 4. VULNERABILIDADES (con validación CVSS y columna version para concurrencia)
-- ----------------------------------------------------------------------------
create table if not exists public.vulnerabilities (
  id uuid primary key default gen_random_uuid(),
  identifier text not null unique check (length(trim(identifier)) > 0),
  title text not null check (length(trim(title)) > 0),
  description text not null,
  reference_links text,
  status text not null default 'ABIERTA'
    check (status in ('ABIERTA', 'PENDIENTE_REMEDIACION', 'RESUELTA', 'CERRADA')),
  cvss_version text not null
    check (cvss_version in ('3.1', '4.0')),
  cvss_vector text not null,
  base_score numeric(3, 1) not null
    check (base_score >= 0 and base_score <= 10),
  severity text not null
    check (severity in ('NINGUNA', 'BAJA', 'MEDIA', 'ALTA', 'CRITICA')),
  owner_id uuid references public.profiles (id) on delete set null,
  target_date date,
  version integer not null default 0,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),

  -- Coherencia entre versión CVSS y prefijo del vector
  constraint chk_vuln_vector_version check (
    (cvss_version = '3.1' and cvss_vector like 'CVSS:3.1/%')
    or (cvss_version = '4.0' and cvss_vector like 'CVSS:4.0/%')
  ),
  -- Coherencia entre puntuación Base y severidad cualitativa (Tabla 2 del enunciado)
  constraint chk_vuln_score_severity check (
    (base_score = 0 and severity = 'NINGUNA')
    or (base_score > 0 and base_score < 4 and severity = 'BAJA')
    or (base_score >= 4 and base_score < 7 and severity = 'MEDIA')
    or (base_score >= 7 and base_score < 9 and severity = 'ALTA')
    or (base_score >= 9 and base_score <= 10 and severity = 'CRITICA')
  )
);

-- ----------------------------------------------------------------------------
-- 5. RELACIÓN N:M ENTRE VULNERABILIDADES Y ACTIVOS
-- ----------------------------------------------------------------------------
create table if not exists public.vulnerability_assets (
  vulnerability_id uuid not null references public.vulnerabilities (id) on delete cascade,
  asset_id uuid not null references public.assets (id) on delete cascade,
  primary key (vulnerability_id, asset_id)
);

-- ----------------------------------------------------------------------------
-- 6. VALORACIONES CVSS (historial de valoraciones · POST /assessment)
-- ----------------------------------------------------------------------------
create table if not exists public.vulnerability_assessments (
  id uuid primary key default gen_random_uuid(),
  vulnerability_id uuid not null references public.vulnerabilities (id) on delete cascade,
  cvss_version text not null check (cvss_version in ('3.1', '4.0')),
  cvss_vector text not null,
  base_score numeric(3, 1) not null check (base_score >= 0 and base_score <= 10),
  severity text not null check (severity in ('NINGUNA', 'BAJA', 'MEDIA', 'ALTA', 'CRITICA')),
  assessed_by uuid references public.profiles (id) on delete set null,
  assessed_at timestamptz not null default now(),

  constraint chk_assess_vector_version check (
    (cvss_version = '3.1' and cvss_vector like 'CVSS:3.1/%')
    or (cvss_version = '4.0' and cvss_vector like 'CVSS:4.0/%')
  ),
  constraint chk_assess_score_severity check (
    (base_score = 0 and severity = 'NINGUNA')
    or (base_score > 0 and base_score < 4 and severity = 'BAJA')
    or (base_score >= 4 and base_score < 7 and severity = 'MEDIA')
    or (base_score >= 7 and base_score < 9 and severity = 'ALTA')
    or (base_score >= 9 and base_score <= 10 and severity = 'CRITICA')
  )
);

-- ----------------------------------------------------------------------------
-- 7. HISTORIAL DE REMEDIACIÓN (comentarios, evidencias y cambios de estado)
-- ----------------------------------------------------------------------------
create table if not exists public.remediation_events (
  id uuid primary key default gen_random_uuid(),
  vulnerability_id uuid not null references public.vulnerabilities (id) on delete cascade,
  author_id uuid references public.profiles (id) on delete set null,
  old_status text check (old_status in ('ABIERTA', 'PENDIENTE_REMEDIACION', 'RESUELTA', 'CERRADA')),
  new_status text not null check (new_status in ('ABIERTA', 'PENDIENTE_REMEDIACION', 'RESUELTA', 'CERRADA')),
  comment_text text,
  evidence_text text,
  created_at timestamptz not null default now()
);

-- ----------------------------------------------------------------------------
-- 8. AUDITORÍA
-- ----------------------------------------------------------------------------
create table if not exists public.audit_log (
  id bigserial primary key,
  actor_id uuid references public.profiles (id) on delete set null,
  action text not null,
  entity_type text not null,
  entity_id text,
  detail jsonb not null default '{}'::jsonb,
  created_at timestamptz not null default now()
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
  insert into public.profiles (id, email, full_name, role)
  values (
    new.id,
    new.email,
    coalesce(new.raw_user_meta_data ->> 'full_name', split_part(coalesce(new.email, ''), '@', 1)),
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
