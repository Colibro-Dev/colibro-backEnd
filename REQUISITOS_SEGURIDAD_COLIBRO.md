# COLIBRO

## Documento de requisitos de seguridad, roles y permisos

**Versión:** 1.1  

**Fecha:** 26 de noviembre de 2026  

**Estado:** Requisitos funcionales acordados, pendientes de implementación.

---

# 1. Objetivo

Definir el modelo de autenticación, autorización, roles y permisos de Colibro, una plataforma de gestión de bibliotecas desarrollada con Angular, Java, Spring Boot y PostgreSQL.

Este documento será la referencia para implementar la seguridad del backend y del frontend, garantizando que cada usuario pueda realizar únicamente las operaciones autorizadas.

# 2. Modelo de roles

Colibro tendrá cuatro roles:

| ID | Nombre del rol |

|---|---|

| 1 | ADMINISTRADOR_GENERAL |

| 2 | ADMINISTRADOR_BIBLIOTECA |

| 3 | FUNCIONARIO |

| 4 | USUARIO |

Los roles serán independientes y tendrán permisos específicos. No se debe permitir que un usuario modifique su propio rol.

## 2.1 ADMINISTRADOR_GENERAL

Tiene acceso global al sistema.

Responsabilidades:

- Crear, editar y administrar bibliotecas.

- Crear y asignar administradores de biblioteca.

- Administrar los roles y las cuentas privilegiadas.

- Consultar todas las bibliotecas.

- Consultar estadísticas globales.

- Consultar reportes financieros de todas las bibliotecas.

- Comparar el rendimiento de las bibliotecas.

- Crear y modificar categorías y clasificaciones globales.

- Configurar las tarifas generales de referencia para los cobros por retraso, cuando corresponda.

Es el único rol que puede crear bibliotecas y asignar administradores de biblioteca.

## 2.2 ADMINISTRADOR_BIBLIOTECA

Puede administrar una o varias bibliotecas que tenga asignadas.

Responsabilidades:

- Registrar, editar y desactivar funcionarios de sus bibliotecas.

- Asignar funcionarios a sus bibliotecas.

- Registrar usuarios presencialmente.

- Editar los datos de los usuarios.

- Bloquear y desbloquear usuarios.

- Registrar y editar libros.

- Gestionar ejemplares e inventario.

- Marcar libros como inactivos.

- Eliminar definitivamente libros, respetando las relaciones y el historial.

- Registrar ventas y validar pagos.

- Supervisar reservas, préstamos y devoluciones.

- Consultar reportes de sus bibliotecas.

- Configurar las tarifas por retraso de los libros de sus bibliotecas.

Restricciones:

- No puede crear bibliotecas.

- No puede crear administradores de biblioteca.

- No puede asignar funcionarios a bibliotecas que no administra.

- No puede consultar ni administrar bibliotecas ajenas a sus asignaciones.

## 2.3 FUNCIONARIO

Pertenece a una sola biblioteca activa.

Responsabilidades:

- Registrar usuarios presencialmente.

- Consultar usuarios de su biblioteca.

- Editar datos de usuarios, como nombre, teléfono y correo.

- Bloquear y desbloquear usuarios.

- Registrar reservas presenciales.

- Gestionar el proceso de reservas.

- Registrar ventas y validar pagos.

- Registrar préstamos y devoluciones.

- Consultar préstamos y reservas de su biblioteca.

- Registrar libros y editar su información.

- Gestionar ejemplares e inventario.

- Marcar libros como inactivos.

- Consultar tarifas por retraso.

- Aplicar los cobros correspondientes.

- Consultar reportes operativos de su biblioteca.

Restricciones:

- No puede crear bibliotecas.

- No puede asignar funcionarios.

- No puede crear administradores.

- No puede modificar roles.

- No puede configurar tarifas por retraso.

- No puede eliminar definitivamente libros.

- No puede operar en otras bibliotecas.

## 2.4 USUARIO

Es el lector o cliente de la biblioteca.

Responsabilidades:

- Registrarse desde la página web.

- Consultar el catálogo.

- Consultar bibliotecas.

- Consultar disponibilidad de libros.

- Realizar sus propias reservas desde la página.

- Consultar sus propias reservas.

- Consultar sus propios préstamos.

- Gestionar su perfil.

- Consultar sus pagos y cobros asociados, según las funcionalidades disponibles.

Restricciones:

- No puede consultar información privada de otros usuarios.

- No puede registrar préstamos.

- No puede registrar ventas.

- No puede modificar su rol.

- No puede administrar bibliotecas ni inventarios.

# 3. Autenticación mediante JWT

La autenticación de Colibro utilizará JSON Web Tokens (JWT).

El backend utilizará Spring Security para autenticar usuarios y proteger los endpoints.

## 3.1 Inicio de sesión

1. El usuario ingresa correo y contraseña.

2. Spring Boot busca el usuario.

3. Comprueba que la cuenta esté activa.

4. Verifica la contraseña mediante BCrypt.

5. Si los datos son correctos, genera un access token firmado.

6. Angular utiliza el token para realizar peticiones protegidas.

## 3.2 Seguridad de los tokens

Diseño técnico recomendado:

- Access token de duración corta.

- Refresh token rotatorio y revocable.

- Refresh token opaco, almacenado en el servidor mediante su hash.

- Cookie HttpOnly y Secure para el refresh token.

- Access token almacenado en memoria en Angular.

- Claves de firma protegidas mediante variables de entorno o un gestor de secretos.

- Validación de firma, emisor, expiración y audiencia cuando corresponda.

El token identificará al usuario mediante su ID y contendrá la autoridad correspondiente a su rol.

Las bibliotecas asignadas se consultarán en la base de datos al autorizar las operaciones. No se confiará en bibliotecas enviadas por el frontend.

La duración de los tokens y el mecanismo definitivo de renovación deberán configurarse antes de implementar.

## 3.3 Protección del registro

El registro público siempre asignará el rol USUARIO.

El registro presencial realizado por un funcionario o administrador de biblioteca también creará usuarios con rol USUARIO.

No se permitirá que el frontend envíe un rol privilegiado para crear o modificar cuentas.

La creación de cuentas privilegiadas será una operación administrativa separada y protegida.

# 4. Asignación de bibliotecas

Se reutilizará conceptualmente la tabla `personal_biblioteca` para representar las asignaciones de usuarios a bibliotecas.

Reglas:

- ADMINISTRADOR_GENERAL: acceso global, sin asignación obligatoria.

- ADMINISTRADOR_BIBLIOTECA: puede tener varias bibliotecas asignadas.

- FUNCIONARIO: solamente puede tener una biblioteca activa.

- USUARIO: no necesita asignación de personal.

El campo `cargo` será descriptivo. Los permisos dependerán del rol del usuario, no del texto almacenado en ese campo.

# 5. Gestión de usuarios

## 5.1 Registro web

- El usuario se registra desde la página.

- El sistema asigna automáticamente el rol USUARIO.

- La contraseña se almacena mediante BCrypt.

## 5.2 Registro presencial

- El usuario solicita su registro en la biblioteca.

- El funcionario o administrador de biblioteca crea la cuenta.

- El sistema asigna automáticamente el rol USUARIO.

## 5.3 Edición de datos

El funcionario y el administrador de biblioteca pueden editar los datos básicos de los usuarios de sus bibliotecas.

Los campos permitidos incluyen:

- Nombre.

- Apellido.

- Correo.

- Teléfono.

No pueden modificar el rol ni los campos internos de autorización.

## 5.4 Bloqueo de usuarios

Tanto el funcionario como el administrador de biblioteca pueden bloquear y desbloquear usuarios.

Por ahora, el bloqueo permanecerá activo hasta que un funcionario o administrador autorizado lo retire.

Cada operación debe registrar:

- Usuario afectado.

- Responsable del cambio.

- Motivo.

- Fecha.

- Estado del bloqueo.

No se requiere una fecha automática de finalización por ahora.

# 6. Gestión de libros e inventario

Los roles FUNCIONARIO y ADMINISTRADOR_BIBLIOTECA podrán:

- Registrar libros.

- Editar información.

- Registrar ejemplares.

- Actualizar existencias.

- Consultar inventario.

- Marcar libros como inactivos.

El administrador de biblioteca podrá eliminar libros definitivamente, siempre que no se afecte la integridad del historial.

El funcionario no podrá realizar eliminaciones definitivas.

El administrador general tendrá acceso global.

Se debe diferenciar el título bibliográfico de los ejemplares físicos que posee cada biblioteca.

# 7. Reservas

Colibro permitirá dos modalidades:

## 7.1 Reserva desde la página web

- El usuario consulta el catálogo.

- Selecciona el libro.

- Realiza la solicitud de reserva.

- El sistema registra la solicitud y permite gestionar su disponibilidad y pago.

## 7.2 Reserva presencial

- El usuario acude a la biblioteca.

- Solicita el libro.

- El funcionario o administrador de biblioteca registra la reserva.

- Se verifica la disponibilidad.

- Se registra el pago correspondiente en el módulo de VENTAS.

La reserva deberá quedar confirmada cuando se cumplan las condiciones de disponibilidad y pago.

No se requiere un proceso de aprobación manual adicional.

Cada reserva debe permitir identificar:

- Usuario al que corresponde.

- Libro solicitado.

- Biblioteca.

- Fecha.

- Responsable del registro, cuando sea presencial.

- Estado.

- Venta o pago asociado, cuando corresponda.

# 8. Ventas y pagos

Los roles FUNCIONARIO y ADMINISTRADOR_BIBLIOTECA podrán:

- Registrar ventas.

- Validar pagos.

- Consultar el historial de ventas de sus bibliotecas.

El ADMINISTRADOR_GENERAL podrá consultar las ventas de todas las bibliotecas.

Cada venta deberá registrar, según corresponda:

- Biblioteca.

- Responsable de la operación.

- Usuario que realiza el pago.

- Concepto de venta.

- Valor.

- Estado del pago.

- Fecha.

- Relación con la reserva, préstamo o cobro correspondiente.

Una reserva no debe marcarse como pagada sin que exista un registro de pago validado.

# 9. Préstamos y devoluciones

## 9.1 Préstamos

El funcionario podrá registrar préstamos para cualquier usuario de su biblioteca.

El administrador de biblioteca podrá supervisar y administrar las operaciones de sus bibliotecas.

El usuario solamente podrá consultar sus propios préstamos.

## 9.2 Devoluciones

El funcionario y el administrador de biblioteca podrán registrar devoluciones.

El sistema debe conservar:

- Usuario.

- Libro o ejemplar.

- Biblioteca.

- Responsable de la operación.

- Fecha del préstamo.

- Fecha límite de devolución.

- Fecha real de devolución.

- Estado.

# 10. Cobros por retraso

Colibro tendrá un cobro adicional cuando un libro sea devuelto después de la fecha establecida.

## 10.1 Configuración

La tarifa será parametrizable por título y biblioteca.

Ejemplo:

| Libro | Biblioteca | Tarifa diaria |

|---|---|---:|

| Cien años de soledad | Central | $500 |

| Cien años de soledad | Norte | $800 |

| El principito | Central | $300 |

El valor inicial de referencia será de $500 COP por día.

Cada biblioteca podrá configurar su propia tarifa para un mismo título.

## 10.2 Cálculo

El sistema calculará:

**Cobro adicional = días de retraso × tarifa diaria**

Ejemplo:

4 días de retraso × $500 = $2.000 COP.

## 10.3 Permisos

- ADMINISTRADOR_GENERAL: puede consultar y administrar la configuración global de referencia.

- ADMINISTRADOR_BIBLIOTECA: configura las tarifas de sus bibliotecas.

- FUNCIONARIO: consulta las tarifas y aplica el cobro al registrar la devolución.

- USUARIO: consulta sus cobros.

El préstamo debe conservar la tarifa vigente al momento de su registro, para que los cambios posteriores no alteren los cobros históricos.

Los cobros realizados deberán registrarse en el módulo de VENTAS cuando se paguen.

# 11. Reportes

## 11.1 FUNCIONARIO

Puede consultar reportes operativos de su biblioteca:

- Reservas.

- Préstamos.

- Devoluciones.

- Ventas.

- Inventario.

## 11.2 ADMINISTRADOR_BIBLIOTECA

Puede consultar reportes de todas sus bibliotecas asignadas:

- Ventas.

- Préstamos.

- Devoluciones.

- Reservas.

- Inventario.

- Usuarios.

- Cobros por retraso.

