# Sostenibilidad y operación responsable — borrador

> Las tablas de medición son plantillas. No se han inventado resultados ni ahorros; medir con el mismo conjunto de datos y condiciones antes de completar el informe.

## ODS relacionados

- **ODS 8 — Trabajo decente y crecimiento económico:** trabajo responsable y formación en competencias digitales.
- **ODS 9 — Industria, innovación e infraestructura:** procesos digitales mantenibles y resilientes.
- **ODS 12 — Producción y consumo responsables:** limitar transferencias y recursos innecesarios; gestionar datos y equipos durante su ciclo de vida.
- **ODS 16 — Paz, justicia e instituciones sólidas:** trazabilidad, acceso por roles y evidencias de cambios.

## Impactos potenciales

| Aspecto | Beneficio posible | Riesgo / mitigación |
|---|---|---|
| Centralización de seguimiento | Menos duplicación manual. | Calidad incorrecta de datos; validar fuente y responsable. |
| Paginación de consultas | Menos filas y bytes por respuesta. | Medir en escenarios idénticos y no asumir ahorro previo. |
| Importación por lotes | Menos trabajo repetitivo y cargas parciales. | Un error revierte el lote; proporcionar informe y corregir antes de reintentar. |
| Infraestructura cloud | Acceso remoto y servicios gestionados. | Consumo energético y dependencia; dimensionar, apagar entornos de prueba y revisar región/retención. |
| Auditoría y acceso | Mejora la rendición de cuentas. | Retención excesiva; definir minimización y política de borrado. |

## Medición antes/después (pendiente de ejecutar)

| Mejora | Indicador | Método repetible | Antes | Después |
|---|---|---|---|---|
| Paginación | Bytes recibidos / tiempo de respuesta para N registros. | Misma consulta, base, tamaño de página, red y número de repeticiones; registrar mediana. | Pendiente de medir | Pendiente de medir |
| Caché (si se implementa) | Peticiones repetidas, bytes y tiempo; consistencia de datos. | Comparar lectura sin caché y con caché, incluyendo invalidación y datos actualizados. | Pendiente; caché no implementada | No medir hasta implementarla |

No convertir tiempos o bytes en emisiones de CO₂ sin una metodología y una fuente energética aplicables. Registrar herramienta, fecha, entorno, muestra y limitaciones.

## Resiliencia operativa

Documentar copias de seguridad y restauración, disponibilidad de Supabase/backend, tratamiento de certificados, recuperación tras importación fallida y comunicación de incidentes. Probar restauración antes de afirmar que existe una estrategia eficaz.

## Decálogo de buenas prácticas

1. Recoger solo los datos necesarios y preferir datos sintéticos en desarrollo.
2. Apagar servicios y emuladores cuando no se utilicen.
3. Mantener dependencias actualizadas y eliminar paquetes no usados.
4. Usar paginación y filtros para limitar consultas.
5. Evitar logs con credenciales, tokens o datos personales.
6. Definir retención y borrado de datos.
7. Preferir formatos abiertos y documentación reutilizable.
8. Reutilizar equipos y prolongar su vida útil.
9. Medir consumos y mejoras con pruebas comparables, no estimaciones sin fuente.
10. Diseñar procedimientos de continuidad y recuperación y ensayarlos.

## Pendiente

Completar la extensión exigida por el módulo, citar fuentes ODS/energía, recoger mediciones reales de al menos dos mejoras implementadas y validar las conclusiones con el profesorado.
