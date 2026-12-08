# Inicialización de la base de datos en Supabase

## 1. Ejecutar el esquema SQL

1. Abre tu proyecto en [Supabase Dashboard](https://supabase.com/dashboard).
2. Ve a **SQL Editor** → **New query**.
3. Copia y ejecuta el contenido completo de [`001_supabase_schema.sql`](./001_supabase_schema.sql).
4. Comprueba que las 8 tablas y RLS están activas ejecutando:

```sql
select c.relname as table_name, c.relrowsecurity as rls_enabled
  from pg_class c
  join pg_namespace n on n.oid = c.relnamespace
 where n.nspname = 'public' and c.relkind = 'r'
 order by c.relname;
```

## 2. Crear los usuarios de prueba (CU1)

En **Authentication** → **Users** → **Add user** (con *Auto Confirm User* activado), crea tres cuentas de prueba con datos sintéticos:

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
   set role = 'ADMIN',
       full_name = 'Admin VulnFollowUp'
 where email = 'admin@vulnfollowup.local';

update public.profiles
   set role = 'ANALYST',
       full_name = 'Analyst VulnFollowUp'
 where email = 'analyst@vulnfollowup.local';

update public.profiles
   set full_name = 'Viewer Cliente'
 where email = 'viewer@vulnfollowup.local';
```
