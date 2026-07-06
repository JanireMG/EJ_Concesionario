GUIA DE TESTING - E001_Concesionario
=====================================

## PARTE 0: INICIAR LA APLICACION

1. Abre cmd en: C:\Users\Desarrollo\git\EJ_Concesionario\

2. Ejecuta:
```
mvnw.cmd spring-boot:run
```

3. Espera a ver en consola:
```
✅ Default admin user created: admin/admin
```
(o si ya existe)
```
✅ Admin user already exists
```

4. Confirma que la app está activa:
- La consola debe mostrar: "Tomcat started on port(s): 8080"

---

## PARTE 1: TESTING MVC LOGIN / REGISTRO

### TEST 1.1: Acceder a la página de login (sin auth)
- URL: http://localhost:8080/
- Esperado: 
  ✅ Carga el formulario de login
  ✅ Muestra campos: Usuario, Contraseña
  ✅ Botón "Entrar"

### TEST 1.2: Registrar nuevo usuario (MVC)
- URL: http://localhost:8080/register
- Datos:
  Usuario: test_user
  Contraseña: password123
- Esperado:
  ✅ Aparece mensaje verde: "Usuario registrado correctamente. Inicia sesión."
  ✅ Redirige a login

### TEST 1.3: Login con credenciales correctas (admin/admin por defecto)
- URL: http://localhost:8080/login
- Datos:
  Usuario: admin
  Contraseña: admin
- Esperado:
  ✅ Mensaje verde: "Sesión iniciada"
  ✅ Redirige a /marcas (dashboard)
  ✅ En la sesión está guardado el usuario

### TEST 1.4: Login con credenciales incorrectas
- Datos:
  Usuario: admin
  Contraseña: wrongpassword
- Esperado:
  ✅ Mensaje rojo: "Credenciales inválidas"
  ✅ NO redirige, permanece en login

### TEST 1.5: Registrar usuario que ya existe
- Datos:
  Usuario: admin (ya existe)
  Contraseña: algo
- Esperado:
  ✅ Mensaje rojo: "El nombre de usuario ya existe"
  ✅ Permanece en formulario de registro

---

## PARTE 2: TESTING RUTAS PROTEGIDAS (MVC)

### TEST 2.1: Acceder a /marcas sin login
- URL: http://localhost:8080/marcas (sin sesión activa)
- Esperado:
  ✅ Redirige a /login (protección por sesión)

### TEST 2.2: Acceder a /marcas CON login
- Prerrequisitos: Estés logueado (TEST 1.3)
- URL: http://localhost:8080/marcas
- Esperado:
  ✅ Muestra listado de marcas (vacío o con datos)
  ✅ Botón "Crear nueva marca"

### TEST 2.3: Acceder a /coches sin login
- URL: http://localhost:8080/coches (sin sesión)
- Esperado:
  ✅ Redirige a /login

### TEST 2.4: Acceder a /coches CON login
- Prerrequisitos: Estés logueado
- URL: http://localhost:8080/coches
- Esperado:
  ✅ Muestra listado de coches (vacío o con datos)

---

## PARTE 3: TESTING PANEL DE ADMINISTRACION DE USUARIOS

### TEST 3.1: Acceder a /usuarios sin ser ADMIN
- Datos:
  1. Registra usuario normal (TEST 1.2)
  2. Luego loguéate con ese usuario
  3. Intenta: http://localhost:8080/usuarios
- Esperado:
  ✅ Mensaje rojo: "Acceso denegado"
  ✅ Redirige a /login

### TEST 3.2: Acceder a /usuarios siendo ADMIN
- Prerrequisitos: Estés logueado como admin
- URL: http://localhost:8080/usuarios
- Esperado:
  ✅ Muestra tabla con usuarios
  ✅ Columnas: ID, Username, Role, Acciones
  ✅ Botones para cambiar rol a: ADMIN / USUARIO / BLOQUEADO / BANEADO

### TEST 3.3: Cambiar rol de usuario a BLOQUEADO
- Prerrequisitos: Panel /usuarios abierto como ADMIN
- Acción: Clic en "Bloquear" para algún usuario
- Esperado:
  ✅ Mensaje verde: "Rol cambiado a BLOQUEADO"
  ✅ Usuario aparece con rol BLOQUEADO en la tabla

### TEST 3.4: Intentar login con usuario BLOQUEADO
- Datos:
  Usuario: (el que has bloqueado)
  Contraseña: (su password original)
- Esperado:
  ✅ Mensaje rojo: "Credenciales inválidas"
  ❌ NO debe permitir login (aunque password sea correcto)

### TEST 3.5: Cambiar usuario de BLOQUEADO a USUARIO
- Acción: Click "Hacer USUARIO" en el usuario bloqueado
- Esperado:
  ✅ Mensaje verde: "Rol cambiado a USUARIO"
  ✅ Ahora puede loguearse nuevamente

### TEST 3.6: Role BANEADO (igual que BLOQUEADO)
- Acción: Clic "Banear" en algún usuario
- Esperado:
  ✅ Usuario no puede loguearse
  ✅ Mismo comportamiento que BLOQUEADO

---

## PARTE 4: TESTING API REST

