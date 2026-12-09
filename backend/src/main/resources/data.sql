-- ============================================================================
-- VulnFollowUp · data.sql reproducible (usuarios, proveedores y activos CU1)
-- ============================================================================

insert into profiles (id, email, nombre_completo, rol, activo)
select '11111111-1111-1111-1111-111111111111', 'admin@vulnfollowup.local', 'Admin VulnFollowUp', 'ADMIN', true
where not exists (select 1 from profiles where email = 'admin@vulnfollowup.local');

insert into profiles (id, email, nombre_completo, rol, activo)
select '22222222-2222-2222-2222-222222222222', 'analyst@vulnfollowup.local', 'Analyst VulnFollowUp', 'ANALYST', true
where not exists (select 1 from profiles where email = 'analyst@vulnfollowup.local');

insert into profiles (id, email, nombre_completo, rol, activo)
select '33333333-3333-3333-3333-333333333333', 'viewer@vulnfollowup.local', 'Viewer Cliente', 'VIEWER', true
where not exists (select 1 from profiles where email = 'viewer@vulnfollowup.local');

insert into providers (id, nombre, servicio_prestado, criticidad, contrato, fecha_revision, contacto)
select 'aaaa1111-1111-1111-1111-111111111111', 'HostingSur S.L.', 'Alojamiento gestionado de pasarela y API de pagos financieros', 'CRITICA', 'DORA-2026-HS-001', date '2027-03-15', 'seguridad@hostingsur.example'
where not exists (select 1 from providers where nombre = 'HostingSur S.L.');

insert into providers (id, nombre, servicio_prestado, criticidad, contrato, fecha_revision, contacto)
select 'aaaa2222-2222-2222-2222-222222222222', 'CloudFin Ibérica S.A.', 'Plataforma cloud para core bancario y portal de clientes', 'ALTA', 'DORA-2026-CF-014', date '2026-10-01', 'operaciones@cloudfin.example'
where not exists (select 1 from providers where nombre = 'CloudFin Ibérica S.A.');

insert into providers (id, nombre, servicio_prestado, criticidad, contrato, fecha_revision, contacto)
select 'aaaa3333-3333-3333-3333-333333333333', 'DataVault Managed DB S.L.', 'Servicio gestionado de bases de datos PostgreSQL y réplicas de respaldo', 'CRITICA', 'DORA-2026-DV-007', date '2027-06-30', 'dba-soporte@datavault.example'
where not exists (select 1 from providers where nombre = 'DataVault Managed DB S.L.');

insert into providers (id, nombre, servicio_prestado, criticidad, contrato, fecha_revision, contacto)
select 'aaaa4444-4444-4444-4444-444444444444', 'NetShield Edge S.L.', 'Balanceo perimetral, reverse proxy Nginx y mitigación DDoS', 'MEDIA', 'DORA-2026-NS-022', date '2027-04-20', 'noc@netshield.example'
where not exists (select 1 from providers where nombre = 'NetShield Edge S.L.');

insert into providers (id, nombre, servicio_prestado, criticidad, contrato, fecha_revision, contacto)
select 'aaaa5555-5555-5555-5555-555555555555', 'AuthCore Identity S.L.', 'Gestión de identidad corporativa, SSO y caché de sesiones', 'ALTA', 'DORA-2026-AC-009', date '2027-09-01', 'iam@authcore.example'
where not exists (select 1 from providers where nombre = 'AuthCore Identity S.L.');

insert into assets (id, nombre, tipo, responsable, entorno, estado, proveedor_id)
select 'bbbb1111-1111-1111-1111-111111111111', 'API de pagos', 'API REST', 'Equipo Pagos', 'PRODUCCION', 'ACTIVO', 'aaaa1111-1111-1111-1111-111111111111'
where not exists (select 1 from assets where nombre = 'API de pagos');

insert into assets (id, nombre, tipo, responsable, entorno, estado, proveedor_id)
select 'bbbb2222-2222-2222-2222-222222222222', 'Servidor de aplicaciones Core', 'Servidor de aplicaciones', 'Equipo Arquitectura Java', 'PRODUCCION', 'ACTIVO', 'aaaa2222-2222-2222-2222-222222222222'
where not exists (select 1 from assets where nombre = 'Servidor de aplicaciones Core');

insert into assets (id, nombre, tipo, responsable, entorno, estado, proveedor_id)
select 'bbbb3333-3333-3333-3333-333333333333', 'Base de datos PostgreSQL Clientes', 'Base de datos', 'Equipo Datos', 'PRODUCCION', 'ACTIVO', 'aaaa3333-3333-3333-3333-333333333333'
where not exists (select 1 from assets where nombre = 'Base de datos PostgreSQL Clientes');

insert into assets (id, nombre, tipo, responsable, entorno, estado, proveedor_id)
select 'bbbb4444-4444-4444-4444-444444444444', 'Portal Web Banca Online', 'Aplicación web SPA', 'Equipo Canales Digitales', 'PRODUCCION', 'ACTIVO', 'aaaa2222-2222-2222-2222-222222222222'
where not exists (select 1 from assets where nombre = 'Portal Web Banca Online');

insert into assets (id, nombre, tipo, responsable, entorno, estado, proveedor_id)
select 'bbbb5555-5555-5555-5555-555555555555', 'Reverse Proxy Nginx', 'Gateway / Proxy', 'Equipo Infraestructura', 'PRODUCCION', 'ACTIVO', 'aaaa4444-4444-4444-4444-444444444444'
where not exists (select 1 from assets where nombre = 'Reverse Proxy Nginx');

insert into assets (id, nombre, tipo, responsable, entorno, estado, proveedor_id)
select 'bbbb6666-6666-6666-6666-666666666666', 'Servicio de Autenticación SSO', 'Servicio de identidad', 'Equipo Seguridad', 'PRODUCCION', 'ACTIVO', 'aaaa5555-5555-5555-5555-555555555555'
where not exists (select 1 from assets where nombre = 'Servicio de Autenticación SSO');

insert into assets (id, nombre, tipo, responsable, entorno, estado, proveedor_id)
select 'bbbb7777-7777-7777-7777-777777777777', 'Entorno Preproducción Core', 'Servidor de aplicaciones', 'Equipo QA', 'PREPRODUCCION', 'ACTIVO', 'aaaa2222-2222-2222-2222-222222222222'
where not exists (select 1 from assets where nombre = 'Entorno Preproducción Core');

insert into assets (id, nombre, tipo, responsable, entorno, estado, proveedor_id)
select 'bbbb8888-8888-8888-8888-888888888888', 'Módulo de Informes Legacy', 'Servicio interno', 'Equipo BI', 'DESARROLLO', 'INACTIVO', 'aaaa1111-1111-1111-1111-111111111111'
where not exists (select 1 from assets where nombre = 'Módulo de Informes Legacy');
