-- =====================================================================
--  Sistema web de control de gastos personales
--  DATOS DE PRUEBA — PostgreSQL (ejecutar en gastos_db DESPUÉS del DDL)
-- ---------------------------------------------------------------------
--  Contraseña de todas las cuentas de prueba: Prueba123*
--  (guardada como hash BCrypt $2a$10, compatible con Spring Security)
--  El script se puede volver a ejecutar: borra los datos de prueba
--  anteriores y conserva los catálogos y las categorías predeterminadas.
-- =====================================================================
SET client_encoding = 'UTF8';
SET TIME ZONE 'America/Guayaquil';

BEGIN;

-- 0. Limpieza de datos de prueba anteriores
TRUNCATE alerta, presupuesto, gasto, ingreso RESTART IDENTITY;
DELETE FROM categoria WHERE NOT predeterminada;
DELETE FROM usuario;
ALTER TABLE usuario   ALTER COLUMN id_usuario   RESTART WITH 1;
ALTER TABLE categoria ALTER COLUMN id_categoria RESTART WITH 13;

-- 1. Usuarios (1 administrador, 5 usuarios: uno desactivado y uno bloqueado)
INSERT INTO usuario (nombre, correo, contrasena_hash, id_rol, activo, intentos_fallidos, bloqueado_hasta, fecha_registro)
SELECT v.nombre, v.correo, v.hash, r.id_rol, v.activo, v.intentos, v.bloqueado::timestamp, v.registro::timestamp
  FROM (VALUES
        (1, 'Administrador del Sistema', 'admin@gastos.com', '$2a$10$YgznmHxSkr2TKDjsqcXecO8TmqaUXYzgh4Yttgozj.S20mL6XhGXq', 'ADMINISTRADOR', TRUE, 0, NULL, '2026-09-01 08:00:00'),
        (2, 'María Fernanda León', 'maria.leon@ejemplo.com', '$2a$10$5PiKLGuS18vk3Up6DjdOiODMTn3vo86BMRsGvZzh6WaSzJOUHa39q', 'USUARIO', TRUE, 0, NULL, '2026-09-15 10:20:00'),
        (3, 'Carlos Andrés Mora', 'carlos.mora@ejemplo.com', '$2a$10$vxKbv/hDQipzi2lADLAbE.gZSgppjw3UVtg7iJwG57nOBENHpqkVG', 'USUARIO', TRUE, 0, NULL, '2026-09-20 18:45:00'),
        (4, 'Lucía Valeria Paredes', 'lucia.paredes@ejemplo.com', '$2a$10$axfyUMZvGAql8CxyZC8OQObTcyckDyoWf.gOko2xUwE4UHIvJjljW', 'USUARIO', TRUE, 2, NULL, '2026-10-02 21:10:00'),
        (5, 'Diego Sánchez Vera', 'diego.sanchez@ejemplo.com', '$2a$10$goHc7srCl.wKG14nnmIRWucFFP7PbRceDQiSz8GO6b0SSlwGqrWVq', 'USUARIO', FALSE, 0, NULL, '2026-10-10 09:30:00'),
        (6, 'Andrea Cedeño Ruiz', 'andrea.cedeno@ejemplo.com', '$2a$10$MPj60HlX8Jz42ORO7YjGk.IMKYjiH9VLFw6j.Jy3xqKlhOSQaNvf.', 'USUARIO', TRUE, 5, '2026-12-22 23:59:00', '2026-11-05 14:00:00')
       ) AS v(n, nombre, correo, hash, rol, activo, intentos, bloqueado, registro)
  JOIN rol r ON r.nombre = v.rol
 ORDER BY v.n;

-- 2. Categorías propias de los usuarios
INSERT INTO categoria (nombre, id_tipo, color, icono, predeterminada, id_usuario)
SELECT v.nombre, t.id_tipo, v.color, v.icono, FALSE, u.id_usuario
  FROM (VALUES
        (1, 'maria.leon@ejemplo.com', 'Gimnasio', 'GASTO', '#00897B', 'fitness_center'),
        (2, 'maria.leon@ejemplo.com', 'Freelance', 'INGRESO', '#7CB342', 'laptop'),
        (3, 'carlos.mora@ejemplo.com', 'Mascotas', 'GASTO', '#8D6E63', 'pets'),
        (4, 'carlos.mora@ejemplo.com', 'Transporte escolar', 'GASTO', '#5C6BC0', 'airport_shuttle'),
        (5, 'lucia.paredes@ejemplo.com', 'Suscripciones', 'GASTO', '#D81B60', 'subscriptions'),
        (6, 'lucia.paredes@ejemplo.com', 'Clases particulares', 'INGRESO', '#9CCC65', 'school')
       ) AS v(n, correo, nombre, tipo, color, icono)
  JOIN usuario u ON u.correo = v.correo
  JOIN tipo_categoria t ON t.nombre = v.tipo
 ORDER BY v.n;

