# Reto IAS SOFTWARE

Aplicación full-stack compuesta por un servicio reactivo en Spring WebFlux/R2DBC y un cliente en Angular.

- [Backend](#backend)
- [Frontend](#frontend)

---

## Backend

Servicio reactivo desarrollado con **Java (JDK 27)**, **Spring Boot**, **Spring WebFlux**, **Spring Data R2DBC** y **PostgreSQL**.

### Requisitos previos
- **JDK:** 27 (`JAVA_HOME` apuntando a la raíz del JDK, por ejemplo `C:\Program Files\Java\jdk-27.0.1.1`).
- **Maven Wrapper:** incluido en el proyecto (`.\mvnw.cmd` en Windows / `./mvnw` en Linux/WSL2).
- **Base de datos:** PostgreSQL en ejecución (contenedor o servicio local), accesible por R2DBC.

### Variables de entorno y configuración
Revisa `src/main/resources/` (`application.yml` o `application.properties`) para los parámetros de conexión R2DBC:
- URL reactiva: `r2dbc:postgresql://localhost:5432/banco_cordillera`
- Usuario y contraseña de PostgreSQL: `username=postgres`, `password=prueba123` (ajusta estos valores según tu entorno local).

### Ejecución
Desde `backend/`:

```powershell
# Windows (PowerShell)
$env:JAVA_HOME="C:\Program Files\Java\jdk-27.0.1.1"
.\mvnw.cmd spring-boot:run
```

### Base de datos (PostgreSQL)
El backend espera PostgreSQL activo antes de iniciar el servidor con R2DBC.

#### Servicio local de PostgreSQL (sin Docker)
Si ya tienes PostgreSQL instalado como servicio en el equipo, arráncalo antes de iniciar el backend:

- **Windows (CMD / PowerShell como Administrador):**
  ```cmd
  sc query state= all | findstr /I postgres
  net start postgresql-x64-17
  ```

---

## Frontend

Vista de detalle de cuenta, consulta de movimientos y flujo de transferencia.

### Alcance implementado
- Visualización del historial de movimientos en hora de Colombia y valores en COP.
- Adaptación de `cuenta-detalle` para consumir respuestas en array plano y estructuras paginadas.
- Paginación con validación numérica (`Number.isFinite`) para evitar `NaN` y estados de carga/vacío en `lista-movimientos`.
- Formulario de transferencia integrado a la vista de cuenta.

### Consideraciones de paginación
- Si `/movimientos` responde con un array plano sin metadatos de total, `totalPaginas` se calcula con el respaldo disponible; para paginación exacta con más de 20 registros se requiere metadata de total desde el backend.