## 11.3 ADMINISTRADOR_GENERAL

Tendrá un panel global con:

- Cantidad de bibliotecas activas e inactivas.

- Ingresos generales.

- Ingresos por biblioteca.

- Comparación financiera entre bibliotecas.

- Ventas por período.

- Ingresos por reservas.

- Cobros por retraso.

- Préstamos activos, vencidos y finalizados.

- Devoluciones y retrasos.

- Reservas pendientes, confirmadas y canceladas.

- Inventario por biblioteca.

- Usuarios registrados y bloqueados.

- Funcionarios por biblioteca.

Los reportes financieros deberán permitir filtrar por fechas y biblioteca.

# 12. Categorías y clasificaciones

La administración de categorías y clasificaciones será global.

Únicamente ADMINISTRADOR_GENERAL podrá:

- Crear categorías.

- Editar categorías.

- Crear clasificaciones.

- Editar clasificaciones.

- Activar y desactivar categorías y clasificaciones.

Los demás roles podrán consultar y utilizar las categorías y clasificaciones al registrar libros.

# 13. Reglas generales de seguridad

1. No confiar en los IDs de usuario enviados por Angular para determinar la identidad del usuario.

2. Obtener el usuario autenticado desde el contexto de seguridad de Spring.

3. Verificar las asignaciones activas antes de permitir operaciones por biblioteca.

4. No permitir que un usuario modifique su propio rol.

5. No permitir asignaciones de bibliotecas fuera del ámbito autorizado.

6. No exponer contraseñas ni hashes BCrypt en las respuestas.

7. Utilizar DTOs para controlar los campos que recibe cada endpoint.

8. Proteger los endpoints en Spring Security y validar las reglas de negocio en los servicios.

9. Registrar las operaciones administrativas y financieras importantes.

10. Conservar la integridad de reservas, préstamos, devoluciones y ventas.

11. No permitir acceso a información de otros usuarios sin autorización.

12. No confiar únicamente en los guards del frontend para proteger recursos.

# 14. Consideraciones técnicas para la implementación

Backend:

- Java 21.

- Spring Boot.

- Spring Security.

- JWT mediante Resource Server y soporte JOSE.

- BCrypt mediante PasswordEncoder.

- Spring Data JPA.

- PostgreSQL.

Frontend:

- Angular.

- Servicio de autenticación.

- Interceptor HTTP funcional.

- Guards de navegación.

- Manejo de expiración y renovación de tokens.

Base de datos:

- Revisar relaciones entre usuarios, roles y bibliotecas.

- Verificar claves foráneas.

- Establecer unicidad de roles.

- Garantizar las reglas de asignación de personal.

- Conservar el historial de operaciones.

- Revisar `spring.jpa.hibernate.ddl-auto=update` antes de modificar entidades.

- Utilizar migraciones versionadas y revisadas para los cambios de esquema.

# 15. Plan de implementación

La implementación se realizará por etapas:

1. Revisar y validar el modelo de datos actual.

2. Preparar la configuración de Spring Security.

3. Implementar autenticación JWT.

4. Implementar inicio, renovación y cierre de sesión.

5. Proteger los endpoints por roles.

6. Implementar restricciones por usuario y biblioteca.

7. Proteger los servicios de reservas, ventas, préstamos y devoluciones.

8. Implementar los permisos de inventario y administración.

9. Implementar el sistema de cobros por retraso.

10. Implementar los reportes.

11. Integrar Angular con JWT.

12. Ejecutar pruebas de acceso permitido y denegado.

Cada etapa deberá revisarse y aprobarse antes de continuar.

# 16. Restricciones para Codex

Este documento es la referencia de requisitos de Colibro.

Antes de implementar:

- Revisar la arquitectura existente.

- Comparar el código actual con estos requisitos.

- Identificar funcionalidades existentes que deban conservarse.

- Identificar contradicciones o decisiones pendientes.

- Presentar los archivos que se modificarían y los nuevos archivos necesarios.

**No modificar archivos, no ejecutar SQL, no alterar la base de datos ni instalar dependencias sin autorización explícita.**

La implementación deberá realizarse paso a paso, con revisión y aprobación del usuario.

---

**Fin del documento.**

ANEXO DE ACTUALIZACIÓN — VERSIÓN 1.1