-- 3. Ingresos (octubre a diciembre de 2026) — 21 registros
INSERT INTO ingreso (monto, fecha, descripcion, id_usuario, id_categoria)
SELECT v.monto, v.fecha::date, v.descripcion, u.id_usuario, c.id_categoria
  FROM (VALUES
        (1, 'carlos.mora@ejemplo.com', 'Sueldo', 1100.00, '2026-10-01', 'Sueldo mensual'),
        (2, 'diego.sanchez@ejemplo.com', 'Sueldo', 600.00, '2026-10-01', 'Sueldo mensual'),
        (3, 'maria.leon@ejemplo.com', 'Sueldo', 850.00, '2026-10-01', 'Sueldo mensual'),
        (4, 'lucia.paredes@ejemplo.com', 'Mesada', 200.00, '2026-10-02', 'Mesada de mis padres'),
        (5, 'carlos.mora@ejemplo.com', 'Ventas', 60.00, '2026-10-12', 'Venta de artículos usados'),
        (6, 'maria.leon@ejemplo.com', 'Freelance', 180.00, '2026-10-15', 'Diseño de logotipo'),
        (7, 'lucia.paredes@ejemplo.com', 'Clases particulares', 40.00, '2026-10-18', 'Clases de matemáticas'),
        (8, 'carlos.mora@ejemplo.com', 'Sueldo', 1100.00, '2026-11-01', 'Sueldo mensual'),
        (9, 'diego.sanchez@ejemplo.com', 'Sueldo', 600.00, '2026-11-01', 'Sueldo mensual'),
        (10, 'maria.leon@ejemplo.com', 'Sueldo', 850.00, '2026-11-01', 'Sueldo mensual'),
        (11, 'lucia.paredes@ejemplo.com', 'Mesada', 200.00, '2026-11-02', 'Mesada de mis padres'),
        (12, 'carlos.mora@ejemplo.com', 'Ventas', 75.00, '2026-11-12', 'Venta de artículos usados'),
        (13, 'maria.leon@ejemplo.com', 'Freelance', 180.00, '2026-11-15', 'Diseño de logotipo'),
        (14, 'lucia.paredes@ejemplo.com', 'Clases particulares', 40.00, '2026-11-18', 'Clases de matemáticas'),
        (15, 'carlos.mora@ejemplo.com', 'Sueldo', 1100.00, '2026-12-01', 'Sueldo mensual'),
        (16, 'maria.leon@ejemplo.com', 'Sueldo', 850.00, '2026-12-01', 'Sueldo mensual'),
        (17, 'andrea.cedeno@ejemplo.com', 'Mesada', 150.00, '2026-12-02', 'Mesada'),
        (18, 'lucia.paredes@ejemplo.com', 'Mesada', 200.00, '2026-12-02', 'Mesada de mis padres'),
        (19, 'carlos.mora@ejemplo.com', 'Ventas', 60.00, '2026-12-12', 'Venta de artículos usados'),
        (20, 'maria.leon@ejemplo.com', 'Freelance', 120.00, '2026-12-15', 'Diseño de logotipo'),
        (21, 'lucia.paredes@ejemplo.com', 'Clases particulares', 70.00, '2026-12-18', 'Clases de matemáticas')
       ) AS v(n, correo, categoria, monto, fecha, descripcion)
  JOIN usuario u        ON u.correo = v.correo
  JOIN tipo_categoria t ON t.nombre = 'INGRESO'
  JOIN categoria c      ON c.nombre = v.categoria AND c.id_tipo = t.id_tipo
                       AND (c.predeterminada OR c.id_usuario = u.id_usuario)
 ORDER BY v.n;

