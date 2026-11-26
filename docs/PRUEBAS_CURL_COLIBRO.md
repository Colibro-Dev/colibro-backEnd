# Pruebas de Colibro desde PowerShell con curl

Estas llamadas prueban autenticación JWT, catálogo de roles/permisos y restricciones por rol. El backend debe estar ejecutándose en `http://localhost:8080`.

> **Importante:** el backend de desarrollo está configurado para Neon. Las llamadas `POST`, `PUT`, `PATCH` y `DELETE` pueden escribir allí. Empieza con las llamadas `GET` y login. Las llamadas de creación son opcionales y crean cuentas reales; usa correos e identificaciones nuevas. No pegues contraseñas ni tokens en capturas o chats.

## 1. Consultar los roles y permisos disponibles

Estas consultas no requieren token y no modifican datos:

```powershell
curl.exe -i http://localhost:8080/api/roles
curl.exe -i http://localhost:8080/api/permisos
curl.exe -i http://localhost:8080/api/permisos/1
curl.exe -i http://localhost:8080/api/permisos/2
curl.exe -i http://localhost:8080/api/permisos/3
curl.exe -i http://localhost:8080/api/permisos/4
curl.exe -i http://localhost:8080/api/libros
curl.exe -i http://localhost:8080/api/bibliotecas
```

## 2. Comprobar que una ruta privada rechaza una petición sin token

Debe responder `401 Unauthorized`:

```powershell
curl.exe -i http://localhost:8080/api/usuarios
```

## 3. Iniciar sesión como administrador general

Reemplaza el correo y la contraseña por los de una cuenta ACTIVA existente. Este ejemplo solicita el token en la terminal, para evitar escribirlo en el archivo. La contraseña se envía en el cuerpo HTTP al backend local.

```powershell
$correo = Read-Host "Correo del administrador general"
$contrasena = Read-Host "Contrasena"
$loginJson = @{ correo = $correo; contrasena = $contrasena } | ConvertTo-Json -Compress
curl.exe -i -X POST "http://localhost:8080/api/auth/login" -H "Content-Type: application/json" --data-raw $loginJson
```

La respuesta correcta es `200 OK` y contiene `accessToken`, `tokenType` (`Bearer`) y `expiresIn` (segundos). Copia el valor de `accessToken` localmente y guárdalo en la variable:

```powershell
$tokenGeneral = Read-Host "Pega accessToken del administrador general"
```

No guardes ni compartas ese valor. El token dura 15 minutos.

## 4. Probar acceso de administrador general

Debe responder `200 OK` y mostrar usuarios:

```powershell
curl.exe -i "http://localhost:8080/api/usuarios" -H "Authorization: Bearer $tokenGeneral"
```

También puedes consultar usuarios con actividad de una biblioteca, reemplazando `BIBLIOTECA_ID` por un ID existente:

```powershell
curl.exe -i "http://localhost:8080/api/bibliotecas/BIBLIOTECA_ID/usuarios" -H "Authorization: Bearer $tokenGeneral"
```

## 5. Probar una cuenta de usuario normal

Inicia sesión con un usuario ACTIVO normal:

```powershell
$correo = Read-Host "Correo del usuario"
$contrasena = Read-Host "Contrasena"
$loginJson = @{ correo = $correo; contrasena = $contrasena } | ConvertTo-Json -Compress
curl.exe -i -X POST "http://localhost:8080/api/auth/login" -H "Content-Type: application/json" --data-raw $loginJson
```

Guarda el `accessToken` de esa respuesta:

```powershell
$tokenUsuario = Read-Host "Pega accessToken del usuario"
```

Con el ID de ese mismo usuario, esta consulta debe responder `200 OK`:

```powershell
curl.exe -i "http://localhost:8080/api/usuarios/MI_ID_DE_USUARIO" -H "Authorization: Bearer $tokenUsuario"
```

Con el ID de otro usuario, debe responder `403 Forbidden`:

```powershell
curl.exe -i "http://localhost:8080/api/usuarios/ID_DE_OTRO_USUARIO" -H "Authorization: Bearer $tokenUsuario"
```

La lista global debe responder `403 Forbidden` para el usuario normal:

```powershell
curl.exe -i "http://localhost:8080/api/usuarios" -H "Authorization: Bearer $tokenUsuario"
```

## 6. Probar el alcance de un administrador de biblioteca

