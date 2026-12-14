# Guía de estudio para la evaluación — Master Martini

## 1. ¿Qué hace la aplicación?

**Master Martini** es una app Android de demostración para personas relacionadas con la pastelería y la gastronomía. Permite registrar una cuenta local, elegir intereses y explorar contenidos, recetas y eventos. También ofrece una sección de recetas del mundo que consulta una API pública.

Tecnologías principales:

- Kotlin y Jetpack Compose.
- Material 3 para la interfaz.
- Navigation Compose para cambiar de pantalla.
- MVVM con ViewModels y estado observable mediante StateFlow.
- DataStore Preferences para persistencia local.
- Retrofit y OkHttp para llamadas HTTP.
- TheMealDB como API externa de recetas.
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

## 4. Puntos de la pauta

| Punto | Estado actual |
|---|---|
| Diseño visual funcional con Material 3 | Implementado con Jetpack Compose y componentes Material 3. |
| Formularios validados | Implementados para registro, acceso y edición del perfil. Se valida correo, teléfono, RUT, dirección y contraseña. |
| Navegación fluida | Implementada con Navigation Compose entre bienvenida, acceso, registro, intereses, Inicio, catálogo, recetas, eventos, detalles y perfil. |
| Gestión de estado | Implementada mediante ViewModels y StateFlow observado por Compose. |
| Almacenamiento local | Implementado con DataStore para cuenta, sesión, intereses y preferencia de texto grande. |
| Consumo de APIs externas | Implementado con Retrofit para TheMealDB; incluye búsqueda, categorías, receta aleatoria y consulta de detalle. |
| Conexión con microservicios en Spring Boot | **Pendiente.** Este repositorio no contiene un backend Spring Boot. Los datos del usuario se guardan localmente. TheMealDB es un servicio externo, no un microservicio propio. |
| Pruebas unitarias | **Pendientes como cobertura real.** Los archivos presentes son ejemplos iniciales (una suma y una comprobación del contexto); no prueban validaciones ni flujos principales. |
| Generación de APK firmado | **Preparación parcial.** Gradle admite configurar firma, pero solo está la plantilla keystore.properties.example; no se encontró llave .jks, configuración real ni APK en el repositorio. |
| Documentación técnica | README disponible con tecnologías, funcionalidades, endpoints y pasos para ejecutar. Esta guía resume el funcionamiento y las brechas respecto de la pauta. |

La compilación Kotlin y la tarea lintDebug finalizaron correctamente durante la revisión. Esto confirma que el proyecto compila y pasa esa tarea de análisis; no equivale a probar todos los flujos ni a demostrar que exista un APK firmado.

## 5. Qué falta para completar toda la pauta

1. Crear un backend Spring Boot y conectarlo a una base de datos.
2. Definir endpoints propios, por ejemplo registro e inicio de sesión, y conectarlos desde Android con Retrofit.
3. Agregar pruebas unitarias para validaciones y lógica de ViewModels/repositorios.
4. Generar una llave propia y un APK release firmado.
5. Mantener la llave y sus contraseñas privadas; no subirlas al repositorio.

## 6. Guion breve para la defensa

> “Master Martini es una app Android desarrollada con Kotlin, Jetpack Compose y Material 3. La navegación entre pantallas se realiza con Navigation Compose. Los ViewModels gestionan el estado con StateFlow y se comunican con repositorios. Los datos de usuario, sesión e intereses se guardan localmente con DataStore. Para recetas externas usamos Retrofit y TheMealDB, y las imágenes se cargan con Coil. La versión actual todavía no incluye un backend propio en Spring Boot y su cobertura de pruebas unitarias está pendiente.”

## 7. Preguntas que podrían hacer

**¿Dónde se guardan los usuarios?**  
En DataStore Preferences, dentro del almacenamiento local de la aplicación. No se envían a un servidor propio.

**¿Para qué se usa Retrofit?**  
Para llamar endpoints HTTP de TheMealDB y convertir las respuestas JSON en objetos que la app puede usar.

**¿TheMealDB es el backend Spring Boot del proyecto?**  
No. Es una API pública externa que entrega recetas. El repositorio no contiene un backend propio en Spring Boot.

**¿Qué pasa si no hay internet?**  
La sección de recetas externas puede mostrar un error y permite reintentar. Los datos locales de demostración y la información guardada en el dispositivo no dependen de esa API.

