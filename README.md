# El Golpe

Juego de robos con sigilo · DSA · Grupo 3.

Vera, una ladrona de guante blanco, entra de noche en museos para robar obras de arte famosas sin que la vean.
Cada museo tiene un mapa con guardias que patrullan y cámaras de vigilancia. Con las monedas que gana se compran
objetos en la tienda (ganzúa, bomba de humo, zapatillas silenciosas) que ayudan en las partidas.

**Los niveles se juegan en orden**, según la dificultad del museo: BCBL (1) → EESAB (2) → EETAC (3).
Hasta que no se gana un museo no se puede jugar el siguiente. Los niveles ya pasados se pueden repetir.
El servidor lo comprueba: guardar una partida de un nivel bloqueado devuelve **403**.

## Qué hay en el repositorio

| Parte | Carpeta | Tecnología |
|---|---|---|
| Servidor (API REST) | `src/` | Java, Jersey + Grizzly, Swagger |
| Web | `public/` | HTML, CSS y JavaScript (la sirve el propio servidor) |
| App Android | `android/` | Java, Retrofit, Glide ([README propio](android/README.md)) |
| Base de datos | `src/main/resources/esquema.sql` | MariaDB, con una capa ORM propia |
| Despliegue | [`DESPLIEGUE.md`](DESPLIEGUE.md), `start_server.sh` | Máquina de la asignatura (dsa3.upc.edu) |

## Arquitectura

```mermaid
graph TD
    W[Web<br/>public/] --> S
    A[App Android<br/>Retrofit] --> S
    S[Servicios REST<br/>UsuariosService, TiendaService,<br/>MuseosService, RankingService] --> M
    M[Managers<br/>Usuario, Tienda, Museo, Partida] --> ORM
    ORM[Capa ORM<br/>Session / FactorySession] --> DB[(MariaDB)]
```

- **Servicios** (`services/`): reciben las peticiones HTTP, validan los datos y devuelven DTOs (`dto/`) con el código HTTP adecuado.
- **Managers** (`domain/repository/`): la lógica del juego. Son singletons (`getInstance()`).
- **Modelos** (`domain/models/`): una clase por tabla.
- **ORM** (`orm/`): genera el SQL a partir de las clases del modelo (ver más abajo).

## Puesta en marcha (local)

### 1. Requisitos
- Java 8 o superior y Maven (vale el que trae IntelliJ).
- MariaDB en marcha en `localhost:3306`.
- Android Studio, para la app.

### 2. Base de datos (una sola vez)
```bash
mariadb -u root -p -e "CREATE DATABASE IF NOT EXISTS elgolpe CHARACTER SET utf8mb4;
                       CREATE DATABASE IF NOT EXISTS elgolpe_test CHARACTER SET utf8mb4;"
mariadb -u root -p elgolpe      < src/main/resources/esquema.sql
mariadb -u root -p elgolpe_test < src/main/resources/esquema.sql
```
El esquema crea las tablas y carga los datos base (objetos, museos y vigilantes). Se puede volver a ejecutar sin perder datos.

### 3. Datos de conexión
```bash
cp conf/db.properties.example conf/db.properties
```
Pon tu usuario y contraseña de MariaDB en `conf/db.properties`. **Este fichero no se sube a git**: cada uno tiene el suyo.
Los tests usan el mismo usuario y contraseña, pero contra la base `elgolpe_test` (`src/test/resources/db.properties` solo cambia la `url`).

### 4. Arrancar el servidor
```bash
mvn compile exec:java        # o ./start_server.sh, o ejecutar Main.java desde IntelliJ
```
- Web: <http://localhost:8080/>
- Swagger (documentación de la API): <http://localhost:8080/swagger/>

### 5. Tests
```bash
mvn test
```
Necesitan la base `elgolpe_test` (paso 2). Cada test deja las tablas como estaban.

### 6. App Android
Abre la carpeta `android/` con Android Studio y ejecútala en un emulador. La app llama a `http://10.0.2.2:8080/`, que desde el emulador es el `localhost` del ordenador. Más detalles en [`android/README.md`](android/README.md).

## API REST

Todas las rutas cuelgan de `/dsaApp/elgolpe`. En Swagger se pueden probar todas.

