from datetime import datetime

from django.contrib.auth.models import AbstractBaseUser, BaseUserManager, PermissionsMixin
from django.core.exceptions import ValidationError
from django.db import models
from django.utils import timezone


class Rol(models.Model):
    nombre_rol = models.CharField(max_length=50, unique=True)

    def __str__(self):
        return self.nombre_rol


class UsuarioManager(BaseUserManager):
    def create_user(self, email, nombre, password=None, **extra_fields):
        if not email:
            raise ValueError('El email es obligatorio')
        email = self.normalize_email(email)
        extra_fields.setdefault('is_active', True)
        user = self.model(email=email, nombre=nombre, **extra_fields)
        user.set_password(password)
        user.save(using=self._db)
        return user

    def create_superuser(self, email, nombre, password=None, **extra_fields):
        extra_fields.setdefault('is_staff', True)
        extra_fields.setdefault('is_superuser', True)
        extra_fields.setdefault('is_active', True)
        if not extra_fields.get('rol'):
            rol, _ = Rol.objects.get_or_create(nombre_rol='Administrador')
            extra_fields['rol'] = rol
        return self.create_user(email, nombre, password, **extra_fields)


class Usuario(AbstractBaseUser, PermissionsMixin):
    nombre = models.CharField(max_length=100)
    informacion = models.TextField(blank=True, default='')
    email = models.EmailField(unique=True)
    rol = models.ForeignKey(Rol, on_delete=models.PROTECT, related_name='usuarios')
    is_active = models.BooleanField(default=True)
    is_staff = models.BooleanField(default=False)
    date_joined = models.DateTimeField(default=timezone.now)
    deleted_at = models.DateTimeField(null=True, blank=True)

    objects = UsuarioManager()

    USERNAME_FIELD = 'email'
    REQUIRED_FIELDS = ['nombre']

    def __str__(self):
        return self.email

    def es_administrador(self):
        return self.rol is not None and self.rol.nombre_rol == 'Administrador'


class Sala(models.Model):
    nombre = models.CharField(max_length=100)
    descripcion = models.TextField(blank=True)

    def __str__(self):
        return self.nombre


class Reserva(models.Model):
    usuario = models.ForeignKey(Usuario, on_delete=models.CASCADE, related_name='reservas')
    sala = models.ForeignKey(Sala, on_delete=models.PROTECT, related_name='reservas')
    fecha = models.DateField()
    hora_inicio = models.TimeField()
    hora_fin = models.TimeField()
    motivo = models.CharField(max_length=255, blank=True)
    titulo = models.CharField(max_length=120, default='Reunión')
    nombre_contacto = models.CharField(max_length=100, blank=True)
    telefono = models.CharField(max_length=30, blank=True)
    cupo = models.PositiveSmallIntegerField(default=4)

    class Meta:
        ordering = ['fecha', 'hora_inicio']

    def __str__(self):
        return f'{self.sala} {self.fecha} {self.hora_inicio}-{self.hora_fin}'

    def clean(self):
        # RN03
        if self.hora_inicio and self.hora_fin and self.hora_fin <= self.hora_inicio:
            raise ValidationError({'hora_fin': 'La hora de fin debe ser posterior a la de inicio.'})

        # RN02
        if self.fecha and self.hora_inicio:
            inicio = datetime.combine(self.fecha, self.hora_inicio)
            if timezone.is_aware(timezone.now()):
                inicio = timezone.make_aware(inicio, timezone.get_current_timezone())
            if inicio < timezone.now():
                raise ValidationError({'fecha': 'No se puede reservar en fechas u horarios pasados.'})

        # RN01 — solapamiento [inicio, fin) misma sala / mismo día
        if self.fecha and self.hora_inicio and self.hora_fin and self.sala_id:
            qs = Reserva.objects.filter(
                sala_id=self.sala_id,
                fecha=self.fecha,
                hora_inicio__lt=self.hora_fin,
                hora_fin__gt=self.hora_inicio,
            )
            if self.pk:
                qs = qs.exclude(pk=self.pk)
            if qs.exists():
                raise ValidationError(
                    {'hora_inicio': 'Ya existe una reserva que se solapa en esa sala y horario.'}
                )

    def save(self, *args, **kwargs):
        self.full_clean()
        return super().save(*args, **kwargs)


class Inscripcion(models.Model):
    reserva = models.ForeignKey(Reserva, on_delete=models.CASCADE, related_name='inscripciones')
    usuario = models.ForeignKey(Usuario, on_delete=models.CASCADE, related_name='inscripciones')
    creada = models.DateTimeField(auto_now_add=True)

    class Meta:
        constraints = [
            models.UniqueConstraint(fields=('reserva', 'usuario'), name='inscripcion_unica'),
        ]

    def __str__(self):
        return f'{self.usuario} → {self.reserva_id}'


class Mensaje(models.Model):
    reserva = models.ForeignKey(Reserva, on_delete=models.CASCADE, related_name='mensajes')
    usuario = models.ForeignKey(Usuario, on_delete=models.CASCADE, related_name='mensajes')
    texto = models.CharField(max_length=500)
    creado = models.DateTimeField(auto_now_add=True)

    class Meta:
        ordering = ['creado']

    def __str__(self):
        return f'{self.usuario_id}: {self.texto[:40]}'
