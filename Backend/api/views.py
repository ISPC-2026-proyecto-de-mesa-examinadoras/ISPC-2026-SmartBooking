import logging

from django.contrib.auth import authenticate
from rest_framework import generics, status, viewsets
from rest_framework.permissions import AllowAny, IsAuthenticated
from rest_framework.response import Response
from rest_framework.views import APIView
from rest_framework_simplejwt.tokens import RefreshToken

from .models import Reserva, Usuario
from .permissions import IsAdminRole, IsOwnerOrAdmin
from .serializers import (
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
        qs = Reserva.objects.select_related('usuario', 'sala')
        if user.es_administrador():
            return qs
        return qs.filter(usuario=user)

    def get_permissions(self):
        if self.action in ('list', 'create'):
            return [IsAuthenticated()]
        return [IsAuthenticated(), IsOwnerOrAdmin()]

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
    queryset = Usuario.objects.select_related('rol').all()
    http_method_names = ['get', 'patch', 'head', 'options']

    def list(self, request):
        serializer = self.get_serializer(self.get_queryset(), many=True)
        return Response(serializer.data)

    def partial_update(self, request, pk=None):
        usuario = self.get_object()
        serializer = self.get_serializer(usuario, data=request.data, partial=True)
        serializer.is_valid(raise_exception=True)
        serializer.save()
        security_logger.info(
            'admin_modificacion | user=%s | action=PATCH | resource=usuario:%s | result=200 | data=%s',
            request.user.email,
            usuario.id,
            {k: v for k, v in request.data.items() if k not in ('password',)},
        )
        return Response(serializer.data)