Fecha: 26 de noviembre de 2026

Alcance: Este anexo incorpora decisiones funcionales confirmadas después de la versión 1.0. En caso de contradicción, prevalecen las reglas de este anexo. El resto del documento se conserva.

A.1. Reservas

- La reserva se realiza sobre un título bibliográfico, no sobre un ejemplar físico específico.

- El sistema verifica la disponibilidad de ejemplares físicos en la biblioteca seleccionada. El ejemplar concreto se asigna al preparar el préstamo o entregar el libro.

- Se permiten reservas web y presenciales. FUNCIONARIO o ADMINISTRADOR_BIBLIOTECA registra las reservas presenciales.

- Cada biblioteca configura su plazo de retiro mediante su ADMINISTRADOR_BIBLIOTECA. Valor inicial de referencia: 5 días calendario.

- El plazo comienza cuando se confirman la reserva y su pago.

- Al confirmar, se guardan el plazo aplicado y la fecha límite de retiro. Los cambios posteriores de configuración no modifican reservas ya confirmadas.

- Si vence el plazo sin retirar el libro, la reserva pasa automáticamente a VENCIDA y se libera la disponibilidad. Se conserva la reserva y su historial de pago; no se elimina.

- ADMINISTRADOR_GENERAL puede supervisar todas las bibliotecas; FUNCIONARIO consulta la configuración y USUARIO ve la fecha límite de retiro.

- No se requiere aprobación manual adicional una vez verificadas disponibilidad y pago.

A.2. Préstamos, ejemplares y duración

- FUNCIONARIO registra el préstamo cuando el usuario retira físicamente el libro.

- Para una reserva confirmada, FUNCIONARIO verifica al usuario, asigna un ejemplar físico disponible y registra el préstamo. La reserva cambia a RETIRADA.

- También se permiten préstamos presenciales directos, sin reserva. FUNCIONARIO verifica o registra la cuenta del usuario (siempre con rol USUARIO), comprueba disponibilidad, asigna ejemplar y registra el préstamo.

- Cada biblioteca tiene una duración predeterminada de préstamo; valor inicial de referencia: 15 días calendario.

- ADMINISTRADOR_BIBLIOTECA puede configurar una duración específica por título y biblioteca. Si no existe, se aplica la duración predeterminada de la biblioteca.

- FUNCIONARIO consulta la duración configurada y USUARIO consulta su fecha límite de devolución.

- Cada préstamo guarda la duración aplicada y la fecha límite calculada. Los cambios posteriores de configuración no alteran préstamos existentes.

A.3. Renovaciones

- USUARIO puede solicitar desde la web la renovación de un préstamo.

- Cada préstamo puede renovarse una sola vez.

- No se permite renovar si otro usuario tiene una reserva pendiente o confirmada para ese título.

- Si se autoriza, se actualiza la fecha límite usando la duración vigente configurada para ese título y biblioteca. Se conserva el historial de renovación.

- No se permite renovar préstamos vencidos ni cuando el usuario tenga un préstamo vencido sin devolver.

A.4. Mora, deuda y restricciones

- Cuando pasa la fecha límite y el ejemplar no ha sido devuelto, el préstamo pasa automáticamente a VENCIDO.

- Mientras tenga al menos un préstamo vencido sin devolver, el usuario no puede realizar nuevas reservas ni renovaciones.

- Si devuelve el libro pero mantiene cobros por mora pendientes, tampoco puede realizar nuevas reservas hasta pagar la totalidad de la deuda.

- Pagar la deuda no elimina el historial de préstamos ni de cobros.

- El cobro por mora se conserva como deuda hasta que exista un pago registrado y validado.

A.5. Bloqueo y desbloqueo de usuarios

- FUNCIONARIO y ADMINISTRADOR_BIBLIOTECA pueden bloquear y desbloquear usuarios únicamente dentro del alcance de su biblioteca.

- Cada bloqueo/desbloqueo registra usuario afectado, responsable, motivo, fecha y estado.

- Un usuario bloqueado no puede realizar reservas ni solicitar préstamos.

- Para recuperar esos permisos deben cumplirse ambas condiciones: (1) pagar la totalidad de la deuda pendiente, si existe; y (2) que un FUNCIONARIO o ADMINISTRADOR_BIBLIOTECA autorizado realice explícitamente el desbloqueo.

