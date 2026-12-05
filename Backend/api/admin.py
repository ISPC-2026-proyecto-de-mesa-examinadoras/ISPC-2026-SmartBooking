from django.contrib import admin
from django.contrib.auth.admin import UserAdmin as DjangoUserAdmin

from .models import Reserva, Rol, Sala, Usuario


@admin.register(Rol)
class RolAdmin(admin.ModelAdmin):
    list_display = ('id', 'nombre_rol')


@admin.register(Sala)
class SalaAdmin(admin.ModelAdmin):
    list_display = ('id', 'nombre')


@admin.register(Reserva)
class ReservaAdmin(admin.ModelAdmin):
    list_display = ('id', 'sala', 'usuario', 'fecha', 'hora_inicio', 'hora_fin')
    list_filter = ('fecha', 'sala')


@admin.register(Usuario)
class UsuarioAdmin(DjangoUserAdmin):
    ordering = ('email',)
    list_display = ('email', 'nombre', 'rol', 'is_active', 'is_staff')
    list_filter = ('is_active', 'rol', 'is_staff')
    search_fields = ('email', 'nombre')
    fieldsets = (
        (None, {'fields': ('email', 'password')}),
        ('Datos', {'fields': ('nombre', 'rol', 'is_active')}),
        ('Permisos', {'fields': ('is_staff', 'is_superuser', 'groups', 'user_permissions')}),
    )
    add_fieldsets = (
        (
            None,
            {
                'classes': ('wide',),
                'fields': ('email', 'nombre', 'rol', 'password1', 'password2', 'is_active', 'is_staff'),
            },
        ),
    )
    filter_horizontal = ('groups', 'user_permissions')
