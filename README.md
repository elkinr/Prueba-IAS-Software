# Backend — Reto IAS SOFTWARE

Servicio reactivo desarrollado con **Java (JDK 27)**, **Spring Boot**, **Spring WebFlux**, **Spring Data R2DBC** y **PostgreSQL**.

## Requisitos previos
- **JDK:** 27 (`JAVA_HOME` apuntando a la raíz del JDK, por ejemplo `C:\Program Files\Java\jdk-27.0.1.1`)
- **Maven Wrapper:** incluido en el proyecto (`.\mvnw.cmd` en Windows / `./mvnw` en Linux/WSL2)
- **Base de datos:** PostgreSQL en ejecución (contenedor o servicio local), accesible por R2DBC

## Variables de entorno y configuración
Revisa `src/main/resources/` (`application.yml` o `application.properties`) para los parámetros de conexión R2DBC:
- URL reactiva (`r2dbc:postgresql://localhost:5432/banco_cordillera`)
- Usuario y contraseña de PostgreSQL 
username=postgres
password=prueba123

## Ejecución
Desde `backend/`:

```powershell
# Windows (PowerShell)
$env:JAVA_HOME="C:\Program Files\Java\jdk-27.0.1.1"
.\mvnw.cmd spring-boot:run

## Base de datos (PostgreSQL)
El backend espera PostgreSQL activo antes de iniciar el servidor con R2DBC:

### Opción B: Servicio local de PostgreSQL (sin Docker)

Si ya tienes PostgreSQL instalado como servicio en el equipo, arráncalo antes de iniciar el backend:

- **Windows (CMD / PowerShell como Administrador):**
  ```cmd
  sc query state= all | findstr /I postgres
  net start postgresql-x64-19