- El pago no desbloquea automáticamente al usuario.

A.6. Libros y usuarios inactivos; conservación del historial

- Los libros que tengan reservas, préstamos, devoluciones, ventas u otros movimientos históricos no se eliminan definitivamente. Se marcan como INACTIVO.

- Un libro INACTIVO no está disponible para nuevas reservas ni préstamos. Su historial permanece consultable por roles autorizados.

- Los usuarios que tengan préstamos, reservas, pagos u otros movimientos históricos no se eliminan definitivamente. Su cuenta se marca como INACTIVO.

- Una cuenta INACTIVA no puede iniciar sesión ni realizar nuevas operaciones. Se conservan sus movimientos e historial para consultas administrativas autorizadas.

- La reactivación de libros y usuarios requiere autorización administrativa. El rol exacto autorizado y el tratamiento de cuentas inactivas con préstamos/deudas pendientes quedan señalados como decisiones pendientes en A.9.

- Estas reglas prevalecen sobre cualquier frase de la versión 1.0 que permita eliminar definitivamente libros o usuarios con historial.

A.7. Sesiones y JWT

- Access token JWT: duración de 15 minutos.

- Sesión renovable: hasta 7 días, con renovación automática mientras el usuario siga utilizando la plataforma y la sesión sea válida.

- Cerrar sesión invalida el refresh token o la sesión de renovación.

- Cambiar la contraseña invalida las demás sesiones activas del usuario.

- El refresh token será opaco, rotatorio y revocable; el servidor almacenará únicamente su hash.

- El refresh token se transportará mediante cookie HttpOnly y Secure, con protección CSRF adecuada. El access token se mantendrá en memoria en Angular.

- La implementación debe validar firma, emisor, audiencia y expiración del JWT, y proteger las claves de firma.

A.8. Auditoría

Se registran, como mínimo: inicios y cierres de sesión; creación, modificación y desactivación de usuarios; bloqueos y desbloqueos; creación, modificación y desactivación de libros y ejemplares; reservas, préstamos, renovaciones y devoluciones; ventas, pagos y cobros por mora; cambios de tarifas y configuración; y correcciones de auditoría.

Cada evento guarda, cuando corresponda: responsable, operación, fecha y hora, entidad/registro afectado, motivo o descripción y valores anteriores/nuevos.

- FUNCIONARIO y ADMINISTRADOR_BIBLIOTECA no pueden modificar ni eliminar registros de auditoría.

- ADMINISTRADOR_GENERAL es el único rol autorizado para corregir o retirar un registro de auditoría por un error justificado.

- Toda corrección o retiro registra motivo, fecha/hora y responsable.

- Para preservar trazabilidad, una corrección se registra como un nuevo evento vinculado al original; no se sobrescribe silenciosamente la evidencia original. Si se retira un registro, debe conservarse evidencia de quién lo retiró y por qué.

A.9. Decisiones que todavía requieren definición

Codex no debe inventar estas reglas. Deben confirmarse antes de implementar la funcionalidad correspondiente:

1. Flujo exacto de validación de pagos, medios de pago y cancelaciones/reembolsos de reservas pagadas.

2. Regla exacta de conteo de días de mora (días calendario, días parciales y redondeo).

3. Qué ocurre si no existe tarifa de mora configurada para un título y biblioteca.

4. Si la deuda pendiente restringe otras operaciones además de nuevas reservas.

5. Política de expiración por inactividad de la sesión renovable y detección de reutilización de refresh tokens.

6. Roles exactos que pueden reactivar libros y cuentas inactivas.

7. Tratamiento de cuentas inactivas que aún tengan préstamos o deudas pendientes.

8. Filtros y rangos definitivos de reportes.

9. Estados definitivos y transiciones permitidas para reservas, préstamos, pagos y bloqueos.

A.10. Regla de implementación

Las reglas de este anexo deben incorporarse al análisis técnico y a las pruebas. Antes de cambiar código, dependencias, migraciones o base de datos, Codex debe presentar los archivos afectados, cambios propuestos, riesgos y pruebas. No ejecutar SQL ni alterar datos sin autorización explícita. Implementar por etapas y solicitar aprobación entre etapas.
ANEXO DE ACTUALIZACIÓN — VERSIÓN 1.2
Fecha: 26 de noviembre de 2026

