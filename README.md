# Ejercicio Concesionario

Aplicación web desarrollada con **Spring Boot** para la gestión de un concesionario de vehículos. Permite administrar coches, marcas y usuarios mediante una interfaz web y una API REST protegida con autenticación JWT.

## Funcionalidades

* Gestión de coches.
* Gestión de marcas.
* Gestión de usuarios.
* Inicio de sesión con autenticación.
* API REST para coches y marcas.
* Seguridad mediante Spring Security y JWT.
* Persistencia de datos con MySQL y Spring Data JPA.

## Tecnologías utilizadas

* Java
* Spring Boot
* Spring MVC
* Spring Data JPA
* Spring Security
* JWT (JSON Web Token)
* MySQL
* Maven
* HTML / Thymeleaf

## Estructura del proyecto

```
src
├── main
│   ├── java
│   │   ├── controller
│   │   │   ├── mvc
│   │   │   └── api
│   │   ├── service
│   │   ├── repository
│   │   ├── model
│   │   └── config
│   └── resources
│       ├── templates
│       ├── static
│       └── application.properties
└── test
```

## Requisitos

* Java 17 o superior
* Maven
* MySQL

## Base de datos

La aplicación utiliza una base de datos MySQL llamada:

```
spr_concesionario
```

Configuración por defecto:

```
Host: localhost
Puerto: 3306
Usuario: root
Contraseña: 1234
```

Puedes modificar estos datos en:

```
src/main/resources/application.properties
```

## Ejecución

1 . Clonar el repositorio.

```bash
git clone <URL_DEL_REPOSITORIO>
```

2 . Acceder al proyecto.

```bash
cd E001_Concesionario
```

3 . Compilar.

```bash
mvn clean install
```

4 . Ejecutar.

```bash
mvn spring-boot:run
```

También puede ejecutarse directamente desde Eclipse como **Spring Boot App**.

## Seguridad

La aplicación incorpora:

* Spring Security.
* Autenticación mediante JWT.
* Protección de los endpoints de la API.
* Gestión de usuarios.

## API REST

La aplicación dispone de endpoints REST para la gestión de:

* Coches
* Marcas

Estos endpoints pueden consumirse desde aplicaciones externas utilizando autenticación JWT.

## Obtener Token
Se puede obtener de 2 maneras: 

- Petición curl:

curl -v -X POST -H "Content-Type: application/json" -d "{\"username\":\"admin\",\"password\":\"admin\"}" "http://localhost:8080/api/v1/auth/login"

Si las credenciales son correctas, el servidor devolverá un token JWT similar al siguiente:

{
  "token": "eyJhbGciOiJIUzI1NiJ9..."
}

- Petición POST al endpoint de autenticación:

Cabeceras:

Content-Type: application/json

Cuerpo de la petición:

{
  "username": "admin",
  "password": "admin"
}

![POST](src/main/resources/static/img/POST-Auth.png)

## Utilizar Token

Incluye el token recibido en la cabecera Authorize.

![Authorize](src/main/resources/static/img/Auth.png)


## Licencia

MIT License

Copyright (c) 2026 [Janire]

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
