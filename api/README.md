# API REST de Master Martini

Backend independiente de la app Android, creado con Spring Boot, Spring Data JPA y MySQL/MariaDB. Expone un CRUD persistente de productos para practicar y demostrar las operaciones HTTP.

## Requisitos

- Java 21 o superior compatible con Spring Boot 4.2.
- Maven 3.6.3 o superior.
- XAMPP con MySQL/MariaDB iniciado.

## Preparar XAMPP

1. Abre el panel de XAMPP e inicia MySQL.
2. Entra a phpMyAdmin y crea una base de datos llamada `martini_db` (collation `utf8mb4_unicode_ci`).
3. Por defecto, la API se conecta a `localhost:3306`, usuario `root` y contraseña vacía, que es la configuración habitual de XAMPP. Si tu instalación tiene otros datos, define las variables `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER` y `DB_PASSWORD`.

## Alternativa local: MariaDB con Docker

Si XAMPP no está disponible en el equipo, se puede usar MariaDB en Docker para desarrollo. Asegúrate de que el puerto `3306` esté libre; no se puede usar a la vez que MySQL de XAMPP en ese mismo puerto.

```bash
docker run -d --name martini-mariadb \\
  -e MARIADB_ALLOW_EMPTY_ROOT_PASSWORD=1 \\
  -e MARIADB_DATABASE=martini_db \\
  -p 3306:3306 mariadb:11
```

Para volver a iniciar el contenedor después de detenerlo: `docker start martini-mariadb`. Para apagarlo: `docker stop martini-mariadb`. No elimines el contenedor si necesitas conservar los datos de prueba.

## Iniciar la API

Desde esta carpeta:

```bash
mvn spring-boot:run
```

La API queda en `http://localhost:8080`. JPA crea las tablas `products` y `events` al iniciar por primera vez y conserva sus datos en la base. La configuración fija el dialecto MariaDB para evitar la autodetección incompatible de Hibernate.

## Endpoints

| Método | Ruta | Acción | Respuesta usual |
|---|---|---|---|
| GET | `/api/productos` | Lista productos | `200 OK` |
| GET | `/api/productos/{id}` | Obtiene un producto | `200 OK` o `404` |
| POST | `/api/productos` | Crea un producto | `201 Created` |
| PUT | `/api/productos/{id}` | Reemplaza sus campos | `200 OK` o `404` |
| DELETE | `/api/productos/{id}` | Elimina el producto | `204 No Content` o `404` |
| GET | `/api/eventos` | Lista eventos | `200 OK` |
| GET | `/api/eventos/{id}` | Obtiene un evento | `200 OK` o `404` |
| POST | `/api/eventos` | Crea un evento | `201 Created` |
| PUT | `/api/eventos/{id}` | Actualiza un evento | `200 OK` o `404` |
| DELETE | `/api/eventos/{id}` | Elimina un evento | `204 No Content` o `404` |
| GET | `/api/meal/search?s={nombre}` | Proxy opcional a TheMealDB | `200 OK` |
| GET | `/api/meal/categories` | Obtiene las categorías de TheMealDB | `200 OK` |
| GET | `/api/meal/filter?c={categoría}` | Filtra recetas por categoría | `200 OK` |
| GET | `/api/meal/random` | Obtiene una receta aleatoria | `200 OK` |
| GET | `/api/meal/lookup?i={id}` | Obtiene el detalle de una receta | `200 OK` |

Las rutas `/api/meal/**` son endpoints opcionales del proxy incluido en Spring; la app Android no los usa actualmente. Android conserva sus GET directos a TheMealDB. Esas rutas no guardan recetas en MySQL; el CRUD persistente corresponde a productos.

La pantalla «Catálogo → Administrar productos» consume las rutas `/api/productos`; «Eventos → Administrar eventos» consume `/api/eventos`. Ambos recursos se guardan en MySQL/MariaDB.

La API se probó localmente con operaciones GET, POST, PUT y DELETE para ambos recursos. Los registros temporales de la verificación se eliminaron al terminar.

El cuerpo para crear o actualizar un producto es JSON:

```json
{
  "name": "Cobertura de chocolate",
  "category": "Chocolatería",
  "description": "Cobertura semiamarga para pastelería",
  "price": 5990,
  "stock": 12
}
```

Para eventos, el formato es:

```json
{
  "title": "Taller de chocolatería",
  "eventDate": "15 de noviembre",
  "location": "Santiago, Chile",
  "description": "Aprende técnicas para trabajar con chocolate.",
  "availability": "Cupos disponibles"
}
```

## Probar con curl

Crear:

```bash
curl -i -X POST http://localhost:8080/api/productos \
  -H "Content-Type: application/json" \
  -d '{"name":"Cobertura de chocolate","category":"Chocolatería","description":"Cobertura semiamarga","price":5990,"stock":12}'
```

Leer:

```bash
curl http://localhost:8080/api/productos
curl http://localhost:8080/api/productos/1
```

Actualizar:

```bash
curl -i -X PUT http://localhost:8080/api/productos/1 \
  -H "Content-Type: application/json" \
  -d '{"name":"Cobertura bitter","category":"Chocolatería","description":"70% cacao","price":6490,"stock":8}'
```

Eliminar:

```bash
curl -i -X DELETE http://localhost:8080/api/productos/1
```

Validaciones: nombre y categoría obligatorios; precio y stock deben ser mayores o iguales a cero. Los errores de validación responden con HTTP 400.

## Consumir desde Android

Las pantallas «Catálogo → Administrar productos» y «Eventos → Administrar eventos» usan Retrofit (`SpringApiClient`) para llamar a sus CRUD. En el emulador, la URL base es `http://10.0.2.2:8080/`; para un teléfono físico, configura en `SpringApiClient.kt` la IP local del computador y conecta ambos dispositivos a la misma red. `localhost` dentro de Android apunta al propio teléfono/emulador.

Los GET de recetas usan otro Retrofit (`ApiClient`) con base URL `https://www.themealdb.com/` y no dependen de Spring Boot. La variante debug permite el HTTP local requerido para el CRUD; la variante release no habilita tráfico HTTP sin cifrar. Para distribuir la app, despliega Spring Boot con HTTPS y configura esa URL en el cliente.

### Si el emulador no alcanza `10.0.2.2`

En algunos entornos macOS, el emulador puede agotar el tiempo al intentar conectarse al host. Como alternativa de diagnóstico, crea un túnel:

```bash
adb reverse tcp:8080 tcp:8080
```

Para comprobarlo, cambia temporalmente `SpringApiClient.BASE_URL` a `http://127.0.0.1:8080/`, instala/ejecuta la variante debug y luego devuelve la URL a `http://10.0.2.2:8080/`. La conexión por túnel se comprobó mostrando un producto de MariaDB en la pantalla Android. No generes ni entregues el APK con la URL temporal a `127.0.0.1`; el emulador requiere que el túnel ADB siga activo.
