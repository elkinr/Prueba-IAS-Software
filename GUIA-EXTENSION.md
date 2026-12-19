# Guía de extensión — Reto IAS SOFTWARE

## Frontend (Angular)

### 1. Formularios reactivos y validaciones con patrones
- Migrar o reforzar los formularios con **Reactive Forms** (`FormGroup` / `FormControl`) y validadores explícitos.
- Mostrar mensajes claros cuando falte diligenciar un campo obligatorio o cuando el valor no cumpla el formato esperado (por ejemplo, mediante expresiones regulares acotadas y fáciles de mantener).

### 2. Manejo explícito de respuestas y errores del backend
- Diferenciar respuestas exitosas y fallidas en la capa de servicios/componentes.
- Traducir errores HTTP y de dominio a mensajes informativos para el usuario (sin mostrar detalles técnicos ni stack traces).

### 3. Paginación server-side en la tabla de movimientos
- Renderizar los movimientos de cada cuenta en una tabla con selector de **página** y **tamaño de página**.
- Disparar una petición parametrizada al cambiar de página o de tamaño, evitando cargar de una sola vez todo el historial de la cuenta desde la base de datos.
- Alinear el contrato del backend para devolver metadatos de paginación (`totalElements`, `totalPages`, `page`, `size`).

### 4. Flujo de navegación: cuentas del cliente y detalle
- Establecer como vista principal el listado de cuentas de cada cliente.
- Al seleccionar una cuenta, redirigir a su vista de detalle con el historial de movimientos y un botón **Regresar** para volver a la vista principal.