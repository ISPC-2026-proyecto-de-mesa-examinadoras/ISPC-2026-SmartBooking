import logging

from rest_framework.permissions import BasePermission

security_logger = logging.getLogger('security')


class IsAdminRole(BasePermission):
    """Solo rol Administrador (RN05)."""

    def has_permission(self, request, view):
        user = request.user
        if not user or not user.is_authenticated:
            return False
        ok = user.es_administrador()
        if not ok:
            security_logger.warning(
                'acceso_denegado | user=%s | action=%s | resource=%s | result=403',
                getattr(user, 'email', 'anon'),
                request.method,
                request.path,
            )
        return ok


class IsOwnerOrAdmin(BasePermission):
    """Dueño de la reserva o Administrador (RN04 / RN05)."""

    def has_object_permission(self, request, view, obj):
        user = request.user
        if user.es_administrador():
            return True
        owner_id = getattr(obj, 'usuario_id', None)
        ok = owner_id == user.id
        if not ok:
            security_logger.warning(
                'acceso_denegado | user=%s | action=%s | resource=%s | result=403',
                user.email,
                request.method,
                request.path,
            )
        return ok

