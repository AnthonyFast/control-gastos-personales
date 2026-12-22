# Guía de contribución

Resumen del documento de estándares de codificación y flujo Git (artefacto 13). Si hay diferencias, vale el documento.

## Ramas

| Rama | Uso | Nace de | Vuelve a |
|---|---|---|---|
| `main` | Versión estable | | |
| `develop` | Integración del trabajo terminado | `main` | `main` |
| `feature/<módulo>-<descripción>` | Funcionalidad nueva | `develop` | `develop` |
| `fix/<descripción>` | Corrección de un defecto | `develop` | `develop` |
| `test/<descripción>` | Pruebas | `develop` | `develop` |
| `docs/<descripción>` | Documentación | `develop` | `develop` |
| `hotfix/<descripción>` | Corrección urgente de una versión publicada | `main` | `main` y `develop` |

Ejemplo: `feature/14.4-registro-gastos`

## Commits

Formato: `tipo(ámbito): descripción`

- Tipos: `feat`, `fix`, `test`, `docs`, `refactor`, `style`, `build`, `chore`.
- Ámbitos: `auth`, `admin`, `categorias`, `ingresos`, `gastos`, `presupuestos`, `alertas`, `panel`, `reportes`, `bd`, `infra`.
- En español, en presente, sin punto final y con un máximo de 72 caracteres.

Ejemplo: `feat(gastos): agrega filtro por categoría`

## Pasos para cada tarea

```bash
git switch develop
git pull
git switch -c feature/14.4-registro-gastos

# después de cada avance
git add gastos-backend
git commit -m "feat(gastos): agrega registro de gasto"

# al terminar
git push -u origin feature/14.4-registro-gastos
```

Luego abra un pull request hacia `develop` en GitHub.

## Quién aprueba

| Cambio en | Aprueba | Si es el autor, aprueba |
|---|---|---|
| Backend o base de datos | Heider Barreto | Anthony Celleri |
| Frontend | Jean Pierre Álava | Anthony Celleri |
| Backend y frontend a la vez | Heider Barreto y Jean Pierre Álava | El otro revisor y Anthony Celleri |
| Documentación | Anthony Celleri | Cualquiera de los otros dos |
| `develop` hacia `main` | Anthony Celleri | Cualquiera de los otros dos |

Nadie aprueba su propio pull request.
