# Sistema web de control de gastos personales

Aplicación web para registrar ingresos y gastos, clasificarlos por categorías, definir presupuestos mensuales, recibir alertas al 80 % y al 100 %, y generar reportes en PDF y Excel.

Proyecto de la asignatura Proceso de Software, 6to Software "A", Universidad Técnica Estatal de Quevedo (UTEQ).
Docente: Ing. Portilla Olvera Gilberto Elias.

> Estado: estructura inicial del repositorio. Todavía no hay código fuente.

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

## Cómo contribuir

Antes de programar, lea [CONTRIBUTING.md](CONTRIBUTING.md). Nadie sube cambios directamente a `main` ni a `develop`.
