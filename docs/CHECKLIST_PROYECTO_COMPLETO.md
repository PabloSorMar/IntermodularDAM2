# Checklist Completa del Proyecto Intermodular: VulnFollowUp (2.º DAM)

> Checklist integral de los 10 módulos (5 técnicos + 5 transversales), entregables comunes y defensa final, adaptada al stack **Ionic Angular + Spring Boot (HTTPS/SSL) + Supabase (PostgreSQL)**.

---

## 0. Preparación del entorno y arquitectura base

- [x] Repositorio inicializado (`IntermodularDAM2`) con [`.gitignore`](../.gitignore)
- [x] Proyecto base **Ionic Angular** creado en [`IntermodularDAM/`](../IntermodularDAM) (Ionic 9, Angular 22 standalone, Capacitor 8, Vitest, Playwright, ESLint/Prettier)
- [x] Esquema SQL de **Supabase/PostgreSQL** en [`database/001_supabase_schema.sql`](../database/001_supabase_schema.sql) (8 tablas en inglés con columnas en español, `CHECK` CVSS y RLS) y guía en [`database/README.md`](../database/README.md)
- [x] Estructura de carpetas recomendada (`backend/`, `data/`, `database/`, `docs/*`)
- [x] Configuración externalizada ([`.env.example`](../.env.example) sin contraseñas + `.env` ignorado por Git) y entornos tipados en [`IntermodularDAM/src/environments/`](../IntermodularDAM/src/environments)
- [x] Esquema ejecutado en Supabase Dashboard y 3 usuarios de prueba creados (`ADMIN`, `ANALYST`, `VIEWER`)
- [ ] Confirmar con el profesor de PMDM si el APK de Ionic + Capacitor sustituye a la app Android nativa o si requiere proyecto Android separado

---

## 1. Datos iniciales y ficheros de carga (`data/` y `database/`)

- [x] **CU1 (Preparar el entorno)**: script SQL idempotente [`database/002_seed_initial_data.sql`](../database/002_seed_initial_data.sql)
- [x] Fichero de **activos de prueba**: [`data/assets.json`](../data/assets.json) (8 activos vinculados a proveedores TIC)
- [x] Fichero de **proveedores TIC de prueba**: [`data/providers.json`](../data/providers.json) (5 proveedores con casos "en riesgo")
- [x] Fichero de **vulnerabilidades públicas reales**: [`data/vulnerabilities.json`](../data/vulnerabilities.json) (25 CVE verificados de NVD/MITRE con CVSS v3.1 y v4.0 y relaciones N:M)
- [x] Fichero JSON **con errores intencionados** para rollback: [`data/vulnerabilities_invalid.json`](../data/vulnerabilities_invalid.json)
- [x] Diagrama Entidad-Relación (ER): [`database/ER_DIAGRAM.md`](../database/ER_DIAGRAM.md)

---

## 2. Backend Spring Boot + Persistencia en Supabase (AD + PSP + SGE)

### 2.1. Acceso a Datos (AD)
- [x] Capa de persistencia separada por capas en Spring Boot con **Repositorios JPA/Hibernate y DAO JDBC** conectada a Supabase (PostgreSQL)
- [x] `schema.sql` y `data.sql` reproducibles en [`backend/src/main/resources/`](../backend/src/main/resources)
- [x] CRUD completo de **Activos** (nombre, tipo, responsable, entorno, estado)
- [x] CRUD completo de **Vulnerabilidades** con relación **N:M** con activos y tabla de valoraciones CVSS
- [x] Validación estricta de coherencia CVSS (`3.1`/`4.0` ↔ prefijo del vector ↔ puntuación `0.0–10.0` ↔ severidad)
- [x] **Importador JSON transaccional** (≥20 vulnerabilidades): validación, informe de errores y **rollback completo** si falla un registro (`VulnerabilityImportJdbcDao`)
- [x] Consultas con **filtros combinados** (severidad, estado, activo, responsable, rango de puntuación) + paginación
- [x] Consultas de agregación para el **dashboard** (totales por severidad y estado en `DashboardJdbcDao`)
- [x] Pruebas automatizadas de integridad e importación (fichero válido y fichero erróneo con rollback)