-- 4. Gastos (octubre a diciembre de 2026) — 158 registros
INSERT INTO gasto (monto, fecha, descripcion, id_usuario, id_categoria)
SELECT v.monto, v.fecha::date, v.descripcion, u.id_usuario, c.id_categoria
  FROM (VALUES
        (1, 'lucia.paredes@ejemplo.com', 'Suscripciones', 8.82, '2026-10-01', 'Netflix'),
        (2, 'maria.leon@ejemplo.com', 'Gimnasio', 30.00, '2026-10-02', 'Mensualidad gimnasio'),
        (3, 'carlos.mora@ejemplo.com', 'Alimentación', 40.66, '2026-10-03', 'Supermercado'),
        (4, 'carlos.mora@ejemplo.com', 'Transporte escolar', 45.00, '2026-10-03', 'Recorrido escolar'),
        (5, 'diego.sanchez@ejemplo.com', 'Transporte', 2.46, '2026-10-03', 'Bus'),
        (6, 'maria.leon@ejemplo.com', 'Alimentación', 13.90, '2026-10-03', 'Supermercado'),
        (7, 'maria.leon@ejemplo.com', 'Servicios básicos', 23.28, '2026-10-03', 'Internet'),
        (8, 'diego.sanchez@ejemplo.com', 'Transporte', 2.86, '2026-10-04', 'Bus'),
        (9, 'maria.leon@ejemplo.com', 'Alimentación', 26.27, '2026-10-04', 'Supermercado'),
        (10, 'maria.leon@ejemplo.com', 'Transporte', 2.30, '2026-10-04', 'Taxi'),
        (11, 'diego.sanchez@ejemplo.com', 'Alimentación', 27.48, '2026-10-05', 'Supermercado'),
        (12, 'lucia.paredes@ejemplo.com', 'Alimentación', 3.59, '2026-10-05', 'Almuerzo universidad'),
        (13, 'maria.leon@ejemplo.com', 'Transporte', 4.01, '2026-10-05', 'Bus'),
        (14, 'lucia.paredes@ejemplo.com', 'Transporte', 3.27, '2026-10-06', 'Taxi'),
        (15, 'carlos.mora@ejemplo.com', 'Servicios básicos', 28.11, '2026-10-07', 'Celular'),
        (16, 'carlos.mora@ejemplo.com', 'Servicios básicos', 31.44, '2026-10-08', 'Internet'),
        (17, 'diego.sanchez@ejemplo.com', 'Transporte', 1.12, '2026-10-08', 'Bus'),
        (18, 'maria.leon@ejemplo.com', 'Alimentación', 20.13, '2026-10-08', 'Mercado'),
        (19, 'lucia.paredes@ejemplo.com', 'Educación', 9.83, '2026-10-10', 'Libro'),
        (20, 'carlos.mora@ejemplo.com', 'Alimentación', 21.29, '2026-10-12', 'Restaurante'),
        (21, 'maria.leon@ejemplo.com', 'Vivienda', 250.00, '2026-10-12', 'Arriendo'),
        (22, 'carlos.mora@ejemplo.com', 'Alimentación', 23.34, '2026-10-13', 'Panadería'),
        (23, 'carlos.mora@ejemplo.com', 'Servicios básicos', 20.35, '2026-10-13', 'Agua potable'),
        (24, 'lucia.paredes@ejemplo.com', 'Alimentación', 4.17, '2026-10-13', 'Almuerzo universidad'),
        (25, 'carlos.mora@ejemplo.com', 'Mascotas', 18.83, '2026-10-15', 'Comida para perro'),
        (26, 'lucia.paredes@ejemplo.com', 'Alimentación', 4.96, '2026-10-17', 'Almuerzo universidad'),
        (27, 'lucia.paredes@ejemplo.com', 'Suscripciones', 8.05, '2026-10-17', 'Spotify'),
        (28, 'carlos.mora@ejemplo.com', 'Mascotas', 25.12, '2026-10-18', 'Comida para perro'),
        (29, 'diego.sanchez@ejemplo.com', 'Alimentación', 39.07, '2026-10-18', 'Supermercado'),
        (30, 'lucia.paredes@ejemplo.com', 'Transporte', 3.51, '2026-10-18', 'Bus'),
        (31, 'maria.leon@ejemplo.com', 'Alimentación', 13.37, '2026-10-18', 'Cafetería'),
        (32, 'maria.leon@ejemplo.com', 'Servicios básicos', 16.87, '2026-10-18', 'Agua potable'),
        (33, 'maria.leon@ejemplo.com', 'Alimentación', 19.39, '2026-10-19', 'Supermercado'),
        (34, 'maria.leon@ejemplo.com', 'Entretenimiento', 12.88, '2026-10-19', 'Cine'),
        (35, 'diego.sanchez@ejemplo.com', 'Alimentación', 26.48, '2026-10-20', 'Supermercado'),
        (36, 'lucia.paredes@ejemplo.com', 'Transporte', 0.72, '2026-10-20', 'Taxi'),
        (37, 'lucia.paredes@ejemplo.com', 'Transporte', 3.99, '2026-10-20', 'Taxi'),
        (38, 'maria.leon@ejemplo.com', 'Entretenimiento', 23.28, '2026-10-20', 'Salida con amigos'),
        (39, 'carlos.mora@ejemplo.com', 'Salud', 19.73, '2026-10-22', 'Farmacia'),
        (40, 'lucia.paredes@ejemplo.com', 'Transporte', 3.02, '2026-10-22', 'Taxi'),
        (41, 'carlos.mora@ejemplo.com', 'Alimentación', 43.10, '2026-10-23', 'Panadería'),
        (42, 'maria.leon@ejemplo.com', 'Transporte', 6.92, '2026-10-23', 'Bus'),
        (43, 'lucia.paredes@ejemplo.com', 'Alimentación', 5.37, '2026-10-24', 'Snacks'),
        (44, 'lucia.paredes@ejemplo.com', 'Alimentación', 5.51, '2026-10-24', 'Cafetería'),
        (45, 'lucia.paredes@ejemplo.com', 'Educación', 13.54, '2026-10-25', 'Copias'),
        (46, 'maria.leon@ejemplo.com', 'Transporte', 13.17, '2026-10-26', 'Taxi'),
        (47, 'maria.leon@ejemplo.com', 'Servicios básicos', 15.65, '2026-10-26', 'Agua potable'),
        (48, 'carlos.mora@ejemplo.com', 'Alimentación', 25.94, '2026-10-27', 'Restaurante'),
        (49, 'lucia.paredes@ejemplo.com', 'Alimentación', 2.66, '2026-10-28', 'Cafetería'),
        (50, 'lucia.paredes@ejemplo.com', 'Entretenimiento', 14.38, '2026-10-28', 'Cine'),
        (51, 'carlos.mora@ejemplo.com', 'Educación', 74.87, '2026-10-29', 'Pensión colegio'),
        (52, 'carlos.mora@ejemplo.com', 'Servicios básicos', 33.86, '2026-10-30', 'Internet'),
        (53, 'diego.sanchez@ejemplo.com', 'Transporte', 1.92, '2026-11-01', 'Bus'),
        (54, 'carlos.mora@ejemplo.com', 'Alimentación', 35.20, '2026-11-02', 'Panadería'),
        (55, 'carlos.mora@ejemplo.com', 'Servicios básicos', 28.04, '2026-11-02', 'Luz eléctrica'),
        (56, 'lucia.paredes@ejemplo.com', 'Transporte', 0.68, '2026-11-02', 'Taxi'),
        (57, 'lucia.paredes@ejemplo.com', 'Transporte', 3.86, '2026-11-02', 'Bus'),
        (58, 'carlos.mora@ejemplo.com', 'Servicios básicos', 33.53, '2026-11-03', 'Agua potable'),
        (59, 'diego.sanchez@ejemplo.com', 'Transporte', 2.08, '2026-11-03', 'Bus'),
        (60, 'maria.leon@ejemplo.com', 'Vivienda', 250.00, '2026-11-03', 'Arriendo'),
        (61, 'carlos.mora@ejemplo.com', 'Alimentación', 34.77, '2026-11-04', 'Restaurante'),
        (62, 'carlos.mora@ejemplo.com', 'Alimentación', 16.82, '2026-11-04', 'Panadería'),
        (63, 'lucia.paredes@ejemplo.com', 'Educación', 18.95, '2026-11-04', 'Materiales'),
        (64, 'maria.leon@ejemplo.com', 'Transporte', 4.47, '2026-11-04', 'Taxi'),
        (65, 'carlos.mora@ejemplo.com', 'Mascotas', 19.59, '2026-11-05', 'Veterinario'),
        (66, 'diego.sanchez@ejemplo.com', 'Transporte', 2.87, '2026-11-05', 'Bus'),
        (67, 'maria.leon@ejemplo.com', 'Alimentación', 25.81, '2026-11-05', 'Almuerzo'),
        (68, 'carlos.mora@ejemplo.com', 'Servicios básicos', 23.13, '2026-11-06', 'Celular'),
        (69, 'lucia.paredes@ejemplo.com', 'Alimentación', 4.27, '2026-11-06', 'Snacks'),
        (70, 'carlos.mora@ejemplo.com', 'Educación', 71.88, '2026-11-07', 'Útiles escolares'),
        (71, 'lucia.paredes@ejemplo.com', 'Alimentación', 7.81, '2026-11-07', 'Cafetería'),
        (72, 'maria.leon@ejemplo.com', 'Alimentación', 33.08, '2026-11-07', 'Almuerzo'),
        (73, 'maria.leon@ejemplo.com', 'Entretenimiento', 18.09, '2026-11-07', 'Concierto'),
        (74, 'carlos.mora@ejemplo.com', 'Mascotas', 15.45, '2026-11-08', 'Veterinario'),
        (75, 'diego.sanchez@ejemplo.com', 'Alimentación', 25.31, '2026-11-08', 'Supermercado'),
        (76, 'lucia.paredes@ejemplo.com', 'Suscripciones', 7.32, '2026-11-08', 'Spotify'),
        (77, 'maria.leon@ejemplo.com', 'Transporte', 9.24, '2026-11-08', 'Taxi'),
        (78, 'maria.leon@ejemplo.com', 'Servicios básicos', 16.01, '2026-11-08', 'Luz eléctrica'),
        (79, 'maria.leon@ejemplo.com', 'Servicios básicos', 19.18, '2026-11-08', 'Agua potable'),
        (80, 'lucia.paredes@ejemplo.com', 'Alimentación', 7.56, '2026-11-09', 'Snacks'),
        (81, 'maria.leon@ejemplo.com', 'Alimentación', 22.25, '2026-11-09', 'Cafetería'),
        (82, 'lucia.paredes@ejemplo.com', 'Alimentación', 4.54, '2026-11-10', 'Cafetería'),
        (83, 'carlos.mora@ejemplo.com', 'Transporte escolar', 45.00, '2026-11-11', 'Recorrido escolar'),
        (84, 'diego.sanchez@ejemplo.com', 'Alimentación', 38.58, '2026-11-11', 'Supermercado'),
        (85, 'maria.leon@ejemplo.com', 'Transporte', 1.29, '2026-11-11', 'Gasolina'),
        (86, 'carlos.mora@ejemplo.com', 'Alimentación', 27.33, '2026-11-14', 'Panadería'),
        (87, 'carlos.mora@ejemplo.com', 'Salud', 17.49, '2026-11-15', 'Farmacia'),
        (88, 'carlos.mora@ejemplo.com', 'Servicios básicos', 31.16, '2026-11-15', 'Luz eléctrica'),
        (89, 'maria.leon@ejemplo.com', 'Transporte', 13.59, '2026-11-15', 'Bus'),
        (90, 'lucia.paredes@ejemplo.com', 'Alimentación', 2.93, '2026-11-16', 'Snacks'),
        (91, 'maria.leon@ejemplo.com', 'Gimnasio', 30.00, '2026-11-16', 'Mensualidad gimnasio'),
        (92, 'lucia.paredes@ejemplo.com', 'Transporte', 3.72, '2026-11-17', 'Bus'),
        (93, 'lucia.paredes@ejemplo.com', 'Suscripciones', 5.33, '2026-11-20', 'Netflix'),
        (94, 'diego.sanchez@ejemplo.com', 'Alimentación', 32.91, '2026-11-22', 'Supermercado'),
        (95, 'lucia.paredes@ejemplo.com', 'Educación', 17.51, '2026-11-22', 'Libro'),
        (96, 'maria.leon@ejemplo.com', 'Alimentación', 16.42, '2026-11-23', 'Mercado'),
        (97, 'lucia.paredes@ejemplo.com', 'Transporte', 2.40, '2026-11-24', 'Taxi'),
        (98, 'maria.leon@ejemplo.com', 'Alimentación', 22.38, '2026-11-25', 'Almuerzo'),
        (99, 'carlos.mora@ejemplo.com', 'Alimentación', 27.21, '2026-11-26', 'Supermercado'),
        (100, 'lucia.paredes@ejemplo.com', 'Alimentación', 5.33, '2026-11-26', 'Cafetería'),
        (101, 'lucia.paredes@ejemplo.com', 'Transporte', 1.15, '2026-11-28', 'Bus'),
        (102, 'maria.leon@ejemplo.com', 'Servicios básicos', 19.96, '2026-11-28', 'Internet'),
        (103, 'lucia.paredes@ejemplo.com', 'Entretenimiento', 8.91, '2026-11-30', 'Videojuego'),
        (104, 'maria.leon@ejemplo.com', 'Entretenimiento', 23.24, '2026-11-30', 'Concierto'),
        (105, 'lucia.paredes@ejemplo.com', 'Transporte', 2.32, '2026-12-01', 'Bus'),
        (106, 'carlos.mora@ejemplo.com', 'Alimentación', 41.97, '2026-12-02', 'Supermercado'),
        (107, 'lucia.paredes@ejemplo.com', 'Alimentación', 2.65, '2026-12-02', 'Snacks'),
        (108, 'maria.leon@ejemplo.com', 'Servicios básicos', 15.05, '2026-12-02', 'Luz eléctrica'),
        (109, 'maria.leon@ejemplo.com', 'Vivienda', 250.00, '2026-12-03', 'Arriendo'),
        (110, 'lucia.paredes@ejemplo.com', 'Transporte', 1.85, '2026-12-04', 'Bus'),
        (111, 'maria.leon@ejemplo.com', 'Entretenimiento', 18.18, '2026-12-05', 'Salida con amigos'),
        (112, 'maria.leon@ejemplo.com', 'Gimnasio', 30.00, '2026-12-05', 'Mensualidad gimnasio'),
        (113, 'carlos.mora@ejemplo.com', 'Alimentación', 44.29, '2026-12-06', 'Supermercado'),
        (114, 'maria.leon@ejemplo.com', 'Transporte', 10.62, '2026-12-07', 'Bus'),
        (115, 'carlos.mora@ejemplo.com', 'Servicios básicos', 18.99, '2026-12-08', 'Celular'),
        (116, 'carlos.mora@ejemplo.com', 'Servicios básicos', 15.47, '2026-12-08', 'Agua potable'),
        (117, 'maria.leon@ejemplo.com', 'Alimentación', 17.98, '2026-12-08', 'Almuerzo'),
        (118, 'carlos.mora@ejemplo.com', 'Mascotas', 14.87, '2026-12-09', 'Comida para perro'),
        (119, 'carlos.mora@ejemplo.com', 'Educación', 41.07, '2026-12-09', 'Pensión colegio'),
        (120, 'lucia.paredes@ejemplo.com', 'Alimentación', 3.07, '2026-12-09', 'Snacks'),
        (121, 'lucia.paredes@ejemplo.com', 'Transporte', 0.66, '2026-12-09', 'Taxi'),
        (122, 'maria.leon@ejemplo.com', 'Alimentación', 11.12, '2026-12-09', 'Supermercado'),
        (123, 'andrea.cedeno@ejemplo.com', 'Alimentación', 3.63, '2026-12-10', 'Almuerzo'),
        (124, 'lucia.paredes@ejemplo.com', 'Educación', 11.13, '2026-12-10', 'Materiales'),
        (125, 'lucia.paredes@ejemplo.com', 'Suscripciones', 7.22, '2026-12-10', 'Spotify'),
        (126, 'lucia.paredes@ejemplo.com', 'Alimentación', 7.64, '2026-12-11', 'Almuerzo universidad'),
        (127, 'carlos.mora@ejemplo.com', 'Alimentación', 38.40, '2026-12-12', 'Restaurante'),
        (128, 'carlos.mora@ejemplo.com', 'Servicios básicos', 21.10, '2026-12-12', 'Agua potable'),
        (129, 'lucia.paredes@ejemplo.com', 'Alimentación', 6.37, '2026-12-12', 'Snacks'),
        (130, 'lucia.paredes@ejemplo.com', 'Transporte', 2.01, '2026-12-12', 'Taxi'),
        (131, 'carlos.mora@ejemplo.com', 'Salud', 36.17, '2026-12-13', 'Consulta médica'),
        (132, 'carlos.mora@ejemplo.com', 'Servicios básicos', 21.57, '2026-12-13', 'Luz eléctrica'),
        (133, 'carlos.mora@ejemplo.com', 'Transporte escolar', 45.00, '2026-12-14', 'Recorrido escolar'),
        (134, 'carlos.mora@ejemplo.com', 'Mascotas', 26.44, '2026-12-14', 'Comida para perro'),
        (135, 'lucia.paredes@ejemplo.com', 'Alimentación', 5.64, '2026-12-14', 'Cafetería'),
        (136, 'lucia.paredes@ejemplo.com', 'Educación', 7.87, '2026-12-14', 'Materiales'),
        (137, 'lucia.paredes@ejemplo.com', 'Suscripciones', 7.66, '2026-12-14', 'Netflix'),
        (138, 'andrea.cedeno@ejemplo.com', 'Alimentación', 4.33, '2026-12-15', 'Almuerzo'),
        (139, 'maria.leon@ejemplo.com', 'Alimentación', 30.51, '2026-12-15', 'Mercado'),
        (140, 'maria.leon@ejemplo.com', 'Servicios básicos', 23.28, '2026-12-15', 'Agua potable'),
        (141, 'andrea.cedeno@ejemplo.com', 'Transporte', 0.74, '2026-12-17', 'Bus'),
        (142, 'maria.leon@ejemplo.com', 'Transporte', 7.84, '2026-12-17', 'Taxi'),
        (143, 'andrea.cedeno@ejemplo.com', 'Alimentación', 5.50, '2026-12-18', 'Almuerzo'),
        (144, 'maria.leon@ejemplo.com', 'Transporte', 3.18, '2026-12-18', 'Bus'),
        (145, 'maria.leon@ejemplo.com', 'Entretenimiento', 10.15, '2026-12-18', 'Cine'),
        (146, 'maria.leon@ejemplo.com', 'Entretenimiento', 18.29, '2026-12-19', 'Salida con amigos'),
        (147, 'carlos.mora@ejemplo.com', 'Alimentación', 37.48, '2026-12-20', 'Supermercado'),
        (148, 'lucia.paredes@ejemplo.com', 'Transporte', 1.60, '2026-12-20', 'Bus'),
        (149, 'lucia.paredes@ejemplo.com', 'Entretenimiento', 13.54, '2026-12-20', 'Videojuego'),
        (150, 'maria.leon@ejemplo.com', 'Alimentación', 34.56, '2026-12-20', 'Supermercado'),
        (151, 'maria.leon@ejemplo.com', 'Transporte', 3.95, '2026-12-20', 'Bus'),
        (152, 'maria.leon@ejemplo.com', 'Servicios básicos', 29.70, '2026-12-21', 'Luz eléctrica'),
        (153, 'andrea.cedeno@ejemplo.com', 'Transporte', 0.54, '2026-12-22', 'Bus'),
        (154, 'carlos.mora@ejemplo.com', 'Alimentación', 22.49, '2026-12-22', 'Supermercado'),
        (155, 'lucia.paredes@ejemplo.com', 'Alimentación', 7.89, '2026-12-22', 'Cafetería'),
        (156, 'lucia.paredes@ejemplo.com', 'Entretenimiento', 16.22, '2026-12-22', 'Cine'),
        (157, 'maria.leon@ejemplo.com', 'Alimentación', 30.06, '2026-12-22', 'Mercado'),
        (158, 'maria.leon@ejemplo.com', 'Alimentación', 10.80, '2026-12-22', 'Almuerzo')
       ) AS v(n, correo, categoria, monto, fecha, descripcion)
  JOIN usuario u        ON u.correo = v.correo
  JOIN tipo_categoria t ON t.nombre = 'GASTO'
  JOIN categoria c      ON c.nombre = v.categoria AND c.id_tipo = t.id_tipo
                       AND (c.predeterminada OR c.id_usuario = u.id_usuario)
 ORDER BY v.n;