**¿Las pruebas actuales verifican el registro?**  
No. Las pruebas que están en el repositorio son plantillas de ejemplo; se deben agregar pruebas específicas de validación y lógica de negocio.

## 8. Archivos clave

- app/src/main/java/com/example/ev2_master_martini/navigation/AppNavHost.kt: flujo de navegación.
- app/src/main/java/com/example/ev2_master_martini/data/UserRepository.kt: persistencia local con DataStore.
- app/src/main/java/com/example/ev2_master_martini/domain/UserValidator.kt: validaciones de cuenta.
- app/src/main/java/com/example/ev2_master_martini/data/remote/ApiClient.kt: configuración de Retrofit y URL base.
- app/src/main/java/com/example/ev2_master_martini/data/remote/MealApiService.kt: endpoints de TheMealDB.
- app/src/main/java/com/example/ev2_master_martini/data/InspirationRepository.kt: conversión y acceso a recetas remotas.
- app/build.gradle.kts: dependencias y configuración de firma release.
- README.md: documentación del proyecto.

## 9. Cómo funciona la conexión con TheMealDB

### Idea general

La app no consulta una base de datos propia para las recetas. Se conecta por internet a TheMealDB, recibe datos en formato JSON y los presenta como tarjetas y detalles.

    Compose → ViewModel → Repositorio → Retrofit/OkHttp → TheMealDB
    Compose ← StateFlow ← ViewModel ← modelo de receta ← JSON

The URL base está en ApiClient.kt: https://www.themealdb.com/. MealApiService.kt declara las rutas y parámetros. No se requiere una cuenta ni API key para estas llamadas públicas.

### Ejemplo: buscar “chocolate”

1. En Inicio, la persona escribe “chocolate” en InspirationSection y pulsa Buscar.
2. La pantalla llama la función recibida como onSearch; AppNavHost la conectó con InspirationViewModel.search().
3. El ViewModel toma el texto, actualiza su estado a “cargando” y llama a InspirationRepository.searchByName().
4. El repositorio llama a MealApiService.searchByName(). Retrofit construye la solicitud:
   
       GET https://www.themealdb.com/api/json/v1/1/search.php?s=chocolate

5. OkHttp realiza la llamada HTTP. ApiClient configura Retrofit, el convertidor JSON y límites de espera de conexión y lectura de 20 segundos. Los interceptores permiten registrar respuestas.
6. TheMealDB responde con JSON. kotlinx.serialization lo convierte a MealResponseDto y MealDto, clases que representan la estructura recibida.
7. InspirationRepository transforma cada DTO a InspirationRecipe, que es el modelo simple que usa la app. En el detalle también combina los campos numerados de ingredientes y medidas.
8. El repositorio entrega el resultado al ViewModel. Si salió bien, el ViewModel actualiza el StateFlow con recetas y quita el estado de carga; si falla, publica un mensaje de error.
9. Compose observa ese StateFlow y actualiza la pantalla. Coil descarga y muestra las imágenes indicadas por thumbnailUrl.

Las funciones de red son suspend y se llaman dentro de viewModelScope: la espera de la respuesta no se realiza directamente en la interfaz.

### Acciones y endpoints

| Acción | Endpoint |
|---|---|
| Carga inicial de recetas | GET api/json/v1/1/search.php?s=chocolate |
| Buscar por nombre | GET api/json/v1/1/search.php?s={texto} |
| Obtener categorías | GET api/json/v1/1/categories.php |
| Filtrar por categoría | GET api/json/v1/1/filter.php?c={categoría} |
| Receta aleatoria | GET api/json/v1/1/random.php |
| Cargar detalle por ID | GET api/json/v1/1/lookup.php?i={id} |

Los endpoints están en MealApiService.kt. @GET declara una ruta GET y @Query agrega un parámetro a la URL. En la carga inicial, InspirationViewModel solicita categorías y recetas de chocolate.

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
“No. La llamada actual va directamente desde Android a TheMealDB. No hay un backend Spring Boot propio en este repositorio.”

### Demostración rápida

1. En Inicio, busca una receta y muestra el indicador de carga y los resultados.
2. Abre la consola para mostrar endpoint, código HTTP y duración.
3. Filtra por categoría.
4. Abre una tarjeta y explica que se usa su ID para pedir el detalle.
5. Aclara que es una API pública externa; la cuenta e intereses, en cambio, se guardan localmente con DataStore.
