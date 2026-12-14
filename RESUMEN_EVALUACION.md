# Guía de estudio para la evaluación — Master Martini

## 1. ¿Qué hace la aplicación?

**Master Martini** es una app Android de demostración para personas relacionadas con la pastelería y la gastronomía. Permite registrar una cuenta local, elegir intereses y explorar contenidos, recetas y eventos. También ofrece una sección de recetas del mundo que consulta una API pública.

Tecnologías principales:

- Kotlin y Jetpack Compose.
- Material 3 para la interfaz.
- Navigation Compose para cambiar de pantalla.
- MVVM con ViewModels y estado observable mediante StateFlow.
- DataStore Preferences para persistencia local.
- Retrofit y OkHttp con dos clientes: TheMealDB para recetas y Spring Boot para los CRUD.
- Spring Boot, Spring Data JPA y MySQL/MariaDB de XAMPP para productos y eventos.
- Coil para cargar imágenes remotas.
- Media3 para contenido audiovisual.

## 2. Recorrido básico de la app

1. **Bienvenida:** se muestra la pantalla inicial.
2. **Acceso:** el usuario puede iniciar sesión o ir al registro.
3. **Registro:** se ingresan datos personales, contacto y contraseña. Los campos se validan antes de guardar.
4. **Guardado local:** la cuenta se guarda en DataStore en el dispositivo.
5. **Intereses:** se escoge el tipo y tamaño del negocio y las categorías de contenido preferidas.
6. **Inicio:** aparecen recomendaciones y accesos al catálogo, eventos, recetas y perfil.
7. **Inspiración:** la app consulta TheMealDB para buscar recetas, filtrar por categoría, elegir una receta aleatoria y abrir su detalle.
8. **Perfil:** se pueden editar datos e intereses, cambiar la preferencia de texto grande y cerrar la sesión.

Al volver a abrir la app, se lee el estado de sesión guardado y se decide si mostrar Inicio, el cuestionario de intereses o el acceso.

## 3. ¿Cómo está organizada?

El flujo principal sigue esta estructura:

    Pantalla Compose → ViewModel → Repositorio → DataStore o API
           ↑               ↓
           └────── estado observable (StateFlow)

- **UI (ui/screens, ui/components):** dibuja pantallas y envía eventos, como pulsar “Iniciar sesión”.
- **ViewModel (viewmodel):** valida o coordina acciones y publica el estado de la pantalla.
- **Repositorio (data):** oculta de dónde vienen los datos: almacenamiento local o API.
- **Modelos (model):** representan los datos y estados de UI.
- **Dominio (domain):** contiene validaciones reutilizables.
- **Contenedor (AppContainer):** crea repositorios para que los ViewModels reciban sus dependencias.

Por ejemplo, para buscar una receta:

    InspirationSection
      → InspirationViewModel
      → InspirationRepository
      → MealApiService (Retrofit)
      → TheMealDB
      → JSON convertido a DTO
      → modelo InspirationRecipe
      → StateFlow
      → Compose actualiza resultados

## 4. Requisitos del examen y estado del proyecto

| Requisito del examen | Estado y evidencia |
|---|---|
| Diseño visual estructurado y navegación coherente | Implementado con Jetpack Compose, Material 3 y Navigation Compose. Se puede recorrer bienvenida, acceso, registro, Inicio, catálogo, eventos, recetas, perfil y administración. |
| Validación de formularios con retroalimentación por campo | Registro y perfil muestran errores junto a sus campos. Los formularios CRUD de productos y eventos también indican los campos inválidos. |
| Gestión de estado y separación de lógica e interfaz | Implementadas con ViewModels, StateFlow, repositorios y servicios; los composables emiten eventos y representan el estado recibido. |
| Animaciones funcionales y respuestas dinámicas | Hay transiciones entre destinos y animaciones de contenido; formularios y llamadas muestran estados de carga, éxito y error. |
| Consumo de APIs externas e integración con recursos nativos | Retrofit consulta TheMealDB directamente. La app también usa cámara y acciones nativas de llamada/correo. |
| Conexión con microservicios desarrollados en Spring Boot | Implementada localmente: Android consume CRUD de productos y eventos. Spring Boot guarda los datos en MySQL/MariaDB de XAMPP. |
| Principios de programación orientada a objetos | Aplicados mediante entidades, DTOs, interfaces de servicio, repositorios, servicios Spring, ViewModels y separación de responsabilidades. |
| Ejecución de pruebas unitarias y validación de resultados | Ejecutado el 14-12-2026 con `bash gradlew :app:testDebugUnitTest`: 27 pruebas, 0 fallidas y 0 omitidas (`BUILD SUCCESSFUL`). Reporte HTML en `app/build/reports/tests/testDebugUnitTest/index.html`. |
| Generación del APK firmado y documentación técnica | APK release generado en `app/build/outputs/apk/release/app-release.apk` y verificado con `apksigner` (firma v2, un certificado RSA 2048). Instrucciones actualizadas en README y `api/README.md`; llave y credenciales quedan excluidas de Git. |