### TEST 4.1: Login por API
- Método: POST
- URL: http://localhost:8080/api/v1/auth/login
- Headers: Content-Type: application/json
- Body:
```json
{
  "username": "admin",
  "password": "admin"
}
```
- Esperado (Respuesta 200):
```json
{
  "token": "eyJhbGciOiJIUzUxMiJ9...",
  "usuario": {
    "id": 1,
    "username": "admin",
    "role": "ADMIN",
    "password": null
  }
}
```

### TEST 4.2: Registrar usuario por API
- Método: POST
- URL: http://localhost:8080/api/v1/auth/register
- Headers: Content-Type: application/json
- Body:
```json
{
  "username": "api_user",
  "password": "12345"
}
```
- Esperado (Respuesta 201):
```json
{
  "id": 2,
  "username": "api_user",
  "role": "USUARIO",
  "password": null
}
```

### TEST 4.3: Registrar usuario con username que ya existe (API)
- Body:
```json
{
  "username": "admin",
  "password": "algo"
}
```
- Esperado (Respuesta 400):
```
"username already exists"
```

### TEST 4.4: Acceder a /api/v1/marcas SIN token
- Método: GET
- URL: http://localhost:8080/api/v1/marcas/
- Headers: (ninguno)
- Esperado (Respuesta 401):
```
Unauthorized
```

### TEST 4.5: Acceder a /api/v1/marcas CON token válido
- Método: GET
- URL: http://localhost:8080/api/v1/marcas/
- Headers:
```
Authorization: Bearer <token_del_TEST_4.1>
```
- Esperado (Respuesta 200):
```json
[]  (o listado de marcas si existen)
```

### TEST 4.6: Acceder con token inválido
- Headers:
```
Authorization: Bearer invalid_token_xyz
```
- Esperado (Respuesta 401):
```
Unauthorized
```

---

## PARTE 5: TESTING CRUD OPERACIONES

### TEST 5.1: Crear marca (MVC)
- Prerrequisitos: Logueado
- URL: http://localhost:8080/marcas/create
- Datos: Nombre: Toyota
- Botón: Guardar
- Esperado:
  ✅ Mensaje verde: "Marca guardada correctamente"
  ✅ Redirige a /marcas
  ✅ Aparece marca nueva en tabla

### TEST 5.2: Editar marca (MVC)
- URL: http://localhost:8080/marcas/1/edit (el ID de la marca creada)
- Cambiar: Toyota → Honda
- Botón: Guardar
- Esperado:
  ✅ Mensaje verde: "Marca guardada correctamente"
  ✅ Tabla actualizada con nuevo nombre

### TEST 5.3: Eliminar marca (MVC)
- En tabla de marcas, Clic: "Eliminar"
- Esperado:
  ✅ Aparece confirmación: "¿Seguro?"
  ✅ Confirma
  ✅ Mensaje verde: "Marca eliminada"
  ✅ Desaparece de tabla

### TEST 5.4: Crear coche (MVC)
- URL: http://localhost:8080/coches/create
- Datos:
  Modelo: Camry
  Matrícula: ABC-1234
  Potencia: 150
  Precio: 25000.00
  Marca: (selecciona una del dropdown)
- Botón: Guardar
- Esperado:
  ✅ Mensaje verde: "Coche guardado correctamente"
  ✅ Aparece en tabla de coches

---

## PARTE 6: TESTING SWAGGER/OPENAPI

### TEST 6.1: Acceder a documentación Swagger
- URL: http://localhost:8080/swagger-ui.html
- Esperado:
  ✅ Carga interfaz Swagger
  ✅ Muestra endpoints: Auth, Marcas, Coches, Usuarios

### TEST 6.2: Ver endpoint POST /api/v1/auth/login en Swagger
- Clic: "Try it out"
- Body:
```json
{
  "username": "admin",
  "password": "admin"
}
```
- Botón: Execute
- Esperado:
  ✅ Respuesta 200
  ✅ Muestra token y usuario

---

## CHECKLIST DE TESTS CRITICOS (VALIDAR TODO ESTO)

✓ TEST 1.1 - Login page accesible
✓ TEST 1.2 - Registro de nuevo usuario
✓ TEST 1.3 - Login correcto
✓ TEST 1.4 - Login incorrecto
✓ TEST 1.5 - Registro duplicado
✓ TEST 2.1 - /marcas sin login → redirige
✓ TEST 2.2 - /marcas con login → funciona
✓ TEST 3.1 - /usuarios sin ADMIN → denegado
✓ TEST 3.2 - /usuarios con ADMIN → funciona
✓ TEST 3.3 - Cambiar role a BLOQUEADO
✓ TEST 3.4 - Usuario BLOQUEADO no puede login
✓ TEST 4.1 - API login retorna token
✓ TEST 4.4 - API /marcas sin token → 401
✓ TEST 4.5 - API /marcas con token → 200
✓ TEST 6.2 - Swagger funciona

---

## PASOS RAPIDOS PARA TESTING LOCAL

1. En PowerShell/CMD, ejecutar:
```
cd C:\Users\Desarrollo\git\EJ_Concesionario\
mvnw.cmd spring-boot:run
```

2. Abrir navegador:
```
http://localhost:8080/
```

3. Seguir tests de la PARTE 1 a la PARTE 5

4. Para Swagger:
```
http://localhost:8080/swagger-ui.html
```

5. Para API testing (curl/Postman):
```
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d "{\"username\":\"admin\",\"password\":\"admin\"}"
```

---

FIN DEL DOCUMENTO DE TESTING
