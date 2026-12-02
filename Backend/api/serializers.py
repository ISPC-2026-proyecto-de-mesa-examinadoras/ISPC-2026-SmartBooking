from django.contrib.auth.password_validation import validate_password
from django.core.exceptions import ValidationError as DjangoValidationError
from rest_framework import serializers

from .models import Reserva, Rol, Sala, Usuario


class RolSerializer(serializers.ModelSerializer):
    class Meta:
        model = Rol
        fields = ('id', 'nombre_rol')


class RegisterSerializer(serializers.Serializer):
    nombre = serializers.CharField(max_length=100)
    email = serializers.EmailField()
    password = serializers.CharField(write_only=True)
    password2 = serializers.CharField(write_only=True)

    def validate_email(self, value):
        if Usuario.objects.filter(email__iexact=value).exists():
            raise serializers.ValidationError('Ya existe un usuario con este email.')
        return value.lower()

    def validate(self, attrs):
        if attrs['password'] != attrs['password2']:
            raise serializers.ValidationError({'password2': 'Las contraseñas no coinciden.'})
        try:
            validate_password(attrs['password'])
        except DjangoValidationError as exc:
            raise serializers.ValidationError({'password': list(exc.messages)})
        return attrs

    def create(self, validated_data):
        validated_data.pop('password2')
        rol, _ = Rol.objects.get_or_create(nombre_rol='Usuario')
        return Usuario.objects.create_user(
            email=validated_data['email'],
            nombre=validated_data['nombre'],
            password=validated_data['password'],
            rol=rol,
        )


class PerfilSerializer(serializers.ModelSerializer):
    rol = RolSerializer(read_only=True)
    activo = serializers.BooleanField(source='is_active', read_only=True)

    class Meta:
        model = Usuario
        fields = ('id', 'nombre', 'email', 'rol', 'activo')
        read_only_fields = ('id', 'email', 'rol', 'activo')


class UsuarioAdminSerializer(serializers.ModelSerializer):
    rol = RolSerializer(read_only=True)
    activo = serializers.BooleanField(source='is_active', required=False)
    rol_id = serializers.PrimaryKeyRelatedField(
        source='rol',
        queryset=Rol.objects.all(),
        write_only=True,
        required=False,
    )

    class Meta:
        model = Usuario
        fields = ('id', 'nombre', 'email', 'rol', 'rol_id', 'activo')
        read_only_fields = ('id', 'email', 'nombre')


class ReservaSerializer(serializers.ModelSerializer):
    usuario_email = serializers.EmailField(source='usuario.email', read_only=True)
    sala_nombre = serializers.CharField(source='sala.nombre', read_only=True)

    class Meta:
        model = Reserva
        fields = (
            'id',
            'usuario',
            'usuario_email',
            'sala',
            'sala_nombre',
            'fecha',
            'hora_inicio',
            'hora_fin',
            'motivo',
        )
        read_only_fields = ('id',)
        extra_kwargs = {
            'usuario': {'required': False},
            'sala': {'required': False},
        }

    def validate(self, attrs):
        data = {}
        if self.instance is not None:
            data = {
                'usuario': self.instance.usuario,
                'sala': self.instance.sala,
                'fecha': self.instance.fecha,
                'hora_inicio': self.instance.hora_inicio,
                'hora_fin': self.instance.hora_fin,
                'motivo': self.instance.motivo,
            }
        data.update(attrs)

        request = self.context.get('request')
        if request and not request.user.es_administrador():
            data['usuario'] = request.user
        elif 'usuario' not in data or data['usuario'] is None:
            if request:
                data['usuario'] = request.user

        if data.get('sala') is None:
            sala = Sala.objects.first()
            if sala is None:
                raise serializers.ValidationError({'sala': 'No hay salas cargadas.'})
            data['sala'] = sala

        candidate = Reserva(
            usuario=data['usuario'],
            sala=data['sala'],
            fecha=data['fecha'],
            hora_inicio=data['hora_inicio'],
            hora_fin=data['hora_fin'],
            motivo=data.get('motivo', ''),
        )
        if self.instance is not None:
            candidate.pk = self.instance.pk

        try:
            candidate.clean()
        except DjangoValidationError as exc:
            if hasattr(exc, 'message_dict'):
                raise serializers.ValidationError(exc.message_dict)
            raise serializers.ValidationError(exc.messages)

        attrs['usuario'] = data['usuario']
        attrs['sala'] = data['sala']
        return attrs
