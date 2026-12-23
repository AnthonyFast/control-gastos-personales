-- =====================================================================
--  Sistema web de control de gastos personales
--  02. DATOS INICIALES — roles, tipos y categorías predeterminadas
-- ---------------------------------------------------------------------
--  Ejecutar una sola vez, después de 01_esquema.sql.
--  El administrador lo crea el backend al arrancar, con BCrypt (DA-02).
-- =====================================================================
SET client_encoding = 'UTF8';

INSERT INTO rol (nombre) VALUES ('USUARIO'), ('ADMINISTRADOR');
INSERT INTO tipo_categoria (nombre) VALUES ('INGRESO'), ('GASTO');

INSERT INTO categoria (nombre, id_tipo, color, icono, predeterminada)
SELECT v.nombre, t.id_tipo, v.color, v.icono, TRUE
  FROM (VALUES
        ( 1, 'Sueldo',            'INGRESO', '#2E7D32', 'payments'),
        ( 2, 'Mesada',            'INGRESO', '#388E3C', 'savings'),
        ( 3, 'Ventas',            'INGRESO', '#43A047', 'storefront'),
        ( 4, 'Otros ingresos',    'INGRESO', '#66BB6A', 'add_card'),
        ( 5, 'Alimentación',      'GASTO',   '#E65100', 'restaurant'),
        ( 6, 'Transporte',        'GASTO',   '#1565C0', 'directions_bus'),
        ( 7, 'Vivienda',          'GASTO',   '#6A1B9A', 'home'),
        ( 8, 'Servicios básicos', 'GASTO',   '#00838F', 'bolt'),
        ( 9, 'Educación',         'GASTO',   '#283593', 'school'),
        (10, 'Salud',             'GASTO',   '#C62828', 'medical_services'),
        (11, 'Entretenimiento',   'GASTO',   '#AD1457', 'sports_esports'),
        (12, 'Otros gastos',      'GASTO',   '#546E7A', 'more_horiz')
       ) AS v(n, nombre, tipo, color, icono)
  JOIN tipo_categoria t ON t.nombre = v.tipo
 ORDER BY v.n;
