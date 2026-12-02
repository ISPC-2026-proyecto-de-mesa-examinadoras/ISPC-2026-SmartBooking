# Adaptación de la base de datos de ServiMatch a SmartBooking

Plantilla: [ISPC-MODULO-PROGRAMDOR-WEB-CODIGO-MAESTRO-2026](https://github.com/ISPC-2026-PROGRAMADOR-WEB-CodigoMaestro/ISPC-MODULO-PROGRAMDOR-WEB-CODIGO-MAESTRO-2026).

Implementación local: carpeta [`Backend/`](../Backend/) en este repo (Django 5.2 + DRF + SimpleJWT + MySQL/MariaDB con PyMySQL).

## Qué se conserva del patrón ServiMatch

- App `api` con models, serializers, views, urls, migraciones y `.env` vía `python-decouple`.
- Esquema por migraciones; SQL de semilla solo roles + una sala.
- Contraseña hasheada; nunca se devuelve en el JSON.
- Login por email con verificación de contraseña; fallo uniforme 401.

## Qué cambia (implementado)

| ServiMatch | SmartBooking (Backend/) |
|---|---|
| `APIView` por recurso | ViewSets + `DefaultRouter` para reservas/usuarios |
| Login sin token | SimpleJWT: `access` + `refresh`; logout con blacklist |
| Oficio / Ubicación / DNI | `Sala` + `Reserva`; sin DNI |
| Roles Profesional/Estándar | Administrador / Usuario |
| Campo `contrasena` | `password` del `AbstractBaseUser` (`set_password`) |

Modelos: `Rol`, `Usuario` (`is_active` expuesto como `activo`), `Sala`, `Reserva`.

RN01–RN03 en `Reserva.clean()`. RN04–RN05 en queryset + `IsOwnerOrAdmin` / `IsAdminRole`.

## Endpoints (contrato del final)

| Método | Ruta | Acceso |
|---|---|---|
| POST | `/api/auth/register/` | Público — 201 vacío |
| POST | `/api/auth/login/` | Público — `{ access, refresh }` |
| POST | `/api/auth/refresh/` | Con refresh |
| POST | `/api/auth/logout/` | Autenticado — blacklist del refresh |
| GET / PUT | `/api/perfil/` | Autenticado |
| GET / POST | `/api/reservas/` | Autenticado (listado filtrado por rol) |
| GET / PUT / PATCH / DELETE | `/api/reservas/{id}/` | Dueño o Administrador |
| GET | `/api/usuarios/` | Solo Administrador |
| PATCH | `/api/usuarios/{id}/` | Solo Administrador (`activo`, `rol_id`) |

## Contrato con la app Android

`ApiService`: register (`nombre`, `email`, `password`, `password2`) y login (`email`, `password`). `AuthResponse.access` (y `refresh` para cuando la app lo use). `SessionManager` guarda `access`.

Registro: contraseña robusta (8+, letra, número, especial), email único, rol Usuario. Login inválido → 401 `{ "detail": "Credenciales incorrectas" }`.

## Datos de prueba

```bash
cd Backend
python manage.py migrate
# sql/seed.sql → roles + Sala Norte
# Admin demo: admin@smartbooking.test / Admin#2026
```

## Fuera de alcance de este doc

- No se modifica Código Maestro.
- No Room en la app.
- CRUD visual de reservas en Android: fase siguiente.
