# Kata 3 - Cliente HTTP y JSON con Gson

Ingeniería de Software 2 (ULPGC)

Vídeo: https://youtu.be/FV1lNX_IXxc

## Objetivo

Hacer una petición GET a un servicio web con `HttpClient`, convertir la respuesta en objetos
Java con Gson y escribir con Gson un JSON transformado en un fichero UTF-8.

## Cómo ejecutarlo

Requisitos: JDK 25 y Maven. Dependencias: Gson 2.15.0 y JUnit 5 (solo para tests).

Desde IntelliJ se ejecuta `Main` con `Shift+F10`, y los tests con clic derecho en
`src/test/java` → Run 'All Tests'. Hace falta conexión a internet para el `Main`, pero no
para los tests.

El resultado se guarda en `output/users.json` (ignorado en Git).

## Servicio consultado

```
GET https://randomuser.me/api/?results=20&seed=ulpgc&inc=gender,name,location,nat
```

Devuelve 20 usuarios aleatorios. Con `seed=ulpgc` siempre devuelve los mismos, así que el
resultado se puede repetir y comparar. Se usan estos campos de cada usuario:

```json
{"results": [
  {"gender": "female",
   "name": {"title": "Miss", "first": "Lorraine", "last": "Kelly"},
   "location": {"city": "York", "country": "United States"},
   "nat": "US"},
  ...
]}
```

Salida que genera el `Main` (usuarios por país):

```json
{
  "countries": {
    "Australia": 1, "Denmark": 1, "Finland": 1, "France": 2, "Germany": 2,
    "India": 1, "Iran": 1, "Ireland": 1, "Netherlands": 3, "New Zealand": 1,
    "Spain": 1, "Switzerland": 1, "Turkey": 2, "Ukraine": 1, "United States": 1
  },
  "total": 20
}
```

Los países salen en otro orden porque se guardan en un `HashMap`, pero los valores son estos.

## Clases

- `dto/RandomUserResponse`, `User`, `Name`, `Location`: records con los campos de la respuesta
  que se usan.
- `api/UserReader`: interfaz con `fetchUsers()`.
- `api/RandomUserClient`: todo lo de HTTP. Hace el GET con timeout, comprueba que el código sea
  200 y convierte el cuerpo con Gson. Si no es 200 lanza una `IOException`, y si el JSON no es
  válido o no tiene `results`, una `JsonParseException`.
- `summary/CountrySummarizer`: recorre los usuarios, salta los que no tienen país y cuenta
  cuántos hay de cada uno. Devuelve un `CountrySummary`.
- `io/JsonSummaryWriter`: escribe el resumen con Gson en un `OutputStream`, en UTF-8.
- `Main`: tiene la URL, el timeout y el fichero de salida, y une las piezas.

## Repeticiones

Cada repetición está en su rama (`develop-rep1`, `develop-rep2`, `develop-rep3`), con merge a
`develop` y después a `master`. El cliente HTTP es el mismo en las tres; lo que cambia es la
transformación:

1. Nombres completos de todos los usuarios y total.
2. Filtro por género: solo los nombres de las mujeres (`"gender": "female"`, 15 de 20).
3. Cambio de campo: número de usuarios por país en vez de nombres (hecha en el vídeo).

## Comprobaciones

`RandomUserClientTest` levanta un servidor local con `HttpServer` (viene con el JDK) que
responde lo que necesita cada test, sin depender de la API:

- una respuesta conocida, comparando el JSON generado con el esperado
- un error 500 → `IOException` con `Service responded with status 500`
- un cuerpo que no es JSON → `JsonParseException`
- un JSON sin `results` → `JsonParseException`
- un servidor que tarda 2 s con timeout de 500 ms → `HttpTimeoutException`
- el servidor apagado → `ConnectException`

También lo probé a mano cambiando el `Main`:

| Cambio | Salida |
|--------|--------|
| `/api/` → `/apii/` | `Could not get users: java.io.IOException: Service responded with status 404` |
| `randomuser.me` → `randomuserr.me` | `Could not get users: java.net.ConnectException` |
| Timeout de 1 ms | `Could not get users: java.net.http.HttpConnectTimeoutException: HTTP connect timed out` |
