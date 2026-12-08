# Inicialización de la base de datos en Supabase

## 1. Ejecutar el esquema SQL

1. Abre tu proyecto en [Supabase Dashboard](https://supabase.com/dashboard).
2. Ve a **SQL Editor** → **New query**.
3. *(Solo si ya habías creado las tablas anteriormente con columnas en inglés)* Ejecuta primero este reinicio limpio (no borra los usuarios de `auth.users`):

```sql
drop table if exists
  public.audit_log,
  public.remediation_events,
  public.vulnerability_assessments,
  public.vulnerability_assets,
  public.vulnerabilities,
  public.assets,
  public.providers,
  public.profiles
cascade;
```

4. Copia y ejecuta el contenido completo de [`001_supabase_schema.sql`](./001_supabase_schema.sql).
5. Comprueba que las 8 tablas y RLS están activas ejecutando:

```sql
select c.relname as tabla, c.relrowsecurity as rls_activo
  from pg_class c
  join pg_namespace n on n.oid = c.relnamespace
 where n.nspname = 'public' and c.relkind = 'r'
 order by c.relname;
```

## 2. Crear los usuarios de prueba (CU1)

En **Authentication** → **Users** → **Add user** (con *Auto Confirm User* activado), crea tres cuentas de prueba con datos sintéticos (si ya los creaste antes, `001_supabase_schema.sql` los resincroniza automáticamente en `public.profiles`):

| Email sugerido | Rol objetivo |
| :--- | :--- |
| `admin@vulnfollowup.local` | `ADMIN` |
| `analyst@vulnfollowup.local` | `ANALYST` |
| `viewer@vulnfollowup.local` | `VIEWER` |

El trigger `on_auth_user_created` creará automáticamente su perfil en `public.profiles` con rol `VIEWER`.

## 3. Asignar los roles de prueba

Ejecuta en el **SQL Editor**:

```sql
update public.profiles
   set rol = 'ADMIN',
       nombre_completo = 'Admin VulnFollowUp'
 where email = 'admin@vulnfollowup.local';

update public.profiles
   set rol = 'ANALYST',
       nombre_completo = 'Analyst VulnFollowUp'
 where email = 'analyst@vulnfollowup.local';

update public.profiles
   set nombre_completo = 'Viewer Cliente'
 where email = 'viewer@vulnfollowup.local';

select email, nombre_completo, rol, activo
  from public.profiles
 order by rol;
```

## 4. Cargar proveedores TIC y activos iniciales

Ejecuta [`002_seed_initial_data.sql`](./002_seed_initial_data.sql) en el **SQL Editor** para poblar los 5 proveedores y 8 activos iniciales.
