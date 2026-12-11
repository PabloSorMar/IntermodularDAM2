# Digitalización del seguimiento de vulnerabilidades — borrador

> Borrador estructurado para ampliar con fuentes, extensión solicitada y revisión del profesorado. No se presentan estimaciones como mediciones.

## 1. Contexto del sector financiero y DORA

Las entidades financieras dependen de servicios digitales, infraestructuras y proveedores TIC. La resiliencia operativa requiere inventariar dependencias, evaluar riesgos, responder a incidentes y conservar evidencias. DORA establece un marco europeo para la resiliencia operativa digital y la gestión del riesgo TIC, incluido el riesgo de terceros.

**Completar:** añadir referencias oficiales, fecha de consulta y artículos concretos pertinentes al alcance del proyecto. Evitar afirmar que VulnFollowUp certifica o garantiza cumplimiento.

## 2. Problema y solución digital

Una hoja de cálculo aislada dificulta enlazar activo, vulnerabilidad, propietario, estado, evidencia y proveedor. El prototipo centraliza esos datos en PostgreSQL y expone una API con autorización por roles. Importación transaccional evita cargas parciales; control optimista ayuda a detectar ediciones concurrentes.

## 3. Tecnologías habilitadoras

- **API REST y arquitectura por capas:** separación de presentación, reglas y persistencia.
- **PostgreSQL/Supabase:** persistencia relacional; el acceso de negocio pasa por el backend.
- **Ionic/Angular/Capacitor:** cliente web y base reutilizable para Android.
- **JPA y JDBC:** operaciones de dominio y carga por lotes transaccional.
- **HTTPS, tokens y roles:** protección del transporte y autorización en servidor.
- **Automatización de pruebas:** verificación repetible de endpoints, reglas y rollback.

## 4. Madurez digital

| Dimensión | Situación inicial | Situación del prototipo | Evidencia a aportar |
|---|---|---|---|
| Datos | Registros no centralizados (hipótesis del caso). | Esquema relacional y datos sintéticos. | Validación con usuarios y ER final. |
| Proceso | Seguimiento manual (hipótesis). | Estados, eventos y reglas por proveedor. | Diagrama de proceso y pruebas de usuario. |
| Seguridad | No evaluada en el caso académico. | Roles y tokens validados en servidor. | Revisión de configuración y pruebas de acceso. |
| Medición | Sin línea base. | API de resumen y datos de muestra. | Resultados antes/después medidos. |

## 5. Hoja de ruta propuesta

1. **Completar cliente móvil/web:** listar y filtrar vulnerabilidades, estados de carga/error y detalle.
2. **Añadir operación y gobierno:** informes exportables, auditoría revisable y reglas de retención.
3. **Pilotar con datos sintéticos:** medir tiempos, errores de carga y usabilidad; no introducir datos reales sensibles sin autorización.
4. **Preparar despliegue seguro:** certificados, gestión de secretos, copias, monitorización y procedimiento de recuperación.

## 6. Flujo de datos

```mermaid
flowchart LR
    U[Usuario] -->|credenciales| APP[Ionic / Android]
    APP -->|HTTPS: login y Bearer token| API[Backend REST]
    API -->|verificar token| AUTH[Supabase Auth]
    API -->|JPA/JDBC| DB[(PostgreSQL)]
    DB -->|perfil, activos, CVE, proveedores| API
    API -->|respuesta autorizada| APP
    API --> AUD[Auditoría]
    FILE[JSON de CVE sintético] -->|importación transaccional| API
```

## 7. Riesgos, ética y privacidad

No usar el prototipo para escanear sistemas ni cargar CVE asociadas a clientes reales sin permiso. Aplicar mínimo privilegio, proteger tokens, limitar datos personales, registrar accesos administrativos y revisar licencias/fuentes de datos. El equipo debe definir quién puede ver/exportar informes y cuánto tiempo se conservan.

## 8. Evidencias y referencias pendientes

Añadir fuentes oficiales de DORA, metodología de evaluación, capturas del prototipo, medidas verificables y referencias con fecha. Toda afirmación de mejora debe acompañarse de método, muestra y resultados reales.
