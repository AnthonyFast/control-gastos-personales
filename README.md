# Sistema web de control de gastos personales

Aplicación web para registrar ingresos y gastos, clasificarlos por categorías, definir presupuestos mensuales, recibir alertas al 80 % y al 100 %, y generar reportes en PDF y Excel.

Proyecto de la asignatura Proceso de Software, 6to Software "A", Universidad Técnica Estatal de Quevedo (UTEQ).
Docente: Ing. Portilla Olvera Gilberto Elias.

> Estado: en construcción. Terminado: autenticación y usuarios (14.1) y categorías (14.2).

## Equipo

| Integrante | Rol | Revisa los pull requests de |
|---|---|---|
| Celleri Benitez Anthony Daniel | Jefe de proyecto, analista y tester | Documentación y paso de `develop` a `main` |
| Álava Alvarado Jean Pierre | Arquitecto, administrador de BD y desarrollador backend | Frontend |
| Barreto Rosado Heider Dominick | Diseñador y desarrollador frontend | Backend y base de datos |

## Tecnologías

| Capa | Tecnología |
|---|---|
| Presentación | Angular 18, TypeScript, Chart.js |
| Negocio | Spring Boot 3, Java 21, Spring Security con JWT, Maven |
| Datos | PostgreSQL 16 |
| Despliegue | Docker y Docker Compose |

## Estructura

| Carpeta | Contenido |
|---|---|
| `gastos-backend/` | API REST en Spring Boot |
| `gastos-frontend/` | Aplicación Angular |
| `database/` | Scripts SQL de creación y datos iniciales |
| `docs/` | Artefactos del proyecto |

## Cómo ejecutarlo en desarrollo

Se necesita Java 21, Node.js 20 LTS y PostgreSQL 16 (con Docker o instalado).

1. Copie `.env.example` como `.env` y complete los valores.
2. Prepare la base de datos:
   - **Con Docker:** `docker compose -f docker-compose.yml -f docker-compose.dev.yml up -d gastos-db`
   - **Sin Docker:** cree la base `gastos_db`, ejecute en pgAdmin los scripts `01` y `02` de `database/`, y ponga `DB_PUERTO=5432` en `.env`.
   - Opcional: ejecute `database/pruebas/datos_prueba.sql` para tener usuarios ficticios.
3. Inicie el backend: `mvn spring-boot:run` en `gastos-backend/`.
4. Inicie el frontend: `npm ci` y luego `npm start` en `gastos-frontend/`.
5. Abra http://localhost:4200.

## Cómo contribuir

Antes de programar, lea [CONTRIBUTING.md](CONTRIBUTING.md). Nadie sube cambios directamente a `main` ni a `develop`.
