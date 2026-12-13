# Silos Monitoreo (App Android)

App Android para monitorear el alimento almacenado en silos: niveles, alertas por estado, registro de movimientos (entradas y salidas), historial y CRUD de silos. Kotlin + Jetpack Compose + MVVM, conectada a microservicios Spring Boot propios y a una API externa de clima. Proyecto de la asignatura DSY1105.

Repositorio del backend (microservicios): https://github.com/sonj41030-stack/silos-monitoreo-backend

## Integrantes

- Edixon Cabriles (sonj41030-stack). Proyecto desarrollado de forma individual, con conocimiento del docente.

## Funcionalidades

| Modulo | Que hace |
|---|---|
| Inicio de sesion y registro | Login con JWT contra ms-auth. Registro con fecha de nacimiento (mayores de 18). |
| Roles | Operador, Supervisor, Administrador y Jefatura, cada uno con su vista y permisos. El Supervisor consulta silos, alertas, historial y stock, pero no puede registrar movimientos ni modificar silos (solo lectura, también en el servidor). |
| Recuperar contraseña | Desde el login: pides un código con tu correo y luego defines la nueva contraseña (código de 6 dígitos, mínimo 6 caracteres, confirmación). En modo académico el backend devuelve el código en la respuesta (`EXPONER_CODIGO=true`). |
| Editar perfil | Desde Mi Perfil: cambiar nombre y fecha de nacimiento (mayor de 18) y cambiar la contraseña (actual, nueva y confirmación). El correo no se puede editar. |
| Animaciones | Errores de formularios con `AnimatedVisibility`, color y barra de nivel de cada silo con `animateColorAsState` y `animateFloatAsState`, y transiciones deslizantes entre pantallas en el `NavHost`. |
| Niveles y alertas | Lista de granjas y silos con nivel, estado (normal, advertencia, critico) y centro de alertas. |
| CRUD de silos | Solo Administrador: crear, editar y eliminar (borrado logico) con validaciones de formulario. |
| Movimientos | Entradas y salidas que ajustan el nivel del silo (ms-silos) y se guardan en el historial (ms-movimientos). |
| Historial | Lista y filtros por tipo de movimiento. |
| Clima ambiente | Tarjeta con temperatura y humedad desde una API externa (Open-Meteo). |
| Dashboard Jefatura | Resumen ejecutivo y ocupacion global. |

## Endpoints utilizados

### API externa (Retrofit, sin JWT, HTTPS)

| Metodo | URL | Uso |
|---|---|---|
| GET | https://api.open-meteo.com/v1/forecast?latitude=-33.45&longitude=-70.66&current=temperature_2m,relative_humidity_2m | Clima mostrado en la lista de silos |

### Microservicios propios (JWT en `Authorization: Bearer <token>`)

| Servicio | Puerto | Metodo y ruta |
|---|---|---|
| ms-auth | 8081 | POST /api/auth/login, POST /api/auth/register, GET /api/auth/me, PUT /api/auth/me, PUT /api/auth/me/contrasena, POST /api/auth/recuperar, POST /api/auth/restablecer |
| ms-silos | 8082 | GET /api/granjas, POST /api/silos, PUT /api/silos/{id}, DELETE /api/silos/{id}, POST /api/silos/{id}/movimientos |
| ms-movimientos | 8083 | POST /api/movimientos, GET /api/movimientos?siloId= |

El detalle completo de cada endpoint esta en el README del backend.

## Usuarios de prueba

| Rol | Correo | Contrasena |
|---|---|---|
| Operador | operador@silos.com | operador123 |
| Administrador | admin@silos.com | admin123 |
| Supervisor | supervisor@silos.com | supervisor123 |
| Jefatura | jefe@silos.com | jefe123 |

Credenciales de prueba, solo para desarrollo y evaluacion.

## Pasos para ejecutar

Requisitos: Android Studio, JDK 17 o superior, Docker Desktop.