La API Spring Boot se inició con MariaDB local en Docker porque el XAMPP instalado en este Mac no puede ejecutar sus binarios («Bad CPU type in executable»). Se verificaron GET, POST, PUT y DELETE para productos y eventos desde el computador, con respuestas HTTP 200/201/204. También se comprobó que Android muestra el producto servido por la API usando `adb reverse` y una URL temporal local; luego se eliminó el registro de prueba. La URL estándar `10.0.2.2` se restauró en el código.

## 5. Pendientes (sin incluir la presentación)

1. Probar la conexión desde un teléfono físico: configurar en `SpringApiClient.kt` la IP LAN del computador y mantener ambos equipos en la misma red.
2. Si se requiere usar el APK fuera de la red local, desplegar Spring Boot en un servidor con HTTPS y cambiar la URL de producción; el APK actual apunta al backend local del emulador.
3. La presentación queda fuera de este trabajo, según la instrucción del usuario; usar la plantilla oficial `Hito3_DSY1105_Aplicaciones_Moviles.pptx` por separado.

**Nota del emulador de este Mac:** `10.0.2.2:8080` agotó el tiempo de espera. La guía `api/README.md` incluye la alternativa de diagnóstico con `adb reverse tcp:8080 tcp:8080` y explica restaurar la URL estándar antes de generar el APK.

## 6. Guion breve para la defensa

> “Master Martini está desarrollada con Kotlin, Jetpack Compose y Material 3. ViewModels y StateFlow separan la interfaz de la lógica. El registro y el perfil validan los datos por campo. TheMealDB provee las recetas; Spring Boot ofrece CRUD de productos y eventos persistido en MySQL/MariaDB. También usamos recursos nativos como cámara, teléfono y correo. Para demostrar la pauta, ejecuto las pruebas unitarias y muestro su resultado; el APK release se genera firmado.”

## 7. Preguntas que podrían hacer

**¿Dónde se guardan los usuarios?**  
En DataStore Preferences, dentro del almacenamiento local de la aplicación. No se envían a un servidor propio.

**¿Para qué se usa Retrofit?**  
La app tiene dos servicios Retrofit: uno consulta directamente TheMealDB; el otro ejecuta los CRUD de productos y eventos contra Spring Boot.

**¿Qué hace Spring Boot en este proyecto?**  
Expone los CRUD de productos y eventos y guarda sus datos en MySQL/MariaDB. Se inicia en el computador mientras se usa la app en el emulador o en un teléfono conectado a la misma red.

**¿Qué pasa si no hay internet?**  
La sección de recetas externas puede mostrar un error y permite reintentar. Los datos locales de demostración y la información guardada en el dispositivo no dependen de esa API.

**¿Las pruebas actuales verifican todo el CRUD?**  
No necesariamente. Hay pruebas unitarias para validaciones y utilidades; la comunicación con Spring y las operaciones CRUD deben probarse también con el backend y la base de datos activos.

## 8. Archivos clave

- app/src/main/java/com/example/ev2_master_martini/navigation/AppNavHost.kt: flujo de navegación.
- app/src/main/java/com/example/ev2_master_martini/data/UserRepository.kt: persistencia local con DataStore.
- app/src/main/java/com/example/ev2_master_martini/domain/UserValidator.kt: validaciones de cuenta.
- app/src/main/java/com/example/ev2_master_martini/data/remote/ApiClient.kt y MealApiService.kt: cliente y endpoints directos de TheMealDB.
- app/src/main/java/com/example/ev2_master_martini/data/remote/SpringApiClient.kt, ProductApiService.kt y EventApiService.kt: cliente y endpoints Retrofit.
- app/src/main/java/com/example/ev2_master_martini/data/ProductsRepository.kt y viewmodel/ProductsViewModel.kt: CRUD de productos.
- app/src/main/java/com/example/ev2_master_martini/data/EventsApiRepository.kt y viewmodel/EventManagementViewModel.kt: CRUD de eventos.
- app/src/main/java/com/example/ev2_master_martini/ui/screens/ProductsScreen.kt y EventManagementScreen.kt: pantallas CRUD.
- api/src/main/java/cl/duoc/mastermartini/api/controller/ProductController.java y EventController.java: endpoints Spring Boot.
- app/build.gradle.kts: dependencias y configuración de firma release.
- README.md y api/README.md: documentación de ejecución y endpoints.

## 9. Cómo funciona la conexión con TheMealDB

### Idea general

La app consulta directamente TheMealDB por HTTPS para buscar recetas. El servicio Spring Boot se usa por separado para el CRUD de productos.

    Recetas: Compose → ViewModel → InspirationRepository → ApiClient/Retrofit → TheMealDB
    Productos: Compose → ProductsViewModel → ProductsRepository → SpringApiClient/Retrofit → Spring Boot → MySQL/MariaDB

