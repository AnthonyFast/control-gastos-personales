# Base de datos

Scripts de PostgreSQL 16, numerados según su orden de ejecución:

| Archivo | Contenido |
|---|---|
| `01_esquema.sql` | Tablas, restricciones, índices, triggers y vista (artefactos 9 y 12) |
| `02_datos_iniciales.sql` | Roles, tipos y categorías predeterminadas |
| `pruebas/datos_prueba.sql` | Usuarios y movimientos ficticios. Solo para desarrollo |

Docker ejecuta `01` y `02` al crear el volumen. No entra en `pruebas/`, así los datos ficticios no llegan a producción.

> `01_esquema.sql` borra y vuelve a crear todas las tablas con sus datos.
