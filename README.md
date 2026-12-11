# FinanceAI - Backend

## Requisitos

- Java JDK instalado.
- Maven (opcional, el proyecto incluye Maven Wrapper).
- Cualquier IDE compatible con Java.

## Cómo ejecutar el proyecto

### Desde NetBeans

1. Clonar el repositorio.
2. Abrir la carpeta `backend` como proyecto Maven.
3. Esperar a que Maven descargue las dependencias.
4. Ejecutar la clase principal `FinanceAiApplication.java`.

### Desde la terminal

Ubicarse dentro de la carpeta `backend` y ejecutar:

```bash
./mvnw spring-boot:run
```

En Windows:

```cmd
mvnw.cmd spring-boot:run
```

## API

Una vez iniciado el backend, la API estará disponible localmente en:

http://localhost:8080

## Estructura

- `src/main/java`: código fuente.
- `src/main/resources`: archivos de configuración y recursos.
- `pom.xml`: dependencias y configuración Maven.
