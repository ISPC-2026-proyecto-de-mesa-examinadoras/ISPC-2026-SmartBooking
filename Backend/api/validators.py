import re

from django.core.exceptions import ValidationError


class StrongPasswordValidator:
    """Misma regla que la app: 8+, letra, número y carácter especial."""

    def validate(self, password, user=None):
        if password is None or len(password) < 8:
            raise ValidationError(
                'La contraseña debe tener al menos 8 caracteres.',
                code='password_too_short',
            )
        if not re.search(r'[A-Za-z]', password):
            raise ValidationError(
                'La contraseña debe incluir al menos una letra.',
                code='password_no_letter',
            )
        if not re.search(r'\d', password):
            raise ValidationError(
                'La contraseña debe incluir al menos un número.',
                code='password_no_digit',
            )
        if not re.search(r'[^A-Za-z0-9]', password):
            raise ValidationError(
                'La contraseña debe incluir al menos un carácter especial.',
                code='password_no_special',
            )

    def get_help_text(self):
        return (
            'La contraseña debe tener más de 8 caracteres, letras, números '
            'y al menos un carácter especial.'
        )
