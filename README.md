# Eventos

Proyecto de clase para gestionar eventos, asistentes y tickets, desarrollado con Java 21, Spring Boot, Spring Data JPA y PostgreSQL.

## Estado actual

- Entidades `Evento`, `Asistente` y `Ticket`, con sus relaciones y estados.
- DTOs de entrada y salida, con validaciones de entrada.
- Repositorios JPA y consultas por documento, correo, codigo de ticket, evento y asistente.
- Reglas de venta: evento activo, cupos disponibles y precio segun el tipo de entrada.
- Conexion local a PostgreSQL verificada mediante la prueba `contextLoads`.
- Pendientes: servicios, controladores REST, manejo de errores y pruebas de negocio.

## Preparacion local

Requisitos: JDK 21 y un servidor PostgreSQL accesible. El proyecto incluye Gradle Wrapper; no es necesario instalar Gradle por separado.

1. Clona el repositorio y entra en la carpeta:

   ```powershell
   git clone https://github.com/fcaguileraj7-camp/Eventos_proyecto.git
   cd Eventos_proyecto
   ```

2. En PostgreSQL, crea una base independiente para este proyecto si aun no existe. Conectate a una base existente mediante DBeaver o `psql` y ejecuta como una sentencia independiente, fuera de una transaccion:

   ```sql
   CREATE DATABASE eventos_db OWNER admin;
   ```

   Este ejemplo supone que el rol `admin` ya existe y tiene permiso para crear bases. Si usas otro usuario, ajusta el propietario y las credenciales locales. La base `campus_db` de `todolist` se mantiene separada.

3. Crea tu archivo local de configuracion desde la raiz del proyecto:

   ```powershell
   Copy-Item .env.example .env
   ```

   Hazlo solo si todavia no tienes un `.env`. Edita ese archivo y reemplaza `TU_PASSWORD_LOCAL` por tu contrasena de PostgreSQL. La plantilla utiliza `localhost:5433/eventos_db`; ajusta host y puerto si tu servidor es diferente. En el entorno original, Docker publica el puerto interno `5432` de PostgreSQL en el puerto `5433` del equipo.

   Cada integrante debe configurar su propia base y su `.env`: GitHub no incluye la base de datos ni las credenciales. `.env` esta excluido de Git y no debe subirse.

4. Con PostgreSQL encendido, verifica la conexion y ejecuta el proyecto desde su raiz:

   ```powershell
   .\gradlew.bat test
   .\gradlew.bat bootRun
   ```

   En Linux o macOS usa `./gradlew test` y `./gradlew bootRun`. La primera ejecucion puede necesitar acceso a Internet para descargar Gradle y sus dependencias.

## Tablas y verificacion

La configuracion de desarrollo usa `spring.jpa.hibernate.ddl-auto=update`. Al cargar el contexto de Spring, Hibernate crea o actualiza las tablas dentro de la base existente; no crea la base `eventos_db`.

En DBeaver, conecta con los datos de tu `.env` y revisa `Schemas > public > Tables`. Deben aparecer `asistentes`, `eventos` y `tickets`.

El 24 de noviembre de 2026 se verifico localmente la conexion a PostgreSQL 17, la creacion de las tres tablas y la prueba de carga del contexto: 1 prueba, 0 fallos y 0 errores. Esa prueba requiere PostgreSQL y un `.env` valido. Todavia no hay endpoints REST para probar con Postman.

## Trabajo en equipo

- Antes de comenzar, actualiza `main` con `git pull --ff-only origin main` y crea una rama para tu cambio, por ejemplo `git switch -c feat/servicio-eventos`.
- Haz commits pequenos con mensajes descriptivos: `feat: ...`, `fix: ...` o `docs: ...`, segun el cambio.
- Sube tu rama y abre un pull request para que el otro integrante revise antes de integrar en `main`.
- Comparte cambios de estructura y configuracion mediante codigo, documentacion y `.env.example`, sin incluir contrasenas reales.
