# Diagrama Entidad-Relación · VulnFollowUp

Modelo relacional normalizado correspondiente a [`001_supabase_schema.sql`](./001_supabase_schema.sql) (PostgreSQL / Supabase).
Los nombres de las tablas se mantienen en inglés (alineados con las rutas REST del apartado 8) y las columnas utilizan español sin tildes ni `ñ` para garantizar consistencia.

```mermaid
erDiagram
    AUTH_USERS ||--|| PROFILES : "1:1 perfil de negocio"
    PROVIDERS ||--o{ ASSETS : "1:N presta servicio a"
    VULNERABILITIES ||--|{ VULNERABILITY_ASSETS : "N:M afecta a"
    ASSETS ||--o{ VULNERABILITY_ASSETS : "N:M afectado por"
    VULNERABILITIES ||--o{ VULNERABILITY_ASSESSMENTS : "1:N valoraciones CVSS"
    VULNERABILITIES ||--o{ REMEDIATION_EVENTS : "1:N historial remediación"
    PROFILES ||--o{ VULNERABILITIES : "1:N responsable (responsable_id)"
    PROFILES ||--o{ VULNERABILITY_ASSESSMENTS : "1:N evalúa"
    PROFILES ||--o{ REMEDIATION_EVENTS : "1:N comenta/cambia estado"
    PROFILES ||--o{ AUDIT_LOG : "1:N ejecuta acción"

    AUTH_USERS {
        uuid id PK
        text email
        text encrypted_password "bcrypt + salt"
    }

    PROFILES {
        uuid id PK, FK
        text email UK
        text nombre_completo
        text rol "ADMIN | ANALYST | VIEWER"
        boolean activo
        timestamptz fecha_creacion
    }

    PROVIDERS {
        uuid id PK
        text nombre
        text servicio_prestado
        text criticidad "BAJA | MEDIA | ALTA | CRITICA"
        text contrato
        date fecha_revision
        text contacto
        timestamptz fecha_creacion
    }

    ASSETS {
        uuid id PK
        text nombre
        text tipo
        text responsable
        text entorno "PRODUCCION | PREPRODUCCION | DESARROLLO | PRUEBAS"
        text estado "ACTIVO | INACTIVO"
        uuid proveedor_id FK
        timestamptz fecha_creacion
    }

    VULNERABILITIES {
        uuid id PK
        text identificador UK "CVE o ID interno"
        text titulo
        text descripcion
        text referencias
        text estado "ABIERTA | PENDIENTE_REMEDIACION | RESUELTA | CERRADA"
        text version_cvss "3.1 | 4.0"
        text vector_cvss
        numeric puntuacion_base "0.0 - 10.0"
        text severidad "NINGUNA | BAJA | MEDIA | ALTA | CRITICA"
        uuid responsable_id FK
        date fecha_objetivo
        integer version "Control optimista (PSP)"
        timestamptz fecha_creacion
        timestamptz fecha_actualizacion
    }

    VULNERABILITY_ASSETS {
        uuid vulnerabilidad_id PK, FK
        uuid activo_id PK, FK
    }

    VULNERABILITY_ASSESSMENTS {
        uuid id PK
        uuid vulnerabilidad_id FK
        text version_cvss "3.1 | 4.0"
        text vector_cvss
        numeric puntuacion_base "0.0 - 10.0"
        text severidad
        uuid evaluado_por FK
        timestamptz fecha_valoracion
    }

    REMEDIATION_EVENTS {
        uuid id PK
        uuid vulnerabilidad_id FK
        uuid autor_id FK
        text estado_anterior
        text estado_nuevo
        text comentario
        text evidencia
        timestamptz fecha_creacion
    }

    AUDIT_LOG {
        bigserial id PK
        uuid usuario_id FK
        text accion
        text tipo_entidad
        text entidad_id
        jsonb detalle
        timestamptz fecha_creacion
    }
```

## Reglas de integridad garantizadas en PostgreSQL
- **Relación N:M** entre `vulnerabilities` y `assets` mediante `vulnerability_assets` con clave primaria compuesta y borrado en cascada.
- **Coherencia CVSS versión ↔ vector**: `3.1` exige prefijo `CVSS:3.1/` y `4.0` exige prefijo `CVSS:4.0/`.
- **Coherencia CVSS puntuación ↔ severidad**: `0.0 → NINGUNA`, `0.1–3.9 → BAJA`, `4.0–6.9 → MEDIA`, `7.0–8.9 → ALTA`, `9.0–10.0 → CRITICA`.
- **Control optimista concurrente**: columna `vulnerabilities.version` para evitar pérdida de actualizaciones simultáneas (PSP).
