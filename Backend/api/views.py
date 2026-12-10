import logging

from django.contrib.auth import authenticate
from django.db import transaction
from django.db.models import Count, Exists, OuterRef
from django.utils import timezone
from rest_framework import generics, status, viewsets
from rest_framework.decorators import action
from rest_framework.permissions import AllowAny, IsAuthenticated
from rest_framework.response import Response
from rest_framework.views import APIView
from rest_framework_simplejwt.token_blacklist.models import BlacklistedToken, OutstandingToken
from rest_framework_simplejwt.tokens import RefreshToken

from .models import Inscripcion, Mensaje, Reserva, Usuario
from .permissions import IsAdminRole, IsOwnerOrAdmin
from .serializers import (
    MensajeSerializer,
    PerfilSerializer,
    RegisterSerializer,
    ReservaSerializer,
    UsuarioAdminSerializer,
)

security_logger = logging.getLogger('security')


class RegisterView(APIView):
    permission_classes = [AllowAny]
    authentication_classes = []

    def post(self, request):
        serializer = RegisterSerializer(data=request.data)
        if not serializer.is_valid():
            return Response(serializer.errors, status=status.HTTP_400_BAD_REQUEST)
        serializer.save()
        return Response(status=status.HTTP_201_CREATED)


class LoginView(APIView):
    permission_classes = [AllowAny]
    authentication_classes = []

    def post(self, request):
        email = (request.data.get('email') or '').strip().lower()
        password = request.data.get('password') or ''

        user = authenticate(request, username=email, password=password)
        if user is None or not user.is_active:
            security_logger.warning(
                'login_fallido | user=%s | action=LOGIN | resource=/api/auth/login/ | result=401',
                email or 'empty',
            )
            return Response(
                {'detail': 'Credenciales incorrectas'},
                status=status.HTTP_401_UNAUTHORIZED,
            )

        refresh = RefreshToken.for_user(user)
        return Response(
            {
                'access': str(refresh.access_token),
                'refresh': str(refresh),
            },
            status=status.HTTP_200_OK,
        )


class LogoutView(APIView):
    permission_classes = [IsAuthenticated]

    def post(self, request):
        refresh = request.data.get('refresh')
        if not refresh:
            return Response(
                {'refresh': ['Este campo es obligatorio.']},
                status=status.HTTP_400_BAD_REQUEST,
            )
        try:
            token = RefreshToken(refresh)
            token.blacklist()
        except Exception:
            return Response(
                {'detail': 'Token de refresh inválido.'},
                status=status.HTTP_400_BAD_REQUEST,
            )
        return Response(status=status.HTTP_204_NO_CONTENT)


class PerfilView(generics.RetrieveUpdateAPIView):
    serializer_class = PerfilSerializer
    permission_classes = [IsAuthenticated]
    http_method_names = ['get', 'put', 'head', 'options']

    def get_object(self):
        return self.request.user


class ReservaViewSet(viewsets.ModelViewSet):
    serializer_class = ReservaSerializer

    def get_queryset(self):
        user = self.request.user
        yo = Inscripcion.objects.filter(reserva=OuterRef('pk'), usuario=user)
        return (
            Reserva.objects.select_related('usuario', 'usuario__rol', 'sala')
            .annotate(
                inscriptos_count=Count('inscripciones'),
                yo_inscripto=Exists(yo),
            )
        )

    def get_permissions(self):
        if self.action in ('update', 'partial_update', 'destroy'):
            return [IsAuthenticated(), IsOwnerOrAdmin()]
        return [IsAuthenticated()]

    def perform_create(self, serializer):
        reserva = serializer.save()
        Inscripcion.objects.get_or_create(reserva=reserva, usuario=reserva.usuario)

    @action(detail=True, methods=['post', 'delete'], url_path='inscribirse')
    def inscribirse(self, request, pk=None):
        reserva = self.get_object()
        if request.method == 'DELETE':
            if reserva.usuario_id == request.user.id:
                return Response(
                    {'detail': 'El organizador no puede bajarse.'},
                    status=status.HTTP_400_BAD_REQUEST,
                )
            Inscripcion.objects.filter(reserva=reserva, usuario=request.user).delete()
        else:
            if Inscripcion.objects.filter(reserva=reserva, usuario=request.user).exists():
                return Response(
                    {'detail': 'Ya estás inscripto.'},
                    status=status.HTTP_400_BAD_REQUEST,
                )
            ocupados = reserva.inscripciones.count()
            if ocupados >= reserva.cupo:
                return Response(
                    {'detail': 'No quedan lugares en esta reunión.'},
                    status=status.HTTP_400_BAD_REQUEST,
                )
            Inscripcion.objects.create(reserva=reserva, usuario=request.user)
        reserva = self.get_queryset().get(pk=reserva.pk)
        return Response(self.get_serializer(reserva).data)

    @action(detail=True, methods=['get', 'post'], url_path='mensajes')
    def mensajes(self, request, pk=None):
        reserva = self.get_object()
        if not Inscripcion.objects.filter(reserva=reserva, usuario=request.user).exists():
            return Response(
                {'detail': 'Solo los inscriptos pueden entrar a la sala.'},
                status=status.HTTP_403_FORBIDDEN,
            )
        if request.method == 'POST':
            texto = (request.data.get('texto') or '').strip()
            if not texto:
                return Response({'texto': ['Escribí un mensaje.']}, status=status.HTTP_400_BAD_REQUEST)
            if len(texto) > 500:
                return Response({'texto': ['El mensaje es demasiado largo.']}, status=status.HTTP_400_BAD_REQUEST)
            Mensaje.objects.create(reserva=reserva, usuario=request.user, texto=texto)
        presentes = list(
            reserva.inscripciones.select_related('usuario')
            .order_by('creada')
            .values_list('usuario__nombre', flat=True)
        )
        mensajes = reserva.mensajes.select_related('usuario').order_by('creado')
        return Response({
            'titulo': reserva.titulo,
            'presentes': presentes,
            'mensajes': MensajeSerializer(mensajes, many=True).data,
        })

    def perform_destroy(self, instance):
        security_logger.info(
            'reserva_eliminada | user=%s | action=DELETE | resource=reserva:%s | result=204',
            self.request.user.email,
            instance.id,
        )
        instance.delete()


class UsuarioViewSet(viewsets.GenericViewSet):
    serializer_class = UsuarioAdminSerializer
    permission_classes = [IsAuthenticated, IsAdminRole]
    queryset = Usuario.objects.select_related('rol').filter(deleted_at__isnull=True)
    http_method_names = ['get', 'patch', 'delete', 'head', 'options']

    def list(self, request):
        serializer = self.get_serializer(self.get_queryset(), many=True)
        return Response(serializer.data)

    def partial_update(self, request, pk=None):
        usuario = self.get_object()
        serializer = self.get_serializer(usuario, data=request.data, partial=True)
        serializer.is_valid(raise_exception=True)
        serializer.save()
        if request.data.get('password'):
            for outstanding in OutstandingToken.objects.filter(user=usuario):
                BlacklistedToken.objects.get_or_create(token=outstanding)
        security_logger.info(
            'admin_modificacion | user=%s | action=PATCH | resource=usuario:%s | result=200 | data=%s',
            request.user.email,
            usuario.id,
            {k: v for k, v in request.data.items() if k not in ('password',)},
        )
        return Response(serializer.data)

    def destroy(self, request, pk=None):
        with transaction.atomic():
            admins_activos = list(
                Usuario.objects.select_for_update()
                .filter(
                    rol__nombre_rol='Administrador',
                    is_active=True,
                    deleted_at__isnull=True,
                )
                .values_list('pk', flat=True)
            )
            usuario = self.get_object()
            if usuario.pk == request.user.pk:
                return Response(
                    {'detail': 'No podés eliminar tu propia cuenta.'},
                    status=status.HTTP_400_BAD_REQUEST,
                )
            if usuario.pk in admins_activos and len(admins_activos) <= 1:
                return Response(
                    {'detail': 'Tiene que quedar al menos un administrador activo.'},
                    status=status.HTTP_400_BAD_REQUEST,
                )
            usuario.is_active = False
            usuario.deleted_at = timezone.now()
            usuario.save(update_fields=['is_active', 'deleted_at'])
            for outstanding in OutstandingToken.objects.filter(user=usuario):
                BlacklistedToken.objects.get_or_create(token=outstanding)
        security_logger.info(
            'usuario_eliminado | user=%s | action=DELETE | resource=usuario:%s | result=204',
            request.user.email,
            usuario.id,
        )
        return Response(status=status.HTTP_204_NO_CONTENT)

