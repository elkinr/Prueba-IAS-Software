Inicio: 10:30 am. Fin de la parte 1: 11:30 am
Fin: 06:04 pm

# Decisiones técnicas — Reto IAS SOFTWARE

## ADR-001: Backend reactivo con Java 27, Spring WebFlux y R2DBC
- **Decisión:** Implementar el backend con Java 27, Spring Boot, Spring WebFlux y Spring Data R2DBC sobre PostgreSQL, organizado bajo arquitectura por capas.
- **Motivo:** Mantener un flujo no bloqueante de extremo a extremo (evitando bloqueos de hilos propios de JDBC en WebFlux) y aprovechar PostgreSQL como motor relacional para el dominio.
- **Trade-offs:** Curva de depuración mayor en flujos reactivos y menor disponibilidad de algunas librerías síncronas tradicionales.

## ADR-002: Frontend con Angular standalone y pipes de dominio
- **Decisión:** Construir la interfaz con componentes standalone, signals y pipes dedicados (formato COP y zona horaria de Colombia).
- **Motivo:** Reducir acoplamiento de módulos, simplificar la composición de vistas (`CuentaDetallePage`, `MovimientosListaComponent`) y centralizar reglas de presentación.
- **Trade-offs:** Requiere validar de forma estricta la forma del DTO y los estados de paginación ante respuestas heterogéneas del API.

## ADR-003: Compatibilidad defensiva en consumo de movimientos y paginación
- **Decisión:** Normalizar en el frontend tanto respuestas paginadas como arreglos planos, con validación numérica (`Number.isFinite`) en el cálculo de páginas.
- **Motivo:** Evitar `NaN` en la UI y mantener operativa la vista ante diferencias de contrato durante la integración.
- **Trade-offs:** Con arreglos planos sin metadatos de total, no se puede garantizar de antemano si existe una página siguiente.

## ADR-004: Uso de IA como acelerador con auditoría manual
- **Decisión:** Utilizar asistentes de IA para proponer estructura de carpetas por capas y borradores iniciales de vistas/componentes, manteniendo revisión manual de cambios y pruebas en la interfaz.
- **Trade-offs:** Acelera el andamiaje inicial, pero exige verificación explícita de contratos, tipos y casos borde.

## Limitaciones / Deuda técnica conocida
- No se ejecutó una suite automatizada de pruebas en el backend mediante Maven (`./mvnw test` o `.\mvnw.cmd test`); la verificación principal se centró en integración manual y pruebas desde el frontend.
- El proyecto contempla el paquete `spring-boot-starter-webflux-test` para pruebas reactivas; queda pendiente añadir pruebas de endpoints/flujos con `WebTestClient` y `StepVerifier` antes de dar por cerrada la cobertura del backend.