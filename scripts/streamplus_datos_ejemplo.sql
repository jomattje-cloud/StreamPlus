-- OPCIONAL: datos de ejemplo para ver los cuatro colores de estado.
-- Ejecutar DESPUÉS de streamplus_mysql.sql.
USE stream_plus;

INSERT INTO cliente (rut, nombre_completo, correo, telefono) VALUES
    ('12345678-5', 'Camila Rojas',   'camila.rojas@mail.com',  '912345678'),
    ('9876543-2',  'Diego Muñoz',    'diego.munoz@mail.com',   '987654321');

INSERT INTO suscripcion (id_cliente, id_tipo, id_estado, codigo, nombre_usuario, correo,
                         fecha_contratacion, fecha_vencimiento, plan_contratado,
                         cantidad_usuarios, acceso_music, pantallas, calidad) VALUES
    (1, 1, 2, 'SUS12345', 'Camila Rojas', 'camila.rojas@mail.com', '2026-11-01', '2026-12-01', 'ESTUDIANTE', 1, TRUE,  NULL, NULL),
    (1, 2, 1, 'SUS23456', 'Camila Rojas', 'camila.rojas@mail.com', '2026-11-20', '2026-12-20', 'ESTANDAR',   NULL, NULL, 2, 'HD'),
    (2, 2, 3, 'SUS34567', 'Diego Muñoz',  'diego.munoz@mail.com',  '2026-10-01', '2026-11-01', 'PREMIUM',    NULL, NULL, 4, '4K'),
    (2, 1, 4, 'SUS45678', 'Diego Muñoz',  'diego.munoz@mail.com',  '2026-09-15', '2026-10-15', 'FAMILIAR',   4, FALSE, NULL, NULL);
