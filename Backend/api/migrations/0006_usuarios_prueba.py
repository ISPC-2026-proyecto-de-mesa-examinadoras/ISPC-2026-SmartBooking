from django.contrib.auth.hashers import make_password
from django.db import migrations

# Usuarios de prueba (documentados en README.md y en la wiki).
USUARIOS_PRUEBA = [
    {
        'email': 'admin@smartbooking.com',
        'nombre': 'Administrador SmartBooking',
        'password': 'Admin#2026',
        'rol': 'Administrador',
        'es_admin': True,
    },
    {
        'email': 'usuario@smartbooking.com',
        'nombre': 'Usuario SmartBooking',
        'password': 'Usuario#2026',
        'rol': 'Usuario',
        'es_admin': False,
    },
]


def crear_usuarios_prueba(apps, schema_editor):
    Rol = apps.get_model('api', 'Rol')
    Usuario = apps.get_model('api', 'Usuario')
    roles = {}
    for nombre_rol in ('Administrador', 'Usuario'):
        roles[nombre_rol], _ = Rol.objects.get_or_create(nombre_rol=nombre_rol)
    for datos in USUARIOS_PRUEBA:
        # Si el usuario ya existe no se toca (ni la contraseña).
        if Usuario.objects.filter(email=datos['email']).exists():
            continue
        Usuario.objects.create(
            email=datos['email'],
            nombre=datos['nombre'],
            password=make_password(datos['password']),
            rol=roles[datos['rol']],
            is_active=True,
            is_staff=datos['es_admin'],
            is_superuser=datos['es_admin'],
        )


class Migration(migrations.Migration):

    dependencies = [
        ('api', '0005_usuario_informacion'),
    ]

    operations = [
        migrations.RunPython(crear_usuarios_prueba, migrations.RunPython.noop),
    ]
