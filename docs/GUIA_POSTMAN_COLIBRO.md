# Probar Colibro con Postman

## 1. Importar los archivos

En Postman, selecciona **Import** y agrega estos dos archivos:

- `Colibro-Postman-Collection.json`
- `Colibro-Postman-Environment.json`

Después selecciona el entorno **Colibro Local** en el selector de entorno, arriba a la derecha.

## 2. Completar el entorno

Abre **Environments → Colibro Local → Variables**. En la columna **Current value**, completa los correos y contraseñas de las cuentas existentes que usarás para probar cada rol. Completa también:

- `otroUsuarioId`: ID de un usuario distinto al que usarás para iniciar sesión como Usuario.
- `bibliotecaAsignadaId`: ID de una biblioteca asignada al administrador de biblioteca.
- `bibliotecaNoAsignadaId`: ID de una biblioteca que no esté asignada a ese administrador.
- `bibliotecaFuncionarioId`: ID de la biblioteca asignada al funcionario.

Guarda los cambios localmente. No compartas ni exportes el entorno con contraseñas o tokens.

## 3. Probar catálogos y respuestas públicas

En la colección **Colibro - JWT y permisos por rol**, abre **1. Catálogos públicos (sin token)** y envía primero `Listar roles`, `Listar permisos` y las consultas de permisos por ID. Estas solicitudes son de solo lectura y no necesitan iniciar sesión.

## 4. Iniciar sesión y guardar cada token

En **2. Autenticación - ingresar con cada rol**, envía el login del rol que quieras probar. Si las credenciales son correctas, Postman guardará automáticamente el token JWT en el entorno y el ID de usuario para las pruebas posteriores. Repite para cada rol que tengas creado.

El token dura 15 minutos. Si recibes `401`, vuelve a enviar el login de ese rol para guardar un token vigente.

## 5. Ejecutar pruebas de acceso

- **3. Autenticación y propiedad:** sin token debe dar `401`; el Administrador General puede listar usuarios; un Usuario puede consultar su propio perfil, pero no el de otra persona ni la lista global (`403`).
- **4. Alcance por biblioteca:** usa IDs válidos para comprobar que el administrador de biblioteca solo consulta su biblioteca asignada. La biblioteca no asignada debe dar `403`.
- Los resultados esperados aparecen en el nombre de cada solicitud y Postman también los reporta en la pestaña **Test Results**.

## 6. Creación opcional de cuentas

La carpeta **5. Creación opcional - ESCRIBE EN LA BASE DE DATOS** contiene solicitudes que insertan cuentas mediante el backend. No las envíes para una prueba de solo lectura. Si decides crearlas, completa correo, identificación y contraseña únicos en el entorno, usa una biblioteca existente y envía con el token de Administrador General o el rol indicado en el nombre de la solicitud.

Los errores más comunes son `401` (token ausente o vencido), `403` (rol o biblioteca sin permiso), `409` (correo/identificación repetidos) y `400` (datos o IDs inválidos). Para pedir ayuda, comparte el método, URL, código HTTP y respuesta, ocultando contraseñas y tokens.
