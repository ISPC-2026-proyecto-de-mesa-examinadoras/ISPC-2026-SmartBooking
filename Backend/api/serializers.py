from django.contrib.auth.password_validation import validate_password
from django.core.exceptions import ValidationError as DjangoValidationError
from rest_framework import serializers

from .models import Mensaje, Reserva, Rol, Sala, Usuario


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
    informacion = serializers.CharField(max_length=500, allow_blank=True, required=False)
    password_actual = serializers.CharField(
        write_only=True, required=False, allow_blank=True, allow_null=True,
    )
    password = serializers.CharField(
        write_only=True, required=False, allow_blank=True, allow_null=True,
    )

    class Meta:
        model = Usuario
        fields = (
            'id', 'nombre', 'email', 'informacion', 'rol', 'activo',
            'password_actual', 'password',
        )
        read_only_fields = ('id', 'rol', 'activo')

    def validate_email(self, value):
        value = value.lower()
        otros = Usuario.objects.filter(email__iexact=value)
        if self.instance is not None:
            otros = otros.exclude(pk=self.instance.pk)
        if otros.exists():
            raise serializers.ValidationError('Ya existe un usuario con este email.')
        return value

    def validate(self, attrs):
        instance = self.instance
        email = (attrs.get('email') or (instance.email if instance else '')).lower()
        password = attrs.get('password') or ''
        actual = attrs.get('password_actual') or ''
        email_cambia = instance is not None and email != instance.email.lower()
        if password or email_cambia:
            if not actual or not instance.check_password(actual):
                raise serializers.ValidationError(
                    {'password_actual': 'La contraseña actual no es correcta.'},
                )
        if password:
            try:
                validate_password(password, instance)
            except DjangoValidationError as exc:
                raise serializers.ValidationError({'password': list(exc.messages)})
        return attrs

    def update(self, instance, validated_data):
        validated_data.pop('password_actual', None)
        password = validated_data.pop('password', None) or ''
        user = super().update(instance, validated_data)
        if password:
            user.set_password(password)
            user.save(update_fields=['password'])
        return user


class UsuarioAdminSerializer(serializers.ModelSerializer):
    rol = RolSerializer(read_only=True)
    activo = serializers.BooleanField(source='is_active', required=False)
    informacion = serializers.CharField(max_length=500, allow_blank=True, required=False)
    password = serializers.CharField(
        write_only=True, required=False, allow_blank=True, allow_null=True,
    )
    rol_id = serializers.PrimaryKeyRelatedField(
        source='rol',
        queryset=Rol.objects.all(),
        write_only=True,
        required=False,
    )
    nombre_rol = serializers.CharField(write_only=True, required=False)

    class Meta:
        model = Usuario
        fields = (
            'id', 'nombre', 'email', 'informacion', 'rol', 'rol_id',
            'nombre_rol', 'activo', 'password',
        )
        read_only_fields = ('id',)

    def validate_email(self, value):
        value = value.lower()
        otros = Usuario.objects.filter(email__iexact=value)
        if self.instance is not None:
            otros = otros.exclude(pk=self.instance.pk)
        if otros.exists():
            raise serializers.ValidationError('Ya existe un usuario con este email.')
        return value

    def validate(self, attrs):
        password = attrs.get('password') or ''
        if password:
            try:
                validate_password(password, self.instance)
            except DjangoValidationError as exc:
                raise serializers.ValidationError({'password': list(exc.messages)})
        return attrs

    def update(self, instance, validated_data):
        nombre = validated_data.pop('nombre_rol', None)
        password = validated_data.pop('password', None) or ''
        if nombre:
            try:
                instance.rol = Rol.objects.get(nombre_rol=nombre)
            except Rol.DoesNotExist:
                raise serializers.ValidationError({'nombre_rol': 'Rol inexistente.'})
        user = super().update(instance, validated_data)
        if password:
            user.set_password(password)
            user.save(update_fields=['password'])
        return user


class MensajeSerializer(serializers.ModelSerializer):
    autor = serializers.CharField(source='usuario.nombre', read_only=True)

    class Meta:
        model = Mensaje
        fields = ('id', 'autor', 'texto', 'creado')


class ReservaSerializer(serializers.ModelSerializer):
    usuario_email = serializers.EmailField(source='usuario.email', read_only=True)
    usuario_nombre = serializers.CharField(source='usuario.nombre', read_only=True)
    usuario_rol = serializers.CharField(source='usuario.rol.nombre_rol', read_only=True)
    sala_nombre = serializers.CharField(source='sala.nombre', read_only=True)
    inscriptos = serializers.SerializerMethodField()
    inscripto = serializers.SerializerMethodField()
    es_organizador = serializers.SerializerMethodField()

    class Meta:
        model = Reserva
        fields = (
            'id',
            'usuario',
            'usuario_email',
            'usuario_nombre',
            'usuario_rol',
            'sala',
            'sala_nombre',
            'fecha',
            'hora_inicio',
            'hora_fin',
            'motivo',
            'titulo',
            'nombre_contacto',
            'telefono',
            'cupo',
            'inscriptos',
            'inscripto',
            'es_organizador',
        )
        read_only_fields = ('id', 'cupo')
        extra_kwargs = {
            'usuario': {'required': False},
            'sala': {'required': False},
            'titulo': {'required': True},
            'nombre_contacto': {'required': True},
            'telefono': {'required': True},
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
                'titulo': self.instance.titulo,
                'nombre_contacto': self.instance.nombre_contacto,
                'telefono': self.instance.telefono,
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
            titulo=data.get('titulo') or 'Reunión',
            nombre_contacto=data.get('nombre_contacto') or '',
            telefono=data.get('telefono') or '',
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
        attrs['titulo'] = data.get('titulo') or 'Reunión'
        attrs['nombre_contacto'] = data.get('nombre_contacto') or ''
        attrs['telefono'] = data.get('telefono') or ''
        return attrs

    def get_inscriptos(self, obj):
        annotated = getattr(obj, 'inscriptos_count', None)
        if annotated is not None:
            return annotated
        return obj.inscripciones.count()

    def get_inscripto(self, obj):
        annotated = getattr(obj, 'yo_inscripto', None)
        if annotated is not None:
            return bool(annotated)
        request = self.context.get('request')
        if request is None or not request.user.is_authenticated:
            return False
        return obj.inscripciones.filter(usuario=request.user).exists()

    def get_es_organizador(self, obj):
        request = self.context.get('request')
        if request is None or not request.user.is_authenticated:
            return False
        return obj.usuario_id == request.user.id
