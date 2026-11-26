# Colibro — etapa 2: modelo de datos

## Alcance aplicado

Las asociaciones JPA actuales se mapearon como `ManyToOne` unidireccionales, de carga perezosa y solo lectura sobre las columnas ID que ya usan los servicios. Se conservaron esos campos escalares para mantener compatibilidad con servicios y payloads existentes. Las asociaciones se excluyen de JSON y de `toString`/`equals`/`hashCode` para evitar cambios de respuesta, cargas perezosas accidentales y ciclos.

Relaciones mapeadas:

- `User` → `Role`.
- `PersonalBiblioteca` → `User`, `Biblioteca`.
- `Libro` → `Categoria`, `Clasificacion`, `Biblioteca`.
- `Reserva` → `User`, `Libro`.
- `Prestamo` → `User`, `Libro`, `Biblioteca`, `PersonalBiblioteca`.
- `Devolucion` → `Prestamo`, `Biblioteca`, `PersonalBiblioteca`.
- `Venta` → `Libro`, `Biblioteca`, `PersonalBiblioteca`.

No se configuraron cascadas de borrado. Las tablas de historial deben conservar sus registros y los FKs propuestos usan el comportamiento restrictivo predeterminado.

## Restricciones

- Nombre de rol único.
- Pareja `(id_usuario, id_biblioteca)` única en `personal_biblioteca`; permite varias bibliotecas por administrador y evita repetir la misma asignación.
- Índice único por `lower(bibliotecas.correo)` para reflejar la validación insensible a mayúsculas que ya hace el servicio.
- Claves foráneas entre los IDs asociados en las relaciones anteriores.
- La regla de una sola asignación activa para FUNCIONARIO depende del rol del usuario y no se resuelve con una restricción única simple. Actualmente la valida el servicio. Una garantía transaccional de base de datos requeriría decidir entre una estructura separada o una restricción específica de PostgreSQL.

## Migración propuesta

`src/main/resources/db/proposed-migrations/V1__existing_relational_constraints.sql` es una propuesta manual, no conectada a un ejecutor de migraciones. Hace preflight de tablas, valores nulos incompatibles, duplicados y referencias huérfanas; si encuentra alguno, aborta sin corregir ni borrar datos. Después agrega claves foráneas, unicidad de roles/asignaciones e índice de correo de biblioteca.

No se ejecutó. Antes de aplicarla hay que comparar los nombres y definiciones con el esquema real: puede haber restricciones equivalentes creadas manualmente o con otros nombres. No hay herramienta de migraciones configurada en el backend.

## Modelo futuro descrito por los requisitos v1.2

Estas estructuras no se implementan en esta etapa porque requieren una migración de datos, reglas aún pendientes o ambas cosas:

- **Título y ejemplar:** separar `libros` en título bibliográfico global y ejemplares asociados a biblioteca. Hoy cada fila de `libros` mezcla título, biblioteca y stock. La migración debe distribuir stock y conservar vínculos de reservas, préstamos, devoluciones y ventas. Requiere revisar datos reales para resolver ISBN repetidos o metadatos distintos; no puede inferirse solo del código.
- **Reserva:** agregar biblioteca, canal, responsable presencial, plazo y vencimiento de retiro, y el vínculo al pago. La reserva debe apuntar al título global; hoy apunta a la fila de libro por biblioteca.
- **Préstamo y ejemplar:** asignar un ejemplar, guardar duración y fecha límite aplicadas, tarifa de mora aplicada y renovación histórica. Los datos históricos existentes no contienen ejemplar ni snapshot de tarifa/duración.
- **Tarifa de mora:** entidad por título y biblioteca con unicidad de esa pareja. v1.2 requiere tarifa antes de habilitar préstamos y snapshot en el préstamo. Falta confirmar cómo se inicializa el valor de referencia de COP 500 por cada combinación.
- **Calendario:** horario semanal y fechas no laborables por biblioteca para contar mora. Falta decidir la fuente de festivos, tratamiento de cierres excepcionales y si puede haber varios intervalos de atención en un día.
- **Pago/deuda:** debe relacionarse con biblioteca, usuario, responsable y concepto (reserva, venta, préstamo o mora), además del valor, estado y fecha. No se fija aún el flujo de validación, medios, reembolsos ni estados; A.9 pide definirlos antes de cerrar el esquema.
- **Renovación:** historial asociado al préstamo y máximo una renovación. Falta determinar quién autoriza y los estados/transiciones definitivos.
- **Auditoría:** eventos append-only con actor, operación, fecha/hora, entidad afectada, motivo y valores anteriores/nuevos; una corrección/retiro debe ser otro evento vinculado. Falta acordar retención y tratamiento de datos personales en snapshots.

## Columnas actuales que requieren aclaración

- `categorias.id_libro` aparece en la entidad `Categoria`, aunque la relación funcional del requisito es una categoría global aplicada desde `Libro.id_categoria`. No se mapeó como relación inversa ni se propuso eliminarla: primero hay que confirmar su significado y datos.
- `Libro.isbn` está marcado único globalmente. Es compatible con un título global, pero al separar título de ejemplar debe quedar en la entidad de título. Hay que revisar duplicados y relaciones antes de moverlo.
- `Biblioteca.horario` es una cadena; no representa por sí sola los días/intervalos necesarios para el calendario de mora.

## Decisiones y precondiciones pendientes

1. Inspección autorizada del esquema/datos antes de aplicar cualquier migración, incluyendo duplicados, huérfanos, columnas y restricciones existentes.
2. Resolver los puntos de A.9 y los detalles de calendario indicados arriba.
3. Definir mapeo estable de los registros existentes de `libros` a títulos y ejemplares sin perder IDs ni historia.
4. Elegir cómo garantizar en base de datos una sola biblioteca activa para funcionario, manteniendo administrador con varias.
5. Revisar FKs sobre historial y formalizar política de baja lógica frente a borrado.

## Configuración de esquema

`spring.jpa.hibernate.ddl-auto` quedó en `none`: Hibernate no actualizará ni validará automáticamente el esquema al arrancar. Las migraciones propuestas deben revisarse y aprobarse aparte. El cambio evita modificaciones automáticas, pero no comprueba que la base instalada coincida con las entidades.