La URL base de recetas está en `ApiClient.kt`: `https://www.themealdb.com/`. La URL del CRUD está en `SpringApiClient.kt`: `http://10.0.2.2:8080/` para el emulador. TheMealDB no requiere API key para estas consultas públicas.

### Ejemplo: buscar “chocolate”

1. En Inicio, la persona escribe “chocolate” en InspirationSection y pulsa Buscar.
2. La pantalla llama la función recibida como onSearch; AppNavHost la conectó con InspirationViewModel.search().
3. El ViewModel toma el texto, actualiza su estado a “cargando” y llama a InspirationRepository.searchByName().
4. El repositorio llama a MealApiService.searchByName(). Retrofit construye la solicitud:
   
       GET https://www.themealdb.com/api/json/v1/1/search.php?s=chocolate

5. OkHttp realiza la llamada HTTPS directa a TheMealDB.
6. La API responde con JSON. kotlinx.serialization lo convierte a MealResponseDto y MealDto, clases que representan la estructura recibida.
7. InspirationRepository transforma cada DTO a InspirationRecipe, que es el modelo simple que usa la app. En el detalle también combina los campos numerados de ingredientes y medidas.
8. El repositorio entrega el resultado al ViewModel. Si salió bien, el ViewModel actualiza el StateFlow con recetas y quita el estado de carga; si falla, publica un mensaje de error.
9. Compose observa ese StateFlow y actualiza la pantalla. Coil descarga y muestra las imágenes indicadas por thumbnailUrl.

Las funciones de red son suspend y se llaman dentro de viewModelScope: la espera de la respuesta no se realiza directamente en la interfaz.

### Acciones y endpoints

| Acción | Solicitud directa a TheMealDB |
|---|---|
| Carga inicial de recetas | `GET /api/json/v1/1/search.php?s=chocolate` |
| Buscar por nombre | `GET /api/json/v1/1/search.php?s={texto}` |
| Obtener categorías | `GET /api/json/v1/1/categories.php` |
| Filtrar por categoría | `GET /api/json/v1/1/filter.php?c={categoría}` |
| Receta aleatoria | `GET /api/json/v1/1/random.php` |
| Cargar detalle por ID | `GET /api/json/v1/1/lookup.php?i={id}` |

Las rutas están en `MealApiService.kt`; `@GET` declara cada ruta y `@Query` agrega parámetros. En la carga inicial, InspirationViewModel solicita categorías y recetas de chocolate.

### Cómo se abre una receta

Al tocar una tarjeta, la navegación pasa el ID de TheMealDB a la ruta de detalle. AppNavHost llama a InspirationDetailViewModel.load(id). Este pide los datos al repositorio, que consulta lookup.php. La pantalla muestra carga, error con opción de reintento, o el detalle con imagen, nombre, categoría, origen, ingredientes y preparación. Si viene un enlace de YouTube, también ofrece abrirlo.

### Consola de red

NetworkLogInterceptor mide el tiempo y guarda método, URL, código HTTP y hora de las respuestas en NetworkLogStore. Este mantiene hasta 50 llamadas recientes como StateFlow; la consola las muestra. Un código 200 indica que el servidor respondió correctamente. Coil carga imágenes por su cuenta: esas descargas no son las llamadas de recetas que declara MealApiService.

### Qué responder al profesor

**¿Qué hace Retrofit?**  
“Convierte las funciones de MealApiService en solicitudes HTTP y, con el convertidor JSON, transforma la respuesta en objetos Kotlin.”

**¿Qué hace OkHttp?**  
“Es el cliente HTTP que realiza la conexión. Aquí configura tiempos de espera e interceptores de registro.”

**¿Qué es un DTO?**  
“Es una clase que refleja la estructura del JSON recibido. El repositorio transforma el DTO al modelo InspirationRecipe que usa la interfaz.”

**¿Qué ocurre sin internet?**  
“El repositorio devuelve un error, el ViewModel lo refleja en el estado y la pantalla muestra un mensaje y la opción de reintentar. La sección necesita internet; la cuenta local no.”

**¿La app se conecta a Spring Boot?**  
“Sí. La pantalla Administrar productos usa Retrofit para listar, crear, editar y eliminar productos en el backend Spring Boot, que los guarda en MySQL/MariaDB. Las búsquedas de recetas siguen consultando TheMealDB directamente.”

### Demostración rápida

1. Inicia MySQL en XAMPP y Spring Boot desde `api/`.
2. En Catálogo, abre «Administrar productos» y muestra la lista; crea, edita y elimina un producto.
3. En Inicio, busca una receta, abre la consola y explica que Retrofit consulta TheMealDB directamente.
4. Filtra por categoría y abre una receta para mostrar su detalle.
5. Aclara que los productos están en MySQL/MariaDB, mientras la cuenta e intereses se guardan localmente con DataStore.
