# Pruebas de API con Postman

Importa `VulnFollowUp.postman_collection.json` y `VulnFollowUp.postman_environment.json` en Postman. Selecciona el entorno y sustituye los valores `REEMPLAZAR_*` por las credenciales de las cuentas de prueba de Supabase; el fichero exportado no contiene contraseñas reales.

## Ejecución local

1. Arranca el backend con `backend/run.ps1` y confirma `GET https://localhost:8443/api/health`.
2. En Postman, permite certificados SSL autofirmados solo para esta prueba local (Settings → General → SSL certificate verification). No desactives la verificación en entornos reales.
3. Ejecuta las tres peticiones de login para guardar `adminToken`, `analystToken` y `viewerToken`.
4. Ejecuta [`002_seed_initial_data.sql`](../../database/002_seed_initial_data.sql) si la base no tiene los datos iniciales. La colección captura automáticamente el ID y nombre del primer activo al ejecutar **Activos / Listar**.
5. Ejecuta el resto de solicitudes con los roles indicados. Las operaciones de alta guardan IDs en el entorno.

La importación válida de la colección usa un registro sintético y un activo existente. La importación inválida incluye primero un registro correcto y después uno con CVSS incoherente; verifica el `400` y el rollback completo. El backend testea además la carga completa de [`../../data/vulnerabilities.json`](../../data/vulnerabilities.json) (25 registros) y el fichero inválido.

## Cobertura

La colección cubre login de los tres roles, lectura y alta de activos/vulnerabilidades, filtros, importaciones válida e inválida, `401`, `403`, `400` y `409` por versión optimista. Los IDs de alta se guardan como variables para poder ejecutar las solicitudes siguientes.