Alcance: Este anexo incorpora las decisiones funcionales confirmadas después de la versión 1.1. En caso de contradicción, prevalecen las reglas de este anexo. Se conserva el contenido anterior para mantener la trazabilidad de los acuerdos.
A.11. Canales de reserva
- Las reservas pueden realizarse por internet, desde la plataforma Colibro.
- También pueden realizarse presencialmente en la biblioteca.
- En las reservas presenciales, FUNCIONARIO o ADMINISTRADOR_BIBLIOTECA registra la operación en el sistema.
- Ambas modalidades deben quedar registradas en Colibro y conservar el mismo historial de reserva.
- La reserva debe identificar el canal utilizado. Cuando sea presencial, debe identificar al responsable que la registró y la biblioteca correspondiente.
- El canal de reserva no modifica las condiciones de disponibilidad, confirmación ni pago establecidas en A.1 y en las secciones 7 y 8.
A.12. Calendario para el cálculo de mora
- La mora se calcula según los días de atención de la biblioteca donde se registró el préstamo.
- Los domingos no cuentan como días de mora.
- Los días festivos no cuentan como días de mora.
- Los sábados sí cuentan cuando la biblioteca presta servicio ese día.
- Los demás días de la semana cuentan únicamente cuando la biblioteca tiene atención.
- El sistema debe consultar el calendario y los días/horarios de atención configurados para la biblioteca. No debe calcular la mora únicamente mediante la diferencia entre fechas calendario.
- La regla de cálculo debe aplicarse de forma consistente al determinar los días de retraso y el cobro correspondiente.
A.13. Tarifas de mora por título y biblioteca
- Cada título puede tener una tarifa diaria diferente en cada biblioteca.
- ADMINISTRADOR_BIBLIOTECA puede crear y modificar las tarifas de mora de las bibliotecas que tiene asignadas.
- FUNCIONARIO puede consultar las tarifas configuradas y aplicar el cobro correspondiente, pero no puede modificarlas.
- ADMINISTRADOR_GENERAL conserva las facultades globales indicadas en las secciones 2.1 y 10.3.
- Antes de habilitar préstamos para un título en una biblioteca, debe existir una tarifa de mora configurada para esa combinación de título y biblioteca.
- Cada préstamo debe conservar una copia de la tarifa aplicada al momento de registrarse. Un cambio posterior de tarifa se aplica a los préstamos nuevos y no modifica los cobros de préstamos anteriores.
- Las modificaciones de tarifas deben quedar registradas en la auditoría, con responsable y fecha/hora.
A.14. Restricciones por mora, deuda y préstamo vencido
- Mientras un usuario tenga al menos un préstamo vencido sin devolver, no puede realizar nuevas reservas, renovar préstamos ni comprar libros.
- Cuando el usuario devuelve el libro vencido, pero conserva una deuda por mora pendiente, no puede realizar nuevas reservas, renovar préstamos ni comprar libros hasta pagar la totalidad de la deuda.
- El cobro por mora permanece como deuda hasta que exista un pago registrado y validado.
- El pago debe cubrir la totalidad de la deuda pendiente para levantar las restricciones asociadas a esa deuda.
- El pago no elimina el historial del préstamo ni del cobro.
- Si además existe un bloqueo activo de la cuenta, el pago no desbloquea automáticamente al usuario. El desbloqueo debe ser realizado explícitamente por FUNCIONARIO o ADMINISTRADOR_BIBLIOTECA autorizado, conforme a A.5.
- Estas restricciones se suman a las demás reglas de bloqueo y autorización del documento. No sustituyen la validación de permisos ni las restricciones por biblioteca.
A.15. Regla de prevalencia y trazabilidad
Las decisiones de este anexo complementan la versión 1.1. Si una regla anterior no coincide con este anexo, se aplica la versión 1.2. Los cambios deberán reflejarse en el análisis técnico y en las pruebas correspondientes. No se autoriza por este documento modificar código, instalar dependencias, ejecutar SQL ni alterar la base de datos. Cada etapa requiere presentar el alcance, archivos afectados, riesgos y pruebas, y obtener aprobación explícita antes de ejecutarse.