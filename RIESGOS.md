# Riesgos técnicos y operativos — Reto IAS SOFTWARE

## R-01: Paginación incompleta en el contrato de movimientos
- **Severidad:** Media
- **Descripción:** Falta completar la lógica de paginación en el backend para informar cuándo existe una página siguiente según el tamaño de página y el total real de registros.
- **Impacto:** En el frontend, el botón **Siguiente** puede quedar deshabilitado o depender de heurísticas (como arreglos planos sin metadatos), dificultando navegar historiales amplios.
- **Mitigación:** Estandarizar la respuesta del endpoint con metadatos de paginación (`totalElements`, `totalPages`, `page`, `size`) o cabeceras equivalentes, y cubrirlo con pruebas de integración.

## R-02: Credenciales de base de datos visibles en configuración
- **Severidad:** Alta
- **Descripción:** Existen credenciales de PostgreSQL visibles en archivos de configuración del proyecto en lugar de inyectarse exclusivamente mediante variables de entorno.
- **Impacto:** Riesgo de exposición accidental de accesos en el repositorio, clones locales o copias del código.
- **Mitigación:** Migrar usuario/contraseña y URLs sensibles a variables de entorno o un gestor de secretos, mantener solo plantillas de ejemplo (`.env.example`) y rotar credenciales de prueba.

## R-03: Cobertura de pruebas automatizadas pendiente en backend
- **Severidad:** Media
- **Descripción:** La validación principal se concentró en pruebas manuales y desde la interfaz, sin ejecutar aún una batería automatizada en Maven.
- **Impacto:** Mayor probabilidad de regresiones silenciosas en flujos reactivos, validaciones de transferencias o consultas R2DBC.
- **Mitigación:** Incorporar pruebas con `spring-boot-starter-webflux-test` (`WebTestClient` / `StepVerifier`) y ejecutar `./mvnw test` en CI.