| Método | Ruta | Qué hace | Respuestas |
|---|---|---|---|
| POST | `/usuarios/registro` | Crear cuenta (empieza con 100 monedas) | 201 · 400 · 409 nombre ocupado |
| POST | `/usuarios/login` | Iniciar sesión | 200 · 400 · 401 |
| POST | `/usuarios/{id}/eliminar` | Borrar la cuenta y todo lo suyo. Pide la contraseña | 204 · 400 · 401 · 404 |
| GET | `/tienda/objetos` | Catálogo de la tienda | 200 |
| POST | `/usuarios/{id}/compras` | Comprar un objeto | 201 · 400 · 402 sin monedas · 404 |
| POST | `/usuarios/{id}/devoluciones` | Devolver objetos a la tienda | 201 · 400 · 404 · 409 |
| GET | `/usuarios/{id}/inventario` | Objetos que tiene el usuario | 200 · 404 |
| GET | `/museos` | Lista de museos | 200 |
| GET | `/museos/{id}` | Detalle de un museo: mapa y vigilantes | 200 · 404 |
| POST | `/usuarios/{id}/partidas` | Guardar el resultado de una partida (suma la recompensa si se gana) | 201 · 400 · 403 nivel bloqueado · 404 · 409 |
| GET | `/usuarios/{id}/partidas` | Historial de partidas, la más reciente primero | 200 · 404 |
| GET | `/ranking?limite=10` | Ránking por museos completados y tiempo | 200 · 400 |

## Base de datos

| Tabla | Contenido |
|---|---|
| `usuario` | Nombre (único), email, contraseña **cifrada** y monedas |
| `objeto` | Objetos de la tienda: nombre, descripción, precio y efecto |
| `entrada_inventario` | Cuántas unidades de cada objeto tiene cada usuario |
| `compra` | Historial de compras |
| `museo` | Museos: dificultad, mapa, recompensa y obra a robar |
| `vigilante` | Guardias y cámaras de cada museo, con su posición y su ruta |
| `partida` | Partidas jugadas: museo, si se ganó, tiempo y monedas ganadas |

Para ver las tablas con una interfaz gráfica: **HeidiSQL** (viene con MariaDB en Windows), conectando a `127.0.0.1:3306`.

## Capa ORM

Los managers no escriben SQL: usan la librería `edu.upc.dsa.orm`, que lee las clases del modelo por reflexión y genera las consultas.

```mermaid
graph LR
    M[Managers] --> F[FactorySession.abrir]
    F --> SI[SessionImpl]
    SI --> Q[QueryHelper<br/>genera el SQL]
    SI --> O[ObjectHelper<br/>reflexión]
    SI --> C[Conexion] --> DB[(MariaDB)]
```

- **Convención**: tabla = clase en minúsculas con guion bajo (`EntradaInventario` → `entrada_inventario`), columna = nombre del atributo, clave = atributo `id` (autoincremental, `0` = nuevo). Los `enum` se guardan por su nombre.
- **Session**: `guardar`, `obtener`, `listar`, `buscar`, `buscarUno`, `actualizar`, `borrar`, `contar`, `borrarTodo`, `iniciarTransaccion` / `confirmar` / `deshacer`. Se cierra con try-with-resources.
- **Seguridad**: los valores van siempre como `?` (PreparedStatement) y los nombres de columna solo se aceptan si son atributos de la clase.

```java
try (Session session = FactorySession.abrir()) {
    Usuario u = session.guardar(new Usuario(0, "vera", "vera@mail.com", hash, 100)); // u.getId() ya viene puesto
    Usuario vera = session.buscarUno(Usuario.class, "nombre", "vera");
}
```

