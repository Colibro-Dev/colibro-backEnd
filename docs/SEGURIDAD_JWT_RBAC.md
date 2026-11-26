# Autenticación y permisos del backend

## Configuración local

La aplicación exige `COLIBRO_JWT_SECRET`, con al menos 32 bytes aleatorios. Configúralo en el entorno del proceso o en la configuración local del IDE; no lo guardes en `application.properties`, el repositorio ni los logs.

En PowerShell, genera una clave aleatoria en la terminal y arranca la aplicación en esa misma sesión:

```powershell
$env:COLIBRO_JWT_SECRET = [Convert]::ToBase64String([System.Security.Cryptography.RandomNumberGenerator]::GetBytes(48))
.\gradlew.bat bootRun
```

## Inicio de sesión

`POST /api/auth/login` recibe `correo` y `contrasena`. Si la cuenta está ACTIVA y la contraseña BCrypt coincide, devuelve un access token JWT firmado, válido por 15 minutos. El token valida firma HS256, emisor, audiencia y expiración; contiene `uid` y la autoridad del rol.

```json
{
  "correo": "cuenta@example.test",
  "contrasena": "clave"
}
```

En Postman/Angular, envía el token como `Authorization: Bearer <accessToken>`. No envíes `X-Demo-Actor-Id`; el backend obtiene al actor del token y vuelve a comprobar su rol y estado en la base.

## Catálogo para Angular

- `GET /api/permisos`: capacidades de interfaz de cada rol.
- `GET /api/permisos/{roleId}`: capacidades de un rol.
- `GET /api/roles`: registros de roles existentes.

El catálogo ayuda a componer menús y pantallas. La autorización real se aplica en Spring Security y `RoleAccessService`.

## Creación de cuentas

Con un JWT válido:

- `POST /api/usuarios/administradores-generales`: solo ADMINISTRADOR_GENERAL.
- `POST /api/usuarios/administradores-biblioteca`: solo ADMINISTRADOR_GENERAL; requiere una o más bibliotecas activas.
- `POST /api/usuarios/funcionarios`: ADMINISTRADOR_GENERAL o ADMINISTRADOR_BIBLIOTECA; el segundo solo en bibliotecas asignadas.
- `POST /api/usuarios/presencial`: administrador general, administrador de biblioteca o funcionario; se registra siempre como USUARIO y dentro del alcance de biblioteca.
- `POST /api/usuarios`: registro público, siempre USUARIO.

Los DTOs de registro no reciben rol, estado ni fecha. Las contraseñas se codifican con BCrypt.

## Alcance implementado y límites conocidos

- Las consultas de usuarios propias, préstamos, reservas, personal, ventas y devoluciones se limitan al propietario o a bibliotecas asignadas según el endpoint.
- La búsqueda de lectores por biblioteca se basa en préstamos o reservas existentes. El modelo actual no guarda una relación directa entre un lector y su biblioteca de registro.
- Los endpoints demo que aceptaban `X-Demo-Actor-Id` están desactivados; el perfil `demo-legacy` los bloquea.
- No hay refresh token, cierre de sesión revocable ni invalidación inmediata de JWT anteriores al cambiar una contraseña. El access token vence a los 15 minutos.
- Las rutas de pagos validados, bloqueo con auditoría, renovaciones, calendario/tarifas y reportes todavía dependen de entidades/endpoints y reglas pendientes del documento funcional.
- Las rutas DELETE de reservas, préstamos, devoluciones y ventas están denegadas para preservar el historial; las transiciones de estado aún deben definirse antes de sustituirlas por cancelaciones/correcciones.
