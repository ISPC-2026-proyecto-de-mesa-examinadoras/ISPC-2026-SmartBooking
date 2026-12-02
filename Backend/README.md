# SmartBooking — Backend (Django REST)

API REST para la app Android SmartBooking. Rama de trabajo local; Kevin publica en GitHub cuando el QA pase.

## Stack

- Django 5.2 + Django REST Framework
- SimpleJWT (access + refresh, blacklist en logout)
- MySQL / MariaDB (`PyMySQL`)
- Credenciales en `.env` (ver `.env.example`)

## Endpoints

| Método | Ruta | Acceso |
|--------|------|--------|
| POST | `/api/auth/register/` | Público |
| POST | `/api/auth/login/` | Público |
| POST | `/api/auth/refresh/` | Público (con refresh) |
| POST | `/api/auth/logout/` | Autenticado |
| GET / PUT | `/api/perfil/` | Autenticado |
| GET / POST | `/api/reservas/` | Autenticado |
| GET / PUT / PATCH / DELETE | `/api/reservas/{id}/` | Dueño o admin |
| GET | `/api/usuarios/` | Admin |
| PATCH | `/api/usuarios/{id}/` | Admin |

## Cómo levantar

```bash
cd Backend
python -m venv .venv
.venv\Scripts\activate
pip install -r requirements.txt
copy .env.example .env
python manage.py migrate
# seed
C:\xampp\mysql\bin\mysql.exe -u root smartbooking_db < sql\seed.sql
python manage.py runserver 0.0.0.0:8000
```

Admin: `python manage.py createsuperuser`

## Reglas de negocio

- RN01: sin solapamiento en la misma sala
- RN02: no reservar en el pasado
- RN03: hora_fin > hora_inicio
- RN04 / RN05: dueño vs administrador
