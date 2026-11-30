# Eventos

**Integrantes:** Fabian Aguilera y Santiago Leal.

Proyecto de clase para gestionar eventos, asistentes y tickets, desarrollado con Java 21, Spring Boot, Spring Data JPA y PostgreSQL.

`backend/` contiene la API y el proyecto Gradle. `frontend/` contiene las páginas de acceso, eventos, compras y administración en HTML, CSS y JavaScript.

## Arranque para la entrega

Con Docker Desktop en ejecución (o Docker Engine con Compose), descarga el repositorio y abre una terminal en la carpeta que contiene `compose.yaml`. Ejecuta:

```sh
docker compose up --build -d
```

La primera ejecución requiere internet para descargar las imágenes y las dependencias. Compose prepara PostgreSQL, genera las claves locales y espera a que Spring esté listo antes de abrir el frontend. Abre [Eventos](http://localhost:5500) o [Swagger](http://localhost:8080/swagger-ui/index.html). Los puertos locales 5500 y 8080 deben estar libres.

**Para probar el panel de administración** en una instalación nueva, registra desde el frontend una cuenta con el correo `profe@example.test` y una contraseña elegida por ti (mínimo 12 caracteres). Desde la misma carpeta, asigna el rol a esa cuenta:

```sh
docker compose exec db psql -U eventos -d eventos_db -c "UPDATE usuarios SET rol='ADMIN' WHERE email='profe@example.test';"
```

Al obtener `UPDATE 1`, inicia sesión de nuevo. En el panel puedes crear un evento y registrar un asistente. Para probar la compra como cliente, registra una segunda cuenta cuyo correo coincida con el del asistente, entra con ella y usa el ID del asistente para comprar el ticket.

Para detener la aplicación ejecuta `docker compose down`. Los datos y las claves se conservan en volúmenes de Docker para el siguiente arranque. Si necesitas revisar el arranque, usa `docker compose ps -a` y `docker compose logs backend`.

## Estado actual

- Entidades `Evento`, `Asistente` y `Ticket`, con sus relaciones y estados.
- DTOs de entrada y salida, con validaciones de entrada.
- Repositorios JPA y consultas por documento, correo, codigo de ticket, evento y asistente.
- Reglas de venta: evento activo, cupos disponibles y precio segun el tipo de entrada.
- Conexion local a PostgreSQL verificada mediante la prueba `contextLoads`.
- Servicios transaccionales y controladores REST para eventos, asistentes y tickets.
- Registro y login con JWT, roles CLIENTE/ADMIN, respuestas de error con ProblemDetail y Swagger UI.

## Alternativa de desarrollo con Java y PostgreSQL locales

Requisitos: JDK 21 y un servidor PostgreSQL accesible. El proyecto incluye Gradle Wrapper; no es necesario instalar Gradle por separado.

1. Clona el repositorio y entra en la carpeta:

   ```powershell
   git clone https://github.com/fcaguileraj7-camp/Eventos_proyecto.git
   cd Eventos_proyecto/backend
   ```

2. En PostgreSQL, crea una base independiente para este proyecto si aun no existe. Conectate a una base existente mediante DBeaver o `psql` y ejecuta como una sentencia independiente, fuera de una transaccion:

   ```sql
   CREATE DATABASE eventos_db OWNER admin;
   ```

   Este ejemplo supone que el rol `admin` ya existe y tiene permiso para crear bases. Si usas otro usuario, ajusta el propietario y las credenciales locales. La base `campus_db` de `todolist` se mantiene separada.

3. Dentro de `backend/`, crea tu archivo local de configuración:

   ```powershell
   Copy-Item .env.example .env
   ```

   Hazlo solo si todavia no tienes un `.env`. Edita ese archivo y reemplaza `TU_PASSWORD_LOCAL` por tu contrasena de PostgreSQL. La plantilla utiliza `localhost:5433/eventos_db`; ajusta host y puerto si tu servidor es diferente. En el entorno original, Docker publica el puerto interno `5432` de PostgreSQL en el puerto `5433` del equipo.

   Cada integrante debe configurar su propia base y su `.env`: GitHub no incluye la base de datos ni las credenciales. `.env` esta excluido de Git y no debe subirse.

   Configura también `JWT_SECRET_BASE64` en tu `.env`. Para generar una clave local de 32 bytes en PowerShell:

   ```powershell
   $bytes = New-Object byte[] 32
   $rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
   $rng.GetBytes($bytes)
   $rng.Dispose()
   [Convert]::ToBase64String($bytes)
   ```

4. Con PostgreSQL encendido, verifica la conexión e inicia Spring desde `backend/`:

   ```powershell
   .\gradlew.bat test
   .\gradlew.bat bootRun
   ```

   En Linux o macOS usa `./gradlew test` y `./gradlew bootRun`. La primera ejecucion puede necesitar acceso a Internet para descargar Gradle y sus dependencias.

5. Deja abierta la terminal de Spring. En una segunda terminal, desde la raíz del repositorio, sirve el frontend con Python 3:

   ```powershell
   python -m http.server 5500 --bind 127.0.0.1 --directory frontend
   ```

   Abre [Eventos](http://localhost:5500/) usando `localhost`, el origen permitido por la API. El navegador llama a `http://localhost:8080/api`. Para ensayar una compra, el administrador crea el evento y registra un asistente con el correo del cliente. El cliente inicia sesión y usa el ID de esa ficha al comprar.

## Tablas y verificacion

La configuracion de desarrollo usa `spring.jpa.hibernate.ddl-auto=update`. Al cargar el contexto de Spring, Hibernate crea o actualiza las tablas dentro de la base existente; no crea la base `eventos_db`.

En DBeaver, conecta con los datos de tu `.env` y revisa `Schemas > public > Tables`. Deben aparecer `asistentes`, `eventos`, `tickets` y `usuarios`.

## Probar la API

Abre http://localhost:8080/swagger-ui/index.html. Registra una cuenta en `POST /api/auth/registro` y usa el mismo correo y contraseña en `POST /api/auth/login`. En Swagger, pulsa **Authorize** y pega el valor de `accessToken`.

| Recurso | Operaciones |
| --- | --- |
| Eventos | CLIENTE y ADMIN consultan el listado y el detalle. ADMIN crea eventos. |
| Asistentes | ADMIN registra y consulta asistentes. Sus fichas contienen documento, teléfono y correo. |
| Tickets | CLIENTE compra para el asistente con su correo y consulta sus compras en `GET /api/tickets/mios` o por ID. ADMIN puede comprar para otros asistentes, consultar cualquier ticket y listar todas las ventas. |

El registro público asigna CLIENTE. Para probar el rol ADMIN en tu base local, registra una cuenta de prueba y cambia únicamente el rol de esa cuenta en DBeaver. Inicia sesión de nuevo para obtener un token con el nuevo rol.

## Trabajo en equipo

- Antes de comenzar, actualiza `main` con `git pull --ff-only origin main` y crea una rama para tu cambio, por ejemplo `git switch -c feat/servicio-eventos`.
- Haz commits pequenos con mensajes descriptivos: `feat: ...`, `fix: ...` o `docs: ...`, segun el cambio.
- Sube tu rama y abre un pull request para que el otro integrante revise antes de integrar en `main`.
- Comparte cambios de estructura y configuracion mediante codigo, documentacion y `.env.example`, sin incluir contrasenas reales.
