-- Ejecutar después de: python manage.py migrate
-- Carga roles y una sala. Los usuarios de prueba (admin y usuario) los crea la migración 0006_usuarios_prueba.

USE smartbooking_db;

INSERT INTO api_rol (nombre_rol)
SELECT 'Administrador' WHERE NOT EXISTS (
  SELECT 1 FROM api_rol WHERE nombre_rol = 'Administrador'
);

INSERT INTO api_rol (nombre_rol)
SELECT 'Usuario' WHERE NOT EXISTS (
  SELECT 1 FROM api_rol WHERE nombre_rol = 'Usuario'
);

INSERT INTO api_sala (nombre, descripcion)
SELECT 'Sala Norte', 'Sala de reuniones para cuatro personas'
WHERE NOT EXISTS (SELECT 1 FROM api_sala WHERE nombre = 'Sala Norte');
