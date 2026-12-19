# Bitácora de incidentes — Reto IAS SOFTWARE

## INC-001: Fallo de conexión con PostgreSQL (R2DBC)
- **Síntoma:** El backend no lograba conectarse a la base de datos al iniciar.
- **Causa raíz:** Asignación incorrecta de credenciales en la configuración de conexión.
- **Resolución:** Se corrigieron los parámetros de acceso (usuario/contraseña y configuración del entorno) y se verificó la conexión activa con PostgreSQL.
- **Prevención:** Centralizar credenciales mediante variables de entorno y evitar valores hardcodeados o desactualizados.

## INC-002: Error al consumir el endpoint de creación de transferencia
- **Síntoma:** Fallaba el flujo al registrar una nueva transferencia desde el cliente.
- **Causa raíz:** Problemas de validaciones/restricciones asociadas a la capa de acceso a datos (repositorio) al persistir la operación.
- **Resolución:** Se ajustaron las validaciones y el manejo de datos involucrados en la persistencia y se reprobó el flujo.
- **Prevención:** Validar entradas en el límite del servicio/controlador antes de invocar el repositorio y cubrir el caso con pruebas.

## INC-003: Bloqueo por CORS al consumir endpoints del backend
- **Síntoma:** El frontend no podía completar peticiones HTTP hacia el backend desde el navegador.
- **Causa raíz:** Desalineación entre el origen/URL configurada en el cliente y la política CORS esperada para consumir el API.
- **Resolución:** Se ajustó la configuración del frontend en `config.json` (URL/origen del backend) en coordinación con la configuración CORS del servidor, verificando nuevamente el consumo de endpoints.
- **Prevención:** Centralizar URLs y orígenes por entorno en `config.json` (o plantillas de ejemplo) y validar peticiones preflight (`OPTIONS`) tras cambios de puerto o dominio.