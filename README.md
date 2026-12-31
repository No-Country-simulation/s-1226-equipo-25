# FinanceAI - Backend

## Requisitos

- Java JDK instalado.
- Maven (opcional, el proyecto incluye Maven Wrapper).
- Cualquier IDE compatible con Java.

### Ejecución con Docker

- Docker Desktop o Docker Engine con Docker Compose.

## Configuración de variables de entorno (.env)

El proyecto incluye un archivo `.env.example` con las variables de entorno necesarias para ejecutar el backend.

Ubicándose dentro de la carpeta `backend`:

```cmd
copy .env.example .env
```

El archivo `.env` debe contener:

```env
PORT=8080
URL_MODEL=http://localhost:8000
ALLOWED_URL="http://localhost:3000,https://tufrontend.com" (Las URL deben ir separadas por ",")
```

### Variables disponibles

| Variable | Descripción | Valor predeterminado |
|---|---|---|
| `PORT` | Puerto donde se ejecuta el backend Java | `3000` |
| `URL_MODEL` | URL del servicio de inferencia de IA desarrollado en Python (FastAPI) | `http://localhost:3000` |
| `ALLOWED_URL` | Le da permisos a las URL de hacer consultas al backend | `http://localhost:3000` |

**Importante:** El archivo `.env` contiene configuración local y no debe subirse al repositorio. Se debe versionar únicamente el `.env.example` para que otros desarrolladores puedan crear su propia configuración.

## Cómo ejecutar el proyecto

### Desde NetBeans

1. Clonar el repositorio.
2. Abrir la carpeta `backend` como proyecto Maven.
3. Crear el archivo `.env` a partir de `.env.example`.
4. Verificar la configuración de las variables de entorno.
5. Esperar a que Maven descargue las dependencias.
6. Ejecutar la clase principal `FinanceAiApplication.java`.

### Desde la terminal

Ubicarse dentro de la carpeta `backend` y ejecutar:

```bash
./mvnw spring-boot:run
```

En Windows:

```cmd
mvnw.cmd spring-boot:run
```

### Desde Docker

Ubicarse en la carpeta que contiene el archivo
`docker-compose.yml` y ejecutar:

```bash
docker compose up --build -d
```

Este comando construye la imagen e inicia el contenedor
en segundo plano.

## API

Una vez iniciado el backend, estará disponible en la dirección configurada mediante la variable `PORT`.

Con la configuración predeterminada del archivo `.env`:

- **API:** `http://localhost:8080`
- **Endpoint de estado:** `GET http://localhost:8080/`
- **Endpoint de documentacion proyecto:** `GET http://localhost:8080/docs`
- **Endpoint de análisis financiero:** `POST http://localhost:8080/analisis-financiero`
- **Endpoint de clasificar transacciones:** `POST http://localhost:8080/clasificacion-transacciones`

El puerto puede cambiarse mediante la variable `PORT`.

## Servicio de inferencia de IA

El backend se comunica con un servicio de inferencia desarrollado en Python utilizando FastAPI.

La dirección de este servicio se configura mediante la variable `URL_MODEL`.

Con la configuración del ejemplo:

- **URL del servicio de IA:** `http://localhost:8000`
- **Endpoint de predicción:** `POST http://localhost:8000/predict`

El servicio de IA debe estar ejecutándose para que el backend pueda realizar análisis financieros.

## Estructura del proyecto

- `src/main/java`: código fuente.
- `src/main/resources`: archivos de configuración y recursos.
- `pom.xml`: dependencias y configuración Maven.
- `.env`: variables de entorno locales (no versionar).
- `.env.example`: ejemplo de configuración de variables de entorno.

