# Colibro API contracts and business rules (Angela modules)

This document records the controller routes, JSON fields, validations, and access checks for authentication, users, library staff, loans, and returns. JSON responses use the public scalar fields of the model; JPA relationship fields are `@JsonIgnore`.

## Roles and JWT

| ID | Canonical role |
| --- | --- |
| 1 | `ADMINISTRADOR_GENERAL` |
| 2 | `ADMINISTRADOR_BIBLIOTECA` |
| 3 | `FUNCIONARIO` |
| 4 | `USUARIO` |

`POST /api/auth/login` accepts `{ "correo": string, "contrasena": string }`. A successful response is `{ "accessToken": string, "tokenType": "Bearer", "expiresIn": 900, "userId": number, "roleId": number, "roleName": string }`. The JWT has a 900 second expiry, user ID claim `uid`, and the canonical `ROLE_*` authority. Inactive accounts cannot authenticate. Invalid credentials return 401; an invalid role returns 403.

## Users

| Method and route | Request JSON | Response | Access |
| --- | --- | --- | --- |
| `POST /api/usuarios` | `nombre`, `apellido`, `correo`, `contrasena`, `identificacion` required; `telefono` optional | 201 and user model | Public; always assigns `USUARIO` (4) |
| `GET /api/usuarios` | None | User model array | `ADMINISTRADOR_GENERAL` |
| `GET /api/usuarios/{id}` | None | User model | General admin, self, or scoped staff under `canViewUser` |
| `PUT /api/usuarios/{id}` | `nombre`, `apellido`, `correo` required; `telefono` optional | Updated user model | General admin, self, or scoped staff under `canEditUser` |
| `DELETE /api/usuarios/{id}` | None | 204; logical deactivation | `ADMINISTRADOR_GENERAL` |

Registration trims text, rejects missing required values, duplicate email/identification, hashes the password, and sets state `ACTIVO`. Profile updates do not accept role or identification fields and reject duplicate email. Password is write-only in JSON.

## Library staff

The assignment JSON model is `{ idPersonal?, idUsuario, idBiblioteca, cargo, estado, fechaAsignacion }`. `usuario` and `biblioteca` relationships are not serialized.

| Method and route | Request JSON | Response | Access |
| --- | --- | --- | --- |
| `GET /api/personal-biblioteca` | None | Assignment array | `ADMINISTRADOR_GENERAL` |
| `GET /api/personal-biblioteca/{id}` | None | Assignment | General admin or staff owner/scope per `canManagePersonal` |
| `GET /api/personal-biblioteca/biblioteca/{idBiblioteca}` | None | Assignment array for that library | General admin, or administrator/functionary with an active assignment in the active library |
| `POST /api/personal-biblioteca` | `idUsuario`, `idBiblioteca`, `cargo` required; optional `estado`, `fechaAsignacion` | 201 and assignment | General admin; scoped library admin only for a functionary |
| `PUT /api/personal-biblioteca/{id}` | Any of `idUsuario`, `idBiblioteca`, `cargo`, `estado`, `fechaAsignacion` | Updated assignment | General admin; scoped library admin only for functionary assignments |
| `DELETE /api/personal-biblioteca/{id}` | None | 204; state becomes `INACTIVO` | General admin or scoped library admin for a functionary |

Only user roles 2 and 3 are assignable. Cargo must exactly equal the user's canonical role name. The target user must be active. State is `ACTIVO` or `INACTIVO`, defaults to `ACTIVO`; date defaults to the current local date. Duplicate user/library assignments are rejected regardless of assignment state. A functionary may have only one active library assignment. An update with omitted cargo recalculates it from the current target user's role; a supplied mismatch is rejected. Existing historical rows are not changed by deployment or migration.

## Loans

Loan JSON fields: `idPrestamo?`, `idUsuario`, `idLibro`, `idBiblioteca`, `idPersonal`, `fechaPrestamo`, `fechaLimite`, `fechaDevolucion?`, `precioPrestamo?`, `estado`.

| Method and route | Request JSON | Response | Access |
| --- | --- | --- | --- |
| `GET /api/prestamos` | None | Loan array | `ADMINISTRADOR_GENERAL` |
| `GET /api/prestamos/{id}` | None | Loan | Owner, general admin, or library scope |
| `GET /api/prestamos/usuario/{idUsuario}` | None | Loan array | User/profile visibility scope |
| `GET /api/prestamos/biblioteca/{idBiblioteca}` | None | Loan array | General admin or active library staff scope |
| `POST /api/prestamos` | `idUsuario`, `idLibro`, `idBiblioteca`, `idPersonal`, `fechaPrestamo`, `fechaLimite` required; `precioPrestamo` optional | Created loan | `canOperateLoan`: active staff assignment in the same library; general admin can operate within any library |
| `PUT /api/prestamos/{id}` | `fechaLimite`, `fechaDevolucion`, `precioPrestamo`, `estado` | Updated loan | `canManageLoan` |
| `DELETE /api/prestamos/{id}` | None | Denied (`denyAll`) | No role |

Creation checks that user, book, library, and staff assignment exist; library is active; book and staff belong to that library; staff assignment and staff account are active; staff cargo matches the staff user's role; required dates are present; and the limit date is not before the loan date. New loans receive state `ACTIVO`. Update cannot change the related IDs and rechecks the date order.

## Returns

Return JSON fields: `idDevolucion?`, `idPrestamo`, `idBiblioteca`, `idPersonal`, `fechaDevolucion`, `tipoDevolucion?`, `observaciones?`.

| Method and route | Request JSON | Response | Access |
| --- | --- | --- | --- |
| `GET /api/devoluciones` | None | Return array | `ADMINISTRADOR_GENERAL` |
| `GET /api/devoluciones/{id}` | None | Return | Owner or permitted library scope |
| `GET /api/devoluciones/prestamo/{idPrestamo}` | None | Return array | Access to the loan |
| `GET /api/devoluciones/biblioteca/{idBiblioteca}` | None | Return array | General admin or active library staff scope |
| `GET /api/devoluciones/personal/{idPersonal}` | None | Return array | General admin or permitted staff scope |
| `POST /api/devoluciones` | `idPrestamo`, `idBiblioteca`, `idPersonal`, `fechaDevolucion` required; `tipoDevolucion`, `observaciones` optional | Created return | Active staff assignment in the same library; general admin is also scoped by the submitted assignment |
| `PUT /api/devoluciones/{id}` | `fechaDevolucion` required; `tipoDevolucion`, `observaciones` optional | Updated return | `canManageReturn` |
| `DELETE /api/devoluciones/{id}` | None | Denied (`denyAll`) | No role |

Creation checks that the loan, library, and staff assignment exist; that the loan and staff assignment match the submitted library; that the assignment, staff account, and role/cargo pairing are active and valid; and that the return date is present and not in the future. Update changes only return date, type, and observations; it cannot change related IDs. No fine fields or return-delete operation are part of the API.

## Compatibility notes

- Frontend forms use `[ngValue]` for numeric selects. A DOM `event.target.value` is an Angular-encoded string in this case; handlers must read the reactive form control's numeric value instead.
- The library-scoped staff GET returns a JSON list. The frontend additionally checks the selected `idBiblioteca`, normalized active state, and canonical cargo before showing staff as an operational option.
- A historical assignment such as user 5 with cargo `AUXILIAR` remains unchanged until an authorized update. That update either rejects a supplied mismatch or recalculates cargo from the user's role when cargo is omitted.
