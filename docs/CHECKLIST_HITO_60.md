# Checklist · Hito Entrega Parcial (60 %) — VulnFollowUp

> Objetivo: alcanzar un mínimo del 60 % del proyecto intermodular con arquitectura servidor y modelo de datos estables y verificables.

---

## A. Arquitectura, Persistencia y Datos (Acceso a Datos)

- [x] **Diagrama Entidad-Relación actualizado**: [`database/ER_DIAGRAM.md`](../database/ER_DIAGRAM.md)
- [x] **Scripts SQL reproducibles**: [`database/001_supabase_schema.sql`](../database/001_supabase_schema.sql) y [`database/002_seed_initial_data.sql`](../database/002_seed_initial_data.sql)
- [x] Incluir/vincular `schema.sql` y `data.sql` estándar en el backend Spring Boot ([`schema.sql`](../backend/src/main/resources/schema.sql) y [`data.sql`](../backend/src/main/resources/data.sql))
- [x] **Arquitectura por capas en Spring Boot**:
  - [x] Controladores REST (`AuthController`, `HealthController`, `AssetController`, `ProviderController`, `VulnerabilityController`, `DashboardController`)
  - [x] Servicios de negocio (`AssetService`, `ProviderService`, `VulnerabilityService`, `AuditService`, `CvssValidator`)
  - [x] Capa de acceso a datos con **Repositorios JPA/Hibernate** (7 repositorios en `com.vulnfollowup.repository`)
  - [x] Capa de acceso a datos con **DAO JDBC** (`VulnerabilityImportJdbcDao` con `Connection`/`PreparedStatement`/`rollback()` y `DashboardJdbcDao` con `JdbcTemplate`)
  - [x] Entidades JPA (7 entidades mapeando las 8 tablas + `@Version` + N:M) y DTOs (`com.vulnfollowup.dto`)
- [x] **Configuración externalizada sin credenciales en Git**: [`.env.example`](../.env.example) + `.env` ignorado en [`.gitignore`](../.gitignore)
- [x] **Importación JSON transaccional**:
  - [x] Fichero válido con ≥20 vulnerabilidades reales ([`data/vulnerabilities.json`](../data/vulnerabilities.json), 25 CVE)
  - [x] Fichero erróneo para probar rollback ([`data/vulnerabilities_invalid.json`](../data/vulnerabilities_invalid.json))
  - [x] Endpoint `POST /api/vulnerabilities/import` con validación de integridad, **rollback transaccional completo** ante cualquier fallo e informe claro de errores (verificado en `VulnerabilityImportAndConcurrencyTests`)

---

## B. API REST, Seguridad y Concurrencia (PSP)

- [x] **Servicio REST en Spring Boot operando sobre HTTPS (SSL)** con certificado local configurado (Spring Boot 4.2.0 + `backend/run.ps1`, keystore `.p12` ignorado por Git)
- [x] **Endpoints operativos**:
  - [x] `POST /api/auth/login`, `GET /api/auth/me` y `GET /api/health`
  - [x] Gestión de activos (`GET/POST/PUT /api/assets`, `PATCH /api/assets/{id}/status`)
  - [x] Gestión completa de vulnerabilidades (`GET/POST /api/vulnerabilities`, `GET /api/vulnerabilities/{id}`, `PATCH /api/vulnerabilities/{id}/status`, `POST /api/vulnerabilities/{id}/assessment`, `POST /api/vulnerabilities/import`)
  - [x] Dashboard (`GET /api/dashboard/summary`) y Proveedores (`GET/POST/PUT /api/providers`, `GET /api/providers/{id}/report` con regla DORA *"en riesgo"*)
- [x] **Seguridad RBAC**:
  - [x] Contraseñas almacenadas con hash seguro (`bcrypt` + salt en Supabase Auth)
  - [x] Control de acceso por roles (`ADMIN`, `ANALYST`, `VIEWER`) verificado en servidor en todos los endpoints (`SecurityConfig` + `BearerTokenAuthFilter` + `SupabaseTokenVerifier` + tests `SecurityRbacTests`)
- [x] **Concurrencia**:
  - [x] Ejecución asíncrona en segundo plano con `ExecutorService` (`ConcurrencyConfig` + `POST /api/vulnerabilities/import?async=true` + `GET /api/vulnerabilities/import/{jobId}`)
  - [x] Protección documentada de recurso compartido frente a condiciones de carrera (`SharedImportMetrics` con `ReentrantLock` + `ConcurrentHashMap`, más control optimista `@Version` → `409 CONFLICT` en `PATCH /status`)
- [ ] **Especificación de Casos de Uso y Diagramas de Flujo**:
  - [ ] Especificación detallada de CU1–CU5 (actores, precondiciones, flujo principal, flujos alternativos y postcondiciones)
  - [ ] Diagramas de flujo / actividad / secuencia obligatorios mostrando lógica de negocio, validaciones y manejo de errores

---

## C. Pruebas y Avance Intermodular

- [ ] **Colección de Postman exportada** en `docs/api/`:
  - [ ] Login con los 3 roles (`ADMIN`, `ANALYST`, `VIEWER`)
  - [ ] Alta y filtrado de activos y vulnerabilidades
  - [ ] Importación JSON (válida y errónea con rollback)
  - [ ] Rechazo de peticiones no autorizadas (`401`/`403`) y datos inválidos (`400`)
- [ ] **Avance de clientes**:
  - [x] Esqueleto funcional del cliente web/escritorio Ionic Angular con conexión inicial y login contra `/api/auth/login` *(actualizar a HTTPS al activar SSL)*
  - [ ] Esqueleto funcional de la aplicación móvil Android (conexión inicial y login contra la API)
- [ ] **Diseño UI/UX**: prototipo navegable o wireframes en **Figma** de las pantallas principales de la aplicación móvil
- [ ] **Borradores estructurados de módulos transversales** (`docs/english/`, `docs/ipe/`, `docs/sge/`, `docs/digitalizacion/`, `docs/sostenibilidad/`)
