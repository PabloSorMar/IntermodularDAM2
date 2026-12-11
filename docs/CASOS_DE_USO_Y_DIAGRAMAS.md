# Casos de uso y diagramas — VulnFollowUp

## Alcance y actores

- **Administrador (ADMIN):** administra activos y proveedores; consulta y modifica vulnerabilidades.
- **Analista (ANALYST):** registra activos y vulnerabilidades, valora CVSS y gestiona la remediación.
- **Cliente (VIEWER):** consulta los datos autorizados sin modificarlos.
- **Supabase Auth:** valida las credenciales y emite el token Bearer.
- **Backend:** valida el token, obtiene el rol desde `profiles` y aplica las reglas de negocio.

Todos los casos requieren un backend disponible. Salvo CU1, necesitan una sesión autenticada. Los cambios se guardan en la base de datos del backend.

## CU1 — Preparar entorno e iniciar sesión

**Actor principal:** ADMIN, ANALYST o VIEWER.

**Precondiciones:** backend y Supabase Auth disponibles; cuenta de usuario confirmada y perfil creado.
**Disparador:** el usuario abre la aplicación y envía el formulario de acceso.

**Flujo principal**
1. La aplicación solicita correo y contraseña.
2. Valida que ambos campos estén informados y que el correo tenga formato válido.
3. Envía `POST /api/auth/login` por HTTPS.
4. El backend delega la autenticación en Supabase Auth.
5. El backend obtiene el perfil y el rol de la base de datos.
6. La aplicación recibe el token y los datos del usuario y muestra el estado autenticado.

**Alternativas y errores**
- Campos vacíos o correo mal formado: la aplicación señala los campos; no envía la petición.
- Credenciales incorrectas: el backend responde `401`; la aplicación muestra un mensaje y no conserva una sesión.
- Backend o proveedor de identidad inaccesible: se informa del fallo de conexión; no se presenta como un inicio correcto.
- Perfil ausente: se aplica el rol de mínimo privilegio `VIEWER`.

**Postcondiciones:** inicio correcto deja una identidad y un token en memoria; un fallo no deja sesión autenticada.

## CU2 — Consultar y gestionar activos

**Actor principal:** ADMIN o ANALYST. **Actor de consulta:** VIEWER.

**Precondiciones:** sesión válida; los proveedores vinculados deben existir.
**Disparador:** el actor abre activos o solicita alta, edición o cambio de estado.

**Flujo principal**
1. El actor consulta `GET /api/assets`, opcionalmente filtrando por estado, entorno o proveedor.
2. Para crear, completa nombre, tipo, responsable y entorno; opcionalmente indica estado y proveedor.
3. La aplicación envía `POST /api/assets`; el backend valida y guarda el activo.
4. Para editar, envía `PUT /api/assets/{id}` con los campos actualizados.
5. Para desactivar o reactivar, envía `PATCH /api/assets/{id}/status`.
6. El backend registra la operación de auditoría y devuelve el activo actualizado.

**Alternativas y errores**
- VIEWER intenta crear o modificar: `403 PROHIBIDO`.
- Campo obligatorio inválido: `400 DATOS_INVALIDOS`.
- Proveedor inexistente o activo no encontrado: respuesta de error de negocio; no se guarda un vínculo inválido.
- Token ausente o inválido: `401 NO_AUTENTICADO`.

**Postcondiciones:** los cambios válidos quedan persistidos y auditados; los fallos no modifican el activo.

## CU3 — Registrar y consultar vulnerabilidades

**Actor principal:** ADMIN o ANALYST. **Actor de consulta:** los tres roles.

**Precondiciones:** sesión válida y al menos un activo existente para una nueva vulnerabilidad.
**Disparador:** se importa el inventario inicial o se consulta/crea una vulnerabilidad.

**Flujo principal**
1. El actor consulta `GET /api/vulnerabilities` con filtros opcionales y paginación.
2. Para crear, informa identificador, título, descripción, CVSS y activos afectados.
3. El backend valida versión (`3.1` o `4.0`), prefijo del vector, puntuación, severidad y relaciones.
4. El backend persiste la vulnerabilidad y su valoración inicial.
5. El actor consulta el detalle mediante `GET /api/vulnerabilities/{id}`.

**Alternativas y errores**
- CVSS incoherente, activo inexistente o datos requeridos ausentes: `400`; no se crea el registro.
- Identificador duplicado: `409`.
- VIEWER intenta crear: `403`.
- No se encuentra la vulnerabilidad: `404`.

**Postcondiciones:** la vulnerabilidad queda asociada a sus activos y la primera valoración aparece en el historial.

## CU4 — Gestionar remediación y valoraciones

**Actor principal:** ADMIN o ANALYST. **Actor de consulta:** los tres roles.

**Precondiciones:** sesión válida y vulnerabilidad existente.
**Disparador:** el analista cambia estado/responsable, añade comentario/evidencia o reevalúa CVSS.

**Flujo principal**
1. El analista obtiene el detalle, incluida la versión de control optimista.
2. Envía `PATCH /api/vulnerabilities/{id}/status` con estado, versión esperada y datos de seguimiento.
3. El backend valida la transición y la versión; guarda el cambio y el evento de remediación.
4. Si hay una nueva evaluación, envía `POST /api/vulnerabilities/{id}/assessment`.
5. El backend valida CVSS, guarda la valoración y la auditoría.

**Alternativas y errores**
- Otro usuario modificó el registro: `409 CONFLICTO_CONCURRENCIA`; recargar y volver a intentar.
- Estado o valoración inválidos: `400`; se mantiene el estado anterior.
- VIEWER intenta modificar: `403`.
- Vulnerabilidad inexistente: `404`.

**Postcondiciones:** cada cambio aceptado queda reflejado en el estado actual y el historial; los conflictos no pisan cambios ajenos.

## CU5 — Importar vulnerabilidades y consultar proveedores

**Actor principal:** ADMIN o ANALYST. **Consulta de proveedor:** los tres roles.

**Precondiciones:** sesión válida; activos iniciales cargados; fichero JSON con la estructura acordada.
**Disparador:** se carga un lote JSON o se solicita un informe de proveedor.

**Flujo principal**
1. El actor envía el array a `POST /api/vulnerabilities/import`.
2. El DAO valida registros, identificadores, CVSS y activos relacionados dentro del lote.
3. Si todo es válido, inserta vulnerabilidades y relaciones y confirma la transacción.
4. Si se usa `?async=true`, el backend devuelve `202` y el actor consulta `GET /api/vulnerabilities/import/{jobId}`.
5. El actor consulta proveedores con `GET /api/providers` y un informe con `GET /api/providers/{id}/report`.
6. El backend calcula el riesgo según la criticidad, las vulnerabilidades críticas pendientes y la fecha de revisión.

**Alternativas y errores**
- Un registro inválido o duplicado: rollback de todo el lote e informe de fila/causa; no queda ninguna fila del lote.
- Fichero vacío: error de validación.
- Trabajo asíncrono con error interno: estado final `FALLIDA`, no `EN_PROCESO` indefinidamente.
- Proveedor inexistente: `404`; rol sin permiso de importación: `403`.

**Postcondiciones:** lote válido importado íntegramente o lote rechazado sin cambios parciales; informe de proveedor calculado desde los datos persistidos.

## Diagramas

### Acceso, autenticación y autorización

```mermaid
sequenceDiagram
    actor U as Usuario
    participant A as Ionic / Android
    participant API as Backend REST
    participant Auth as Supabase Auth
    participant DB as PostgreSQL
    U->>A: Correo y contraseña
    A->>API: POST /api/auth/login
    API->>Auth: Validar credenciales
    Auth-->>API: JWT e identidad
    API->>DB: Leer perfil y rol
    DB-->>API: Perfil
    API-->>A: Token y usuario
    A->>API: Petición con Bearer token
    API->>Auth: Verificar token
    Auth-->>API: Identidad válida
    API->>DB: Consultar rol vigente
    DB-->>API: ADMIN / ANALYST / VIEWER
    API-->>A: Recurso o 401/403
```

### Validación y transacción de importación

```mermaid
flowchart TD
    A[Recibir lote JSON] --> B{¿Lote vacío?}
    B -- Sí --> E[Responder error de validación]
    B -- No --> C[Iniciar transacción JDBC]
    C --> D[Validar cada registro y sus activos]
    D --> F{¿Hay errores?}
    F -- Sí --> G[ROLLBACK de todo el lote]
    G --> H[Responder filas y causas]
    F -- No --> I[INSERT vulnerabilidades y relaciones]
    I --> J{¿Falla SQL?}
    J -- Sí --> G
    J -- No --> K[COMMIT]
    K --> L[Responder resultado completo]
```

### Ciclo de remediación y control optimista

```mermaid
flowchart TD
    A[Leer vulnerabilidad y versión] --> B[Enviar estado y versión esperada]
    B --> C{¿Versión coincide?}
    C -- No --> D[409: recargar datos]
    C -- Sí --> E{¿Estado válido?}
    E -- No --> F[400: mantener estado actual]
    E -- Sí --> G[Actualizar estado y versión]
    G --> H[Guardar evento y auditoría]
    H --> I[Devolver detalle actualizado]
```
