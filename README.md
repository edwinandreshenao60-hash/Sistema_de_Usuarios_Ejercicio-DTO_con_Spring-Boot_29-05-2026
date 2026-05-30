# Sistema de Gestión de Usuarios — Patrón DTO con Spring Boot

## Descripción general

Este proyecto fue elaborado en el entorno de desarrollo Eclipse como parte del taller sobre el patrón DTO (Data Transfer Object) trabajado en el programa de Análisis y Desarrollo de Software del SENA. El sistema consiste en una API REST construida con Java, Spring Boot, Spring Data JPA y MySQL, cuyo objetivo es demostrar cómo el patrón DTO controla la información que sale del sistema, evitando que datos sensibles como contraseñas lleguen al cliente.

## Entorno de desarrollo

Este proyecto fue elaborado en el entorno de Eclipse IDE. La configuración del proyecto, la creación de los paquetes, las clases Java y la conexión a la base de datos fueron realizadas directamente desde Eclipse, siguiendo la estructura generada por Spring Initializr para proyectos Maven.

## Tecnologías utilizadas

- Java 17
- Spring Boot 4.0.6
- Spring Web
- Spring Data JPA
- MySQL
- Maven
- Eclipse IDE
- Postman (para probar la API)

## Situación planteada

Una empresa necesita un sistema básico de gestión de usuarios. El sistema almacena el nombre, el correo, la contraseña y el rol de cada usuario. Sin embargo, por motivos de seguridad, la contraseña no debe aparecer en ninguna respuesta del sistema. Para resolver este problema se implementó el patrón DTO.

## Estructura del proyecto

```
sistemadto/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/sena/sistemadto/
│   │   │       ├── SistemadtoApplication.java
│   │   │       ├── entidad/
│   │   │       │   └── Usuario.java
│   │   │       ├── dto/
│   │   │       │   └── UsuarioDTO.java
│   │   │       ├── repositorio/
│   │   │       │   └── UsuarioRepositorio.java
│   │   │       ├── servicio/
│   │   │       │   └── UsuarioServicio.java
│   │   │       └── controlador/
│   │   │           └── UsuarioControlador.java
│   │   └── resources/
│   │       └── application.properties
└── pom.xml
```

## Identificación de las capas

### Entidad — `Usuario.java`

La entidad representa la estructura completa del usuario tal como se guarda en la base de datos. Contiene todos los campos: id, nombre, correo, password y rol. Esta clase está anotada con `@Entity` para que Spring Data JPA la reconozca como una tabla en la base de datos.

### DTO — `UsuarioDTO.java`

El DTO es un objeto sencillo que solo contiene los campos que se desean mostrar al cliente: nombre, correo y rol. No tiene ninguna anotación de persistencia porque no representa una tabla en la base de datos; su único trabajo es transportar información de forma controlada.

### Repositorio — `UsuarioRepositorio.java`

El repositorio es la capa que se comunica directamente con la base de datos. Extiende `JpaRepository`, lo que le da acceso automático a métodos como `save()` para guardar y `findAll()` para consultar todos los registros, sin necesidad de escribir SQL manualmente.

### Servicio — `UsuarioServicio.java`

El servicio es la capa que contiene la lógica del sistema. Aquí se realiza la conversión de entidad a DTO: se obtiene la lista completa de usuarios desde el repositorio y se recorre para construir objetos DTO copiando únicamente los campos permitidos.

### Controlador — `UsuarioControlador.java`

El controlador es el punto de entrada de la API. Está anotado con `@RestController` y expone dos rutas: una para registrar usuarios (POST) y otra para listarlos (GET). El controlador no trabaja directamente con la base de datos; delega esa responsabilidad al servicio.

## Flujo del sistema

**Paso 1 — El cliente realiza una petición:**
Desde Postman se envía una petición GET a `http://localhost:8080/usuarios`.

**Paso 2 — El Controlador recibe los datos:**
Spring detecta la ruta y le da el control al método `listar()` del `UsuarioControlador`.

**Paso 3 — El DTO transporta la información:**
El Servicio construye objetos `UsuarioDTO` recorriendo la lista de entidades, copiando solo nombre, correo y rol.

**Paso 4 — El Servicio procesa la lógica:**
`UsuarioServicio` convierte cada `Usuario` en `UsuarioDTO` y devuelve la lista al Controlador.

**Paso 5 — El Repositorio interactúa con la base de datos:**
`UsuarioRepositorio` consulta la tabla en MySQL y devuelve la lista completa de entidades.

**Paso 6 — El sistema retorna otro DTO como respuesta:**
El Controlador devuelve la lista de `UsuarioDTO` como JSON al cliente, sin ningún campo sensible.

## Evidencias del funcionamiento del sistema

A continuación se muestran las capturas de pantalla que evidencian el correcto funcionamiento de la API en Postman.

### Registro de usuario — POST /usuarios

Al enviar una petición POST con el cuerpo en JSON, el sistema registra el usuario en la base de datos y retorna la entidad completa como confirmación del registro.

![Registro de usuario](docs/captura-post.png)

### Listado de usuarios — GET /usuarios

Al enviar una petición GET, el sistema retorna únicamente los campos nombre, correo y rol. La contraseña no aparece en ningún momento gracias al DTO.

![Listado de usuarios sin contraseña](docs/captura-get.png)

## Actividad de reflexión

### 1. ¿Qué problema soluciona el patrón DTO?

Ya analizando detalladamente el flujo del sistema, se puede entender que el patrón DTO soluciona el problema de exponer información que no debería salir del sistema. Cuando una aplicación retorna directamente la entidad al cliente, todos los campos viajan en la respuesta, incluyendo datos sensibles como contraseñas, precios internos o información privada del negocio. El DTO actúa como un filtro que controla exactamente qué información puede llegar al cliente y qué información debe quedarse dentro del sistema.

### 2. ¿Por qué no es recomendable retornar entidades directamente?

No es recomendable retornar entidades directamente porque estas representan la estructura completa de la base de datos, con todos sus campos sin excepción. En este proyecto, si el controlador retornara la entidad `Usuario` directamente, el cliente recibiría también el campo `password` en cada respuesta, lo que representa un riesgo de seguridad importante. Además, al exponer la estructura de la entidad se genera un acoplamiento entre la base de datos y el cliente, lo que significa que cualquier cambio en la entidad afectaría directamente la respuesta de la API.

### 3. ¿Qué diferencias existen entre una Entity y un DTO?

La entidad representa la estructura de datos tal como existe en la base de datos. Está anotada con `@Entity`, tiene un identificador `@Id` y todos sus campos corresponden a columnas en la tabla. El DTO, en cambio, es un objeto más sencillo que no tiene ninguna relación con la base de datos; solo contiene los campos que se desean transferir al cliente. En este proyecto la entidad `Usuario` tiene cinco campos incluida la contraseña, mientras que el `UsuarioDTO` solo tiene tres campos y nunca incluye la contraseña.

### 4. ¿Cómo se relaciona el DTO con el patrón MVC?

El DTO complementa el patrón MVC agregando una capa de control sobre la información que viaja entre las capas del sistema. En el patrón MVC tradicional el flujo es: Cliente -> Controlador -> Servicio -> Repositorio -> Base de Datos. Con el DTO ese flujo se convierte en: Cliente -> Controlador -> DTO -> Servicio -> Repositorio -> Base de Datos. De esta forma el DTO actúa como intermediario que decide qué información puede salir del sistema y qué información debe protegerse, mejorando tanto la seguridad como el desacoplamiento entre las capas.

### 5. ¿Qué ventajas aporta el DTO en APIs REST?

El DTO aporta varias ventajas importantes en APIs REST. Protege la información sensible, ya que permite decidir exactamente qué campos aparecen en cada respuesta. Reduce la cantidad de datos enviados por la red, porque el cliente solo recibe lo que necesita. Desacopla la estructura de la base de datos del formato de respuesta de la API, lo que significa que si la entidad cambia no necesariamente cambia la respuesta que recibe el cliente. Finalmente mejora el mantenimiento del sistema porque cada capa tiene una responsabilidad clara y separada.

## Conclusión

El desarrollo de este proyecto permitió ver de manera práctica cómo el patrón DTO resuelve un problema real de seguridad. Sin este patrón, la contraseña de cada usuario viajaría en cada respuesta de la API, lo que representa un riesgo inaceptable en cualquier sistema real.

Ya analizando detalladamente el flujo del sistema, se puede concluir que cada capa cumplió exactamente con su responsabilidad: la entidad `Usuario` almacena los datos completos en la base de datos, el `UsuarioDTO` controla qué información sale al cliente, el `UsuarioServicio` realiza la conversión entre ambos, el `UsuarioRepositorio` interactúa con MySQL, y el `UsuarioControlador` coordina todo el flujo desde la petición hasta la respuesta. Esa separación es precisamente lo que hace que el sistema sea seguro, organizado y fácil de mantener.