1. Clonar el backend y levantar la base de datos y los servicios (ver README del backend):
   - `docker compose up -d`
   - ms-auth: `cd ms-auth` y `.\mvnw spring-boot:run`
   - ms-silos: `cd ms-silos` y `.\gradlew.bat bootRun`
   - ms-movimientos: `cd ms-movimientos` y `.\gradlew.bat bootRun`
2. Clonar esta app: `git clone https://github.com/sonj41030-stack/silos-monitoreo-android.git`
3. Abrir la carpeta en Android Studio (File > Open), esperar el Gradle Sync y ejecutar en un emulador con Run. El emulador accede al PC por `10.0.2.2`.
4. O instalar el APK firmado directamente: `adb install -r release\silos-monitoreo.apk`

## APK firmado y llave (.jks)

- APK firmado: `release/silos-monitoreo.apk`
- Llave: `keystore/silos-release.jks` (alias `silos`, contrasena `silos2026`, solo para esta evaluacion). El `.jks` esta versionado a proposito; `keystore.properties` con las claves no se sube (hay un `keystore.properties.example`).
- Configuracion: `keystore.properties` y bloque `signingConfigs` en `app/build.gradle.kts`
- Generar: `.\gradlew.bat assembleRelease`

Captura de la llave (keytool):

![keytool](docs/capturas/keytool.png)

Verificacion de la firma del APK (apksigner):

![apksigner](docs/capturas/apksigner.png)

Llave dentro del repositorio:

![keystore](docs/capturas/keystore.png)

## Programación orientada a objetos

`model/OperacionMovimiento.kt` define una jerarquía propia: la clase abstracta `OperacionMovimiento` y las subclases `OperacionEntrada` y `OperacionSalida`.

- Herencia: ambas heredan `stockResultante()` y `resumen()` de la clase base.
- Polimorfismo: cada subclase implementa a su manera `signo`, `verbo`, `errorDeStock()` e `inversa()`. `SilosRepository` usa `OperacionMovimiento.de(tipo).inversa()` para revertir el stock si falla el historial, sin preguntar el tipo con un `if`.
- Prueba: `OperacionMovimientoTest`.

## Seguridad

- Las contraseñas de la base SQLite local se guardan con hash PBKDF2-HMAC-SHA256 y sal aleatoria (`data/auth/HashContrasena.kt`). La base antigua se migra sola a la versión 6.
- En el modo remoto la app no guarda la contraseña: el usuario en memoria queda con la contraseña vacía.
- Tráfico en claro restringido por `network_security_config.xml`: solo HTTPS, salvo `10.0.2.2` y `localhost` para los microservicios locales. Con un teléfono físico hay que agregar la IP del PC en ese archivo.
- `allowBackup=false` y reglas de extracción vacías: la base con usuarios no se copia a la nube.
- El log de red es nivel BASIC (no registra cuerpos con contraseñas ni tokens) y el JWT no se envía a la API externa de clima.

## Pruebas unitarias

JUnit + MockK + coroutines-test sobre Repository, ViewModels (incluidos recuperar contraseña y editar perfil), validadores, roles, jerarquía de movimientos y hash de contraseñas. Corre el reporte de JaCoCo para ver la cobertura actual (antes de los cambios nuevos era 95 % de instrucciones y 81 % de ramas).

Comando:

    .\gradlew.bat testDebugUnitTest jacocoTestReport

El reporte queda en app/build/reports/jacoco/jacocoTestReport/html/index.html

## Estructura

    app/src/main/java/com/sonj/silosmonitoreo/
      data/        Repositorios, Retrofit (api, authapi) y autenticacion
      model/       Silo, Granja, Movimiento, Usuario, RolUsuario, OperacionMovimiento (POO)
      navigation/  Rutas
      ui/          Pantallas, componentes, tema y ViewModels
    app/src/test/  Pruebas unitarias
    keystore/      Llave de firma (.jks)
    release/       APK firmado
