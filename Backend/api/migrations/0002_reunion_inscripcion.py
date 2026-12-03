from django.conf import settings
from django.db import migrations, models
import django.db.models.deletion


def inscribir_organizadores(apps, schema_editor):
    Reserva = apps.get_model('api', 'Reserva')
    Inscripcion = apps.get_model('api', 'Inscripcion')
    Usuario = apps.get_model('api', 'Usuario')
    for reserva in Reserva.objects.all():
        usuario = Usuario.objects.filter(pk=reserva.usuario_id).first()
        if usuario is not None and not reserva.nombre_contacto:
            reserva.nombre_contacto = usuario.nombre
            if not reserva.titulo or reserva.titulo == 'Reunión':
                reserva.titulo = (reserva.motivo or 'Reunión')[:120]
            reserva.save(update_fields=['nombre_contacto', 'titulo'])
        Inscripcion.objects.get_or_create(reserva_id=reserva.id, usuario_id=reserva.usuario_id)


class Migration(migrations.Migration):

    dependencies = [
        ('api', '0001_initial'),
        migrations.swappable_dependency(settings.AUTH_USER_MODEL),
    ]

    operations = [
        migrations.AddField(
            model_name='reserva',
            name='titulo',
            field=models.CharField(default='Reunión', max_length=120),
        ),
        migrations.AddField(
            model_name='reserva',
            name='nombre_contacto',
            field=models.CharField(blank=True, max_length=100),
        ),
        migrations.AddField(
            model_name='reserva',
            name='telefono',
            field=models.CharField(blank=True, max_length=30),
        ),
        migrations.AddField(
            model_name='reserva',
            name='cupo',
            field=models.PositiveSmallIntegerField(default=4),
        ),
        migrations.CreateModel(
            name='Inscripcion',
            fields=[
                ('id', models.BigAutoField(auto_created=True, primary_key=True, serialize=False, verbose_name='ID')),
                ('creada', models.DateTimeField(auto_now_add=True)),
                ('reserva', models.ForeignKey(on_delete=django.db.models.deletion.CASCADE, related_name='inscripciones', to='api.reserva')),
                ('usuario', models.ForeignKey(on_delete=django.db.models.deletion.CASCADE, related_name='inscripciones', to=settings.AUTH_USER_MODEL)),
            ],
        ),
        migrations.AddConstraint(
            model_name='inscripcion',
            constraint=models.UniqueConstraint(fields=('reserva', 'usuario'), name='inscripcion_unica'),
        ),
        migrations.RunPython(inscribir_organizadores, migrations.RunPython.noop),
    ]
