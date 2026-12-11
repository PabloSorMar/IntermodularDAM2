# Gestión de proveedores TIC — borrador SGE

## Objetivo y alcance

Mantener el inventario de proveedores TIC y su relación con activos, identificar señales de riesgo y conservar un informe consultable para el seguimiento interno. El proceso apoya la gestión de terceros; no determina por sí solo el cumplimiento normativo DORA.

## Roles

- **ADMIN:** crea y actualiza datos de proveedores.
- **ANALYST / VIEWER:** consulta proveedores e informes.
- **Responsable de proveedor:** rol organizativo pendiente de asignar por el equipo/empresa del caso.

## Proceso propuesto

```mermaid
flowchart TD
    A[Registrar proveedor y contrato] --> B[Asociar activos]
    B --> C[Revisar criticidad y fecha contractual]
    C --> D[Consultar vulnerabilidades pendientes de los activos]
    D --> E{¿Revisión vencida?}
    E -- Sí --> R[Marcar en riesgo y registrar motivo]
    E -- No --> F{¿Criticidad alta/crítica y CVE críticas pendientes?}
    F -- Sí --> R
    F -- No --> G[Estado sin señal de riesgo]
    R --> H[Generar informe por proveedor]
    G --> H
    H --> I[Asignar seguimiento y fecha de revisión]
```

## Regla implementada en el prototipo

El backend marca `en_riesgo=true` si la fecha de revisión es anterior al día actual, o si el proveedor es de criticidad `ALTA`/`CRITICA` y tiene al menos una vulnerabilidad crítica pendiente. Los estados considerados pendientes son `ABIERTA` y `PENDIENTE_REMEDIACION`. El informe incluye proveedor, activos vinculados y vulnerabilidades pendientes.

## Datos y controles

Datos mínimos: nombre, servicio prestado, criticidad, referencia contractual, fecha de revisión y contacto. Revisar la exactitud antes de alta; limitar la edición a ADMIN; registrar cambios en auditoría; evitar almacenar secretos contractuales o credenciales.

## Pendiente de validación

Completar un diagrama BPMN en la herramienta acordada por el centro, asignar responsables del caso, definir escalados, plazos y evidencias contractuales y revisar la terminología con el módulo de SGE.