Inicia sesión con un administrador de biblioteca ACTIVO y guarda su token:

```powershell
$correo = Read-Host "Correo del administrador de biblioteca"
$contrasena = Read-Host "Contrasena"
$loginJson = @{ correo = $correo; contrasena = $contrasena } | ConvertTo-Json -Compress
curl.exe -i -X POST "http://localhost:8080/api/auth/login" -H "Content-Type: application/json" --data-raw $loginJson
$tokenBiblioteca = Read-Host "Pega accessToken del administrador de biblioteca"
```

En las URLs de abajo, reemplaza los textos `BIBLIOTECA_ASIGNADA` y `BIBLIOTECA_NO_ASIGNADA` por IDs numéricos reales. En el JSON del ejemplo siguiente, reemplaza también `BIBLIOTECA_ASIGNADA` por un número, sin corchetes.

Consulta una biblioteca que tenga asignada: debe responder `200 OK`. Para una biblioteca no asignada debe responder `403 Forbidden`.

```powershell
curl.exe -i "http://localhost:8080/api/bibliotecas/BIBLIOTECA_ASIGNADA/usuarios" -H "Authorization: Bearer $tokenBiblioteca"
curl.exe -i "http://localhost:8080/api/bibliotecas/BIBLIOTECA_NO_ASIGNADA/usuarios" -H "Authorization: Bearer $tokenBiblioteca"
```

El administrador de biblioteca no puede crear otro administrador de biblioteca. Esta llamada debe responder `403 Forbidden` y no crear la cuenta:

```powershell
curl.exe -i -X POST "http://localhost:8080/api/usuarios/administradores-biblioteca" -H "Authorization: Bearer $tokenBiblioteca" -H "Content-Type: application/json" --data-raw '{"user":{"nombre":"Prueba","apellido":"Temporal","correo":"CAMBIA_POR_CORREO_UNICO@example.test","contrasena":"CAMBIA_POR_CLAVE_SEGURA","identificacion":"CAMBIA_POR_ID_UNICO"},"libraryIds":[BIBLIOTECA_ASIGNADA]}'
```

## 7. Crear una cuenta de prueba (opcional, escribe en la base de datos)

Solo si necesitas probar el flujo de creación y tienes autorización para insertar una cuenta en la base conectada. Cambia correo e identificación para que sean únicos.

### Crear funcionario

El administrador general puede crear un funcionario en una biblioteca existente. Un administrador de biblioteca solo puede hacerlo en una biblioteca asignada. La respuesta esperada es `201 Created`.

```powershell
curl.exe -i -X POST "http://localhost:8080/api/usuarios/funcionarios" -H "Authorization: Bearer $tokenGeneral" -H "Content-Type: application/json" --data-raw '{"user":{"nombre":"Funcionario","apellido":"Prueba","correo":"CAMBIA_POR_CORREO_UNICO@example.test","contrasena":"CAMBIA_POR_CLAVE_SEGURA","identificacion":"CAMBIA_POR_ID_UNICO"},"libraryId":BIBLIOTECA_ID_EXISTENTE}'
```

### Crear administrador de biblioteca

Solo el administrador general puede crear esta cuenta. Se requiere al menos una biblioteca existente y activa. La respuesta esperada es `201 Created`.

```powershell
curl.exe -i -X POST "http://localhost:8080/api/usuarios/administradores-biblioteca" -H "Authorization: Bearer $tokenGeneral" -H "Content-Type: application/json" --data-raw '{"user":{"nombre":"AdminBiblioteca","apellido":"Prueba","correo":"CAMBIA_POR_CORREO_UNICO@example.test","contrasena":"CAMBIA_POR_CLAVE_SEGURA","identificacion":"CAMBIA_POR_ID_UNICO"},"libraryIds":[BIBLIOTECA_ID_EXISTENTE]}'
```

## Códigos de respuesta comunes

- `200`: consulta o actualización correcta.
- `201`: cuenta creada.
- `400`: el cuerpo tiene campos faltantes, inválidos o IDs inexistentes.
- `401`: falta token, credenciales incorrectas o token vencido.
- `403`: el token es válido, pero el rol no puede ejecutar esa acción o no tiene asignada esa biblioteca.
- `409`: conflicto, por ejemplo correo o identificación ya registrados.

Si obtienes un resultado distinto, comparte el método, URL, código HTTP y mensaje de respuesta. Oculta el token y la contraseña.