-- 5. Presupuestos (noviembre y diciembre de 2026) — 26 registros
INSERT INTO presupuesto (mes, anio, monto, id_usuario, id_categoria)
SELECT v.mes, v.anio, v.monto, u.id_usuario, c.id_categoria
  FROM (VALUES
        (1, 'maria.leon@ejemplo.com', 'Alimentación', 11, 2026, 130.00),
        (2, 'maria.leon@ejemplo.com', 'Transporte', 11, 2026, 40.00),
        (3, 'maria.leon@ejemplo.com', 'Entretenimiento', 11, 2026, 45.00),
        (4, 'maria.leon@ejemplo.com', 'Gimnasio', 11, 2026, 30.00),
        (5, 'maria.leon@ejemplo.com', 'Servicios básicos', 11, 2026, 80.00),
        (6, 'maria.leon@ejemplo.com', 'Alimentación', 12, 2026, 130.00),
        (7, 'maria.leon@ejemplo.com', 'Transporte', 12, 2026, 40.00),
        (8, 'maria.leon@ejemplo.com', 'Entretenimiento', 12, 2026, 45.00),
        (9, 'maria.leon@ejemplo.com', 'Gimnasio', 12, 2026, 30.00),
        (10, 'maria.leon@ejemplo.com', 'Servicios básicos', 12, 2026, 80.00),
        (11, 'carlos.mora@ejemplo.com', 'Alimentación', 11, 2026, 160.00),
        (12, 'carlos.mora@ejemplo.com', 'Mascotas', 11, 2026, 60.00),
        (13, 'carlos.mora@ejemplo.com', 'Salud', 11, 2026, 50.00),
        (14, 'carlos.mora@ejemplo.com', 'Servicios básicos', 11, 2026, 120.00),
        (15, 'carlos.mora@ejemplo.com', 'Alimentación', 12, 2026, 160.00),
        (16, 'carlos.mora@ejemplo.com', 'Mascotas', 12, 2026, 60.00),
        (17, 'carlos.mora@ejemplo.com', 'Salud', 12, 2026, 50.00),
        (18, 'carlos.mora@ejemplo.com', 'Servicios básicos', 12, 2026, 120.00),
        (19, 'lucia.paredes@ejemplo.com', 'Alimentación', 11, 2026, 35.00),
        (20, 'lucia.paredes@ejemplo.com', 'Transporte', 11, 2026, 15.00),
        (21, 'lucia.paredes@ejemplo.com', 'Suscripciones', 11, 2026, 20.00),
        (22, 'lucia.paredes@ejemplo.com', 'Entretenimiento', 11, 2026, 25.00),
        (23, 'lucia.paredes@ejemplo.com', 'Alimentación', 12, 2026, 35.00),
        (24, 'lucia.paredes@ejemplo.com', 'Transporte', 12, 2026, 15.00),
        (25, 'lucia.paredes@ejemplo.com', 'Suscripciones', 12, 2026, 20.00),
        (26, 'lucia.paredes@ejemplo.com', 'Entretenimiento', 12, 2026, 25.00)
       ) AS v(n, correo, categoria, mes, anio, monto)
  JOIN usuario u        ON u.correo = v.correo
  JOIN tipo_categoria t ON t.nombre = 'GASTO'
  JOIN categoria c      ON c.nombre = v.categoria AND c.id_tipo = t.id_tipo
                       AND (c.predeterminada OR c.id_usuario = u.id_usuario)
 ORDER BY v.n;