La usan `UsuarioManagerImpl`, `MuseoManagerImpl` y `PartidaManagerImpl`. `TiendaManagerImpl` todavía usa JDBC directamente (issues #23 y #39).

## Seguridad

- **Contraseñas**: se guardan como hash SHA-256 (`util/Cifrado`), nunca en texto plano. El login cifra la contraseña recibida y compara los hashes.
- **Validación**: nombre, email, contraseña y cantidades se validan en el servidor (`util/Validador`) y también en la web y en Android.
- **Limitación conocida**: la API no tiene tokens de sesión. Las rutas `/usuarios/{id}/...` se fían del `id` de la URL. Por eso, borrar la cuenta pide la contraseña.

## Segundo mínimo: denuncias de abusos

**Enunciado:** notificar un abuso o denuncia desde la app y ver en otra pantalla todas las denuncias.
T1: actividad Android con un formulario. T2: `POST /issue` que recibe la denuncia y `GET` que devuelve un listado con datos *dummy*.

### Qué está implementado
- **Backend** (`services/IssuesService.java`, `dto/IssueTO.java`):
  - `POST /dsaApp/elgolpe/issue` recibe `{ date, title, message, sender }` y la escribe en la consola del servidor (`DENUNCIA RECIBIDA: ...`).
    Si falta el título, el mensaje o quien la envía, responde 400. Si no llega la fecha, pone la de hoy.
  - `GET /dsaApp/elgolpe/issue` devuelve 2 denuncias de ejemplo más las enviadas desde que arrancó el servidor, la más reciente primero.
  - **Sin base de datos**, como pide el enunciado: las enviadas se guardan solo en memoria y se pierden al parar el servidor.
- **Android** (paquete `denuncies`), las dos pantallas llaman a la API con **Retrofit** (`ElGolpeApi.enviarDenuncia` y `getDenuncies`):
  - `DenunciaActivity`: formulario con título y mensaje. La fecha (hoy) y quien la envía (el usuario de la sesión) se ponen solos.
    Comprueba que no haya campos vacíos antes de enviar y muestra los errores del servidor o de conexión.
  - `DenunciesActivity`: lista de todas las denuncias (título, fecha, mensaje y quien la envía), con un botón para crear una nueva.
    Se recarga al volver del formulario, así la denuncia enviada aparece arriba.
  - Acceso desde la pantalla principal: botones **"Notificar una denúncia"** y **"Veure denúncies"**.

### De dónde salen las denuncias de "Veure denúncies"
- **Las 2 de ejemplo** (de `vera` y `nico`) están escritas a mano en `IssuesService.java`. No son usuarios reales: son datos *dummy*.
- **Las que envías desde la app** se añaden a la misma lista.
- **La lista es una sola para todo el servidor**, así que el `GET` las devuelve todas juntas (las de ejemplo y las de cualquier usuario), la última primero.
- Todo está en memoria: al reiniciar el servidor solo quedan las 2 de ejemplo.

### Qué funciona (probado)
- `POST /issue` con todos los campos → 201 y la denuncia aparece en la consola del servidor.
- `POST /issue` sin título → 400.
- `GET /issue` → las de ejemplo y las enviadas, la más reciente primero.
- En el emulador: enviar el formulario vacío marca los dos campos como obligatorios; enviarlo relleno muestra "Denúncia enviada" y la denuncia sale la primera en "Veure denúncies".

### Qué queda pendiente
- Guardar las denuncias en la base de datos (no se pedía: las rutas son *dummy*).
- Una pantalla de administración para revisar o cerrar las denuncias.
- El campo `sender` lo pone la app con el usuario de la sesión; el servidor no lo comprueba (no hay tokens, ver *Seguridad*).

### Cómo probarlo
1. Arrancar el servidor y abrir la app en el emulador.
2. Iniciar sesión → **Notificar una denúncia** → rellenar título y mensaje → **Enviar denúncia**.
3. **Veure denúncies**: la denuncia nueva sale la primera.
4. En la consola del servidor aparece `DENUNCIA RECIBIDA: Issue{...}`.
5. También se puede probar desde Swagger, en el apartado `/elgolpe/issue`.

## Estado del proyecto

### Hecho y funcionando
- **Usuarios**: registro, login, contraseñas cifradas y eliminar la cuenta (web y Android; eliminar, solo en Android).
- **Tienda**: catálogo, compra, inventario y devolución de objetos (web y Android).
- **Museos**: lista y detalle con mapa en la web.
- **Partidas**: guardar el resultado, recompensa en monedas, niveles en orden (el servidor no deja guardar un nivel bloqueado) e historial en el perfil de Android.
- **Ránking**: disponible en la API.
- **Android**: splash, sesión guardada, barra de progreso en las peticiones, perfil con avatar (Glide), historial de partidas y eliminar cuenta.
- **Web**: estilo común, formularios validados y páginas protegidas sin login.
- **Tests**: 48 tests JUnit (managers, ORM, validación y cifrado) contra `elgolpe_test`.

### Pendiente
- Juego en Unity: primera versión jugable (#41).
- Ránking en Android y en la web (#50).
- Lista de museos y detalle en Android (#49).
- `TiendaManager` sobre el ORM, sin SQL fuera del ORM (#23, #39).
- Despliegue en producción en dsa3 (#29): preparado en [`DESPLIEGUE.md`](DESPLIEGUE.md), sin probar en la máquina real.