### 2.2. Programación de Servicios y Procesos (PSP)
- [x] Servicio REST en **Spring Boot sobre HTTPS (SSL)** con certificado local configurado ([`backend/`](../backend))
- [x] Autenticación por token (`POST /api/auth/login` + `GET /api/auth/me`) + control de roles **RBAC en servidor** (`ADMIN`, `ANALYST`, `VIEWER`)
- [x] Endpoints REST mínimos operativos:
  - [x] `POST /api/auth/login` (en Spring Boot sobre HTTPS)
  - [x] `GET /api/assets` (y creación/edición/desactivación para `ADMIN`/`ANALYST`)
  - [x] `GET /api/vulnerabilities` (filtros + paginación)
  - [x] `GET /api/vulnerabilities/{id}`
  - [x] `POST /api/vulnerabilities` (`ANALYST`/`ADMIN`)
  - [x] `PATCH /api/vulnerabilities/{id}/status` (estado, responsable, comentario, evidencia + control optimista `409`)
  - [x] `POST /api/vulnerabilities/{id}/assessment` (valoración CVSS)
  - [x] `GET /api/dashboard/summary`
- [x] Tareas en segundo plano mediante `ExecutorService` (`POST /api/vulnerabilities/import?async=true`)
- [x] Recurso compartido identificado y protegido (`SharedImportMetrics` con `ReentrantLock` + control optimista `@Version`)
- [ ] **Prueba de concurrencia reproducible** demostrando pérdida de actualizaciones sin sincronización y su corrección *(protegida ya probada; falta demostración comparativa "sin sincronización" para defensa)*
- [ ] **Proceso externo con `ProcessBuilder`** para generar informe CSV/HTML (o mantenimiento), capturando salida, código de retorno y errores
- [x] Logs de operaciones relevantes, hilos y procesos **sin exponer contraseñas ni tokens completos**
- [ ] Especificación detallada de **Casos de Uso (CU1–CU5)** + **Diagramas de flujo / secuencia**
- [ ] Documentación del contrato HTTP/API en inglés (`docs/api/`) + **Colección de Postman exportada**

### 2.3. Sistemas de Gestión Empresarial (SGE — Proveedores TIC / DORA)
- [ ] Diagrama de procesos **BPMN** de gestión de proveedores TIC + descripción en `docs/sge/`
- [x] Entidad y persistencia de **Proveedor TIC** vinculada a los activos
- [x] Endpoints de proveedores respetando roles (`ADMIN` gestiona; `ANALYST`/`VIEWER` consultan): `GET /api/providers`, `POST/PUT /api/providers`, `GET /api/providers/{id}/report`
- [x] **Regla de negocio**: marcar proveedor **"en riesgo"** si es crítico con vulnerabilidades críticas abiertas o si `fecha_revision` ha vencido
- [x] Informe o cuadro de mando por proveedor (vulnerabilidades pendientes, severidad y fecha objetivo)

---

## 3. Cliente Web / Escritorio con Ionic Angular (Desarrollo de Interfaces — DI)

- [ ] **Wireframes interactivos (Figma)** + guía de estilo básica cumpliendo **WCAG 2.1 AA** (contraste, foco de teclado, ARIA)
- [x] Arquitectura base modular en Ionic Angular + pantalla inicial de **Login** consumiendo `POST /api/auth/login`
- [ ] Gestión completa de sesión, guards e interceptores HTTP (token `Bearer` y manejo visible de errores/permisos)
- [ ] **Dashboard analítico** con gráficos interactivos (por severidad y estado) y exportación de informes (**PDF/CSV**)
- [ ] **CU2 — Gestión de activos**: listado, alta, edición y desactivación (`ADMIN`/`ANALYST`) con validación de formularios
- [ ] **CU3 — Gestión de vulnerabilidades**: listado con filtros combinados, paginación, alta con validación CVSS, severidad explicada con palabras sencillas y detalle completo
- [ ] **CU4 — Ciclo de remediación**: responsable, comentario, evidencia, cambio de estado e historial
- [ ] **CU5 — Vista `VIEWER`**: consulta y resumen de evidencias en solo lectura
- [ ] Pantalla de **Importación JSON** (subida, estado y tabla de errores)
- [ ] Módulo visual de **Proveedores TIC** (gestión `ADMIN`, indicador "en riesgo" e informe por proveedor)
- [ ] **Soporte i18n (inglés/español)** para mostrar la interfaz en inglés
- [ ] **Empaquetado y despliegue**: `Dockerfile` + `docker-compose.yml` con Nginx optimizado (o instalador Electron/Tauri)
- [ ] Tests unitarios (`npm run test:unit`), E2E (`npm run test:e2e`), lint limpio (`npm run lint`) y capturas + breve informe de usabilidad/accesibilidad

