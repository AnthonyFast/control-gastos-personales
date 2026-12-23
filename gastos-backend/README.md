# Backend

API REST en Spring Boot 3 con Java 21. Paquete raíz: `ec.edu.uteq.gastos`.

| Comando | Qué hace |
|---|---|
| `mvn spring-boot:run` | Inicia la API en http://localhost:8080 con el perfil `dev` |
| `mvn verify` | Ejecuta las pruebas y exige una cobertura del 70 % |

- Documentación Swagger: http://localhost:8080/api/docs
- Reporte de cobertura: `target/site/jacoco/index.html`

En IntelliJ IDEA los mismos comandos están en la ventana Maven, sin instalar nada más.