-- 6. Alertas: se generan a partir de lo realmente gastado (misma regla del sistema)
--    80 % y 100 % del presupuesto; las de noviembre se marcan como leídas.
INSERT INTO alerta (umbral, id_presupuesto, fecha_generacion, leida)
SELECT u.umbral, e.id_presupuesto,
       MAKE_DATE(e.anio, e.mes, 1) + INTERVAL '20 days' + (u.umbral || ' minutes')::interval,
       (e.mes <> 12)
  FROM vw_estado_presupuesto e
  CROSS JOIN (VALUES (80), (100)) AS u(umbral)
 WHERE e.porcentaje_consumido >= u.umbral
 ORDER BY e.id_presupuesto, u.umbral;

COMMIT;

-- 7. Resumen de lo cargado
SELECT 'usuarios' AS tabla, COUNT(*) AS registros FROM usuario
UNION ALL SELECT 'categorias (predeterminadas + propias)', COUNT(*) FROM categoria
UNION ALL SELECT 'ingresos', COUNT(*) FROM ingreso
UNION ALL SELECT 'gastos', COUNT(*) FROM gasto
UNION ALL SELECT 'presupuestos', COUNT(*) FROM presupuesto
UNION ALL SELECT 'alertas', COUNT(*) FROM alerta;