---

## 4. Aplicación Móvil Android (PMDM)

- [ ] Prototipo/wireframes en **Figma** de las pantallas principales de la app móvil
- [ ] Esqueleto funcional con conexión inicial y **Login** contra la API REST
- [ ] Listado de vulnerabilidades con **filtros** y estados explícitos de **carga**, **error** y **lista vacía**
- [ ] Pantalla de **detalle de vulnerabilidad** (vector, puntuación, severidad, referencias)
- [ ] Actualización limitada para `ANALYST` (cambio de estado o asignación de responsable)
- [ ] **Caché local básica** (Room/DataStore o Capacitor Preferences/SQLite) para consultar el último listado **sin conexión**
- [ ] **APK de prueba** compilado + pruebas en emulador + guion de pruebas + capturas/vídeo corto

---

## 5. Módulos Transversales (`docs/`)

### 5.1. Ampliación de Inglés (`docs/english/` y raíz)
- [x] [`README.md`](../README.md) completo **en inglés** (arquitectura, requisitos, instalación, configuración, uso y usuarios de prueba) *(revisar manualmente y completar nombres del equipo)*
- [ ] **Glosario técnico bilingüe** (inglés–español, ≥30 términos)
- [ ] **Executive summary** en inglés (1 página) para el responsable de riesgos del cliente
- [ ] Recursos de interfaz en inglés (revisados manualmente)

### 5.2. Inglés Profesional (`docs/english/`)
- [ ] **Guion del vídeo de demostración** en inglés revisado
- [ ] **Vídeo de demostración en inglés** (3–5 min, MP4) con participación de todo el equipo
- [ ] **Guion y diapositivas en inglés** para el bloque de la defensa (≥3 min)

### 5.3. Itinerario Personal para la Empleabilidad II (`docs/ipe/`)
- [ ] **Lean Canvas**, análisis de entorno, **competencia** (≥3 soluciones) y **DAFO**
- [ ] Propuesta y justificación de **forma jurídica**
- [ ] **Presupuesto del proyecto** en hoja de cálculo
- [ ] Plan de trabajo (Gantt/Kanban), roles, contribuciones individuales y **≥2 actas de seguimiento**
- [ ] **Portfolios profesionales actualizados** (LinkedIn, GitHub y CV)

### 5.4. Digitalización Aplicada (`docs/digitalizacion/`)
- [ ] **Informe de digitalización** (4–6 págs.: sector financiero y DORA, tecnologías habilitadoras, madurez digital antes/después, hoja de ruta ≥3 acciones, riesgos y ética)
- [ ] **Diagrama de flujo de datos**

### 5.5. Sostenibilidad Aplicada (`docs/sostenibilidad/`)
- [ ] **Informe de sostenibilidad** (3–5 págs.: ODS 8, 9, 12 y 16, impactos, **medición antes y después de ≥2 mejoras** — ej. paginación y caché —, estimación de consumo y resiliencia operativa)
- [ ] **Decálogo de buenas prácticas sostenibles**

---

## 6. Seguridad, Memoria Única y Defensa Final

- [ ] Breve **modelo de amenazas** y revisión de seguridad (sin secretos en Git ni logs, roles en backend)
- [ ] **Declaración de uso de IA** del equipo
- [ ] **Memoria única en PDF** (30 % de la nota) con los 10 módulos y contribuciones individuales
- [ ] Subida completa (PDF + enlace al repositorio accesible) en la actividad «Proyecto intermodular» de **todos los módulos**
- [ ] **Ensayo de defensa final** (20 min + 5 min preguntas técnicas — 50 % de la nota) cubriendo todo el recorrido del apartado 13
