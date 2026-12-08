-- ============================================================================
-- VulnFollowUp · Carga inicial reproducible (CU1)
-- ----------------------------------------------------------------------------
-- Inserta los proveedores TIC y activos iniciales definidos en:
--   - data/providers.json
--   - data/assets.json
--
-- Es idempotente: puede ejecutarse varias veces sin duplicar registros.
-- Las vulnerabilidades de data/vulnerabilities.json se importan desde el
-- importador JSON transaccional del backend (AD / PSP).
-- ============================================================================

-- 1. Proveedores TIC iniciales (5)
insert into public.providers (nombre, servicio_prestado, criticidad, contrato, fecha_revision, contacto)
select v.nombre, v.servicio_prestado, v.criticidad, v.contrato, v.fecha_revision::date, v.contacto
from (
  values
    ('HostingSur S.L.', 'Alojamiento gestionado de pasarela y API de pagos financieros', 'CRITICA', 'DORA-2026-HS-001', '2027-03-15', 'seguridad@hostingsur.example'),
    ('CloudFin Ibérica S.A.', 'Plataforma cloud para core bancario y portal de clientes', 'ALTA', 'DORA-2026-CF-014', '2026-10-01', 'operaciones@cloudfin.example'),
    ('DataVault Managed DB S.L.', 'Servicio gestionado de bases de datos PostgreSQL y réplicas de respaldo', 'CRITICA', 'DORA-2026-DV-007', '2027-06-30', 'dba-soporte@datavault.example'),
    ('NetShield Edge S.L.', 'Balanceo perimetral, reverse proxy Nginx y mitigación DDoS', 'MEDIA', 'DORA-2026-NS-022', '2027-04-20', 'noc@netshield.example'),
    ('AuthCore Identity S.L.', 'Gestión de identidad corporativa, SSO y caché de sesiones', 'ALTA', 'DORA-2026-AC-009', '2027-09-01', 'iam@authcore.example')
) as v(nombre, servicio_prestado, criticidad, contrato, fecha_revision, contacto)
where not exists (
  select 1 from public.providers p where p.nombre = v.nombre
);

-- 2. Activos iniciales vinculados a su proveedor TIC (8)
insert into public.assets (nombre, tipo, responsable, entorno, estado, proveedor_id)
select v.nombre, v.tipo, v.responsable, v.entorno, v.estado, p.id
from (
  values
    ('API de pagos', 'API REST', 'Equipo Pagos', 'PRODUCCION', 'ACTIVO', 'HostingSur S.L.'),
    ('Servidor de aplicaciones Core', 'Servidor de aplicaciones', 'Equipo Arquitectura Java', 'PRODUCCION', 'ACTIVO', 'CloudFin Ibérica S.A.'),
    ('Base de datos PostgreSQL Clientes', 'Base de datos', 'Equipo Datos', 'PRODUCCION', 'ACTIVO', 'DataVault Managed DB S.L.'),
    ('Portal Web Banca Online', 'Aplicación web SPA', 'Equipo Canales Digitales', 'PRODUCCION', 'ACTIVO', 'CloudFin Ibérica S.A.'),
    ('Reverse Proxy Nginx', 'Gateway / Proxy', 'Equipo Infraestructura', 'PRODUCCION', 'ACTIVO', 'NetShield Edge S.L.'),
    ('Servicio de Autenticación SSO', 'Servicio de identidad', 'Equipo Seguridad', 'PRODUCCION', 'ACTIVO', 'AuthCore Identity S.L.'),
    ('Entorno Preproducción Core', 'Servidor de aplicaciones', 'Equipo QA', 'PREPRODUCCION', 'ACTIVO', 'CloudFin Ibérica S.A.'),
    ('Módulo de Informes Legacy', 'Servicio interno', 'Equipo BI', 'DESARROLLO', 'INACTIVO', 'HostingSur S.L.')
) as v(nombre, tipo, responsable, entorno, estado, nombre_proveedor)
left join public.providers p on p.nombre = v.nombre_proveedor
where not exists (
  select 1 from public.assets a where a.nombre = v.nombre
);

-- 3. Comprobación rápida
select p.nombre as proveedor, p.criticidad, p.fecha_revision, count(a.id) as total_activos
  from public.providers p
  left join public.assets a on a.proveedor_id = p.id
 group by p.id, p.nombre, p.criticidad, p.fecha_revision
 order by p.nombre;
