# Master Martini

Aplicación móvil de demostración desarrollada para el ramo **Desarrollo de Aplicaciones Móviles (DSY1105)**. Presenta contenido y recursos para personas relacionadas con la pastelería y la gastronomía: registro local, catálogo de contenidos, recetas, eventos y una sección que consume una **API externa** de recetas.

## Integrantes

**Equipo 12**

- **EDIXON ELIASAF ELIAS VILLAFANE**
- **DANILO ALEJANDRO GONZALEZ ARCE**

## Tecnologías utilizadas

- Kotlin
- Jetpack Compose y Material 3
- Arquitectura MVVM (UI · ViewModel · Repository · dominio)
- Navigation Compose
- StateFlow para observar y actualizar el estado de las pantallas
- DataStore Preferences para la persistencia local
- Media3 para el contenido audiovisual
- **Retrofit + OkHttp + kotlinx.serialization** con clientes separados para TheMealDB y Spring Boot
- **Spring Boot + Spring Data JPA + MySQL/MariaDB (XAMPP)** para el CRUD remoto de productos
- **Coil** para la carga de imágenes remotas

## Funcionalidades implementadas

- Pantalla de bienvenida con transición al flujo de acceso.
- Registro local de una cuenta y pantalla de inicio de sesión.
- Validaciones de campos (correo, contraseña, teléfono chileno con prefijo y RUT), centralizadas en `domain/UserValidator`.
- Persistencia local de la cuenta, los intereses y el estado de sesión con DataStore.
- Mantención de la sesión y cierre de sesión desde el perfil.
- Cuestionario de tipo/tamaño de negocio e intereses de contenido.
- Pantalla de inicio con recomendaciones y eventos de demostración.
- Secciones para explorar contenidos, recetas y eventos, con sus pantallas de detalle.
- Administración de productos desde Catálogo y de eventos desde Eventos: listar, crear, editar y eliminar mediante CRUD Spring Boot.
- Contacto de ventas desde el contenido (llamada y correo mediante recursos nativos).
- Acceso a la cámara para la foto de perfil.
- **Sección "Inspírate con recetas del mundo"** que consume la API externa TheMealDB: buscador, categorías, receta aleatoria y detalle, con imágenes remotas.
- **Consola de red** y chip de estado que evidencian las llamadas a la API (método, endpoint, código y tiempo).
- Preferencia de accesibilidad "Modo texto grande" (contraste correcto en modo claro y oscuro).
- Recursos gráficos y datos de ejemplo incluidos en el proyecto.

El contenido del catálogo, recetas y eventos locales es de demostración. No hay cuentas precargadas: para probar el acceso, primero se debe registrar una cuenta desde la app.

## APIs utilizadas

La app usa dos servicios HTTP independientes:

- **TheMealDB:** Retrofit consulta directamente su API pública HTTPS para buscar recetas, obtener categorías, filtrar, pedir una receta aleatoria y cargar detalles. No requiere API key.
- **Spring Boot:** una segunda instancia de Retrofit consume los CRUD de productos y eventos persistidos en MySQL/MariaDB de XAMPP.

| Servicio | Base URL durante el desarrollo | Uso |
|---|---|---|
| TheMealDB | `https://www.themealdb.com/` | Recetas y categorías |
| Spring Boot | `http://10.0.2.2:8080/` en emulador | CRUD de productos y eventos |

Las consultas de recetas se muestran en la **Consola de red** de la app. La cuenta y preferencias de usuario continúan guardándose localmente con DataStore.

### Ejecutar la API

1. Iniciar MySQL en XAMPP y crear la base de datos `martini_db` en phpMyAdmin.
2. Desde la carpeta `api/`, ejecutar `mvn spring-boot:run`.
3. Abrir «Catálogo» → «Administrar productos» o «Eventos» → «Administrar eventos». El emulador llega al computador con `http://10.0.2.2:8080/`; un teléfono físico requiere configurar la IP local del computador.
4. Los CRUD usan `/api/productos` y `/api/eventos` con métodos GET, POST, PUT y DELETE.

La guía con ejemplos de JSON y configuración está en [api/README.md](api/README.md).

Si XAMPP no está disponible, se puede usar MariaDB local en Docker como alternativa de desarrollo. El comando y la conexión están documentados en `api/README.md`; el microservicio Spring Boot sigue siendo el mismo.

## Pasos para ejecutar

1. Abrir el proyecto en **Android Studio** (versión Compatible con AGP 9.5 / Kotlin 2.2).
2. Sincronizar Gradle.
3. Ejecutar en un emulador o dispositivo con **Android 12 (API 31) o superior**:
   ```
   ./gradlew installDebug
   ```
   o usar el botón **Run** de Android Studio.
4. Registrar una cuenta en la app para acceder al flujo principal.
5. En **Inicio**, usar la sección "Inspírate con recetas del mundo" (requiere conexión a internet).

## Generar el APK firmado

1. Copiar `keystore.properties.example` a `keystore.properties` (raíz del proyecto).
2. Generar la llave `.jks` (raíz del proyecto):
   ```
   keytool -genkeypair -v -keystore mastermartini.jks -alias mastermartini \
     -keyalg RSA -keysize 2048 -validity 10000
   ```
3. Editar `keystore.properties` con la contraseña, el alias y la ruta de la llave.
4. Compilar el APK release firmado:
   ```
   ./gradlew :app:assembleRelease
   ```
   El artefacto queda en `app/build/outputs/apk/release/`.
5. El APK queda en `app/build/outputs/apk/release/app-release.apk`.
6. Conserva `mastermartini.jks` y `keystore.properties` en un respaldo privado. Ambos están excluidos de Git: no subas la llave ni sus contraseñas al repositorio.
7. Para validar la firma, usa `apksigner verify --verbose --print-certs app/build/outputs/apk/release/app-release.apk`.

> Si `keystore.properties` no existe, el proyecto compila sin firma. La configuración de firma se activa automáticamente cuando se crea el archivo local.

## Organización general del código

Código en `app/src/main/java/com/example/ev2_master_martini/`:

- `ui/screens/`: pantallas (incluye `home/InspirationSection.kt` y `InspirationDetailScreen.kt`).
- `ui/components/`: componentes reutilizables (barras, reproductor y `NetworkConsoleSheet`).
- `ui/theme/`: colores, tipografía y tema de Compose.
- `navigation/`: rutas y flujo de navegación.
- `viewmodel/`: estado de pantalla y acciones (incluye `InspirationViewModel` y `InspirationDetailViewModel`).
- `model/`: estados y estructuras de datos.
- `domain/`: validaciones de dominio (`UserValidator`).
- `data/`: repositorios locales (DataStore, catálogo/recetas/eventos) y `data/remote/` (Retrofit, DTOs y cliente HTTP).
- `util/`: utilidades (validación, contraseña y acciones nativas).

## Alcance del proyecto

Prototipo académico para demostrar los contenidos vistos en clases. Los datos de usuario se guardan localmente; el catálogo, las recetas y los eventos locales son datos de ejemplo. Además, se consume la API pública TheMealDB como contenido externo, sin administración remota propia.
