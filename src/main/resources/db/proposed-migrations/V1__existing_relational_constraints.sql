-- PROPUESTA NO EJECUTADA. Revisar contra el esquema real antes de aplicar.
-- Esta carpeta no está conectada a un ejecutor de migraciones.
-- No elimina ni transforma registros. Falla antes de crear restricciones si
-- encuentra referencias huérfanas, duplicados o valores nulos incompatibles.

BEGIN;

DO $$
BEGIN
    IF to_regclass('public.roles') IS NULL
       OR to_regclass('public.usuarios') IS NULL
       OR to_regclass('public.bibliotecas') IS NULL
       OR to_regclass('public.personal_biblioteca') IS NULL
       OR to_regclass('public.categorias') IS NULL
       OR to_regclass('public.clasificaciones') IS NULL
       OR to_regclass('public.libros') IS NULL
       OR to_regclass('public.reservas') IS NULL
       OR to_regclass('public.prestamos') IS NULL
       OR to_regclass('public.devoluciones') IS NULL
       OR to_regclass('public.ventas') IS NULL THEN
        RAISE EXCEPTION 'Falta una tabla esperada por la propuesta de migración Colibro V1';
    END IF;

    IF EXISTS (SELECT 1 FROM public.roles WHERE nombre_rol IS NULL)
       OR EXISTS (SELECT 1 FROM public.usuarios WHERE id_rol IS NULL)
       OR EXISTS (SELECT 1 FROM public.personal_biblioteca WHERE id_usuario IS NULL OR id_biblioteca IS NULL)
       OR EXISTS (SELECT 1 FROM public.libros WHERE id_categoria IS NULL OR id_clasificacion IS NULL OR id_biblioteca IS NULL)
       OR EXISTS (SELECT 1 FROM public.reservas WHERE id_usuario IS NULL OR id_libro IS NULL)
       OR EXISTS (SELECT 1 FROM public.prestamos WHERE id_usuario IS NULL OR id_libro IS NULL OR id_biblioteca IS NULL OR id_personal IS NULL)
       OR EXISTS (SELECT 1 FROM public.devoluciones WHERE id_prestamo IS NULL OR id_biblioteca IS NULL OR id_personal IS NULL)
       OR EXISTS (SELECT 1 FROM public.ventas WHERE id_libro IS NULL OR id_biblioteca IS NULL OR id_personal IS NULL) THEN
        RAISE EXCEPTION 'Hay valores nulos en columnas que deben identificar relaciones';
    END IF;

    IF EXISTS (SELECT 1 FROM public.roles GROUP BY nombre_rol HAVING count(*) > 1) THEN
        RAISE EXCEPTION 'Hay nombres de rol duplicados';
    END IF;
    IF EXISTS (SELECT 1 FROM public.personal_biblioteca GROUP BY id_usuario, id_biblioteca HAVING count(*) > 1) THEN
        RAISE EXCEPTION 'Hay asignaciones usuario-biblioteca duplicadas';
    END IF;
    IF EXISTS (
        SELECT 1 FROM public.bibliotecas
        WHERE correo IS NOT NULL
        GROUP BY lower(correo)
        HAVING count(*) > 1
    ) THEN
        RAISE EXCEPTION 'Hay correos de biblioteca duplicados sin distinguir mayúsculas';
    END IF;

    IF EXISTS (SELECT 1 FROM public.usuarios u LEFT JOIN public.roles r ON r.id_rol = u.id_rol WHERE r.id_rol IS NULL)
       OR EXISTS (SELECT 1 FROM public.personal_biblioteca p LEFT JOIN public.usuarios u ON u.id_usuario = p.id_usuario WHERE u.id_usuario IS NULL)
       OR EXISTS (SELECT 1 FROM public.personal_biblioteca p LEFT JOIN public.bibliotecas b ON b.id_biblioteca = p.id_biblioteca WHERE b.id_biblioteca IS NULL)
       OR EXISTS (SELECT 1 FROM public.libros l LEFT JOIN public.categorias c ON c.id_categoria = l.id_categoria WHERE c.id_categoria IS NULL)
       OR EXISTS (SELECT 1 FROM public.libros l LEFT JOIN public.clasificaciones c ON c.id_clasificacion = l.id_clasificacion WHERE c.id_clasificacion IS NULL)
       OR EXISTS (SELECT 1 FROM public.libros l LEFT JOIN public.bibliotecas b ON b.id_biblioteca = l.id_biblioteca WHERE b.id_biblioteca IS NULL)
       OR EXISTS (SELECT 1 FROM public.reservas r LEFT JOIN public.usuarios u ON u.id_usuario = r.id_usuario WHERE u.id_usuario IS NULL)
       OR EXISTS (SELECT 1 FROM public.reservas r LEFT JOIN public.libros l ON l.id_libro = r.id_libro WHERE l.id_libro IS NULL)
       OR EXISTS (SELECT 1 FROM public.prestamos p LEFT JOIN public.usuarios u ON u.id_usuario = p.id_usuario WHERE u.id_usuario IS NULL)
       OR EXISTS (SELECT 1 FROM public.prestamos p LEFT JOIN public.libros l ON l.id_libro = p.id_libro WHERE l.id_libro IS NULL)
       OR EXISTS (SELECT 1 FROM public.prestamos p LEFT JOIN public.bibliotecas b ON b.id_biblioteca = p.id_biblioteca WHERE b.id_biblioteca IS NULL)
       OR EXISTS (SELECT 1 FROM public.prestamos p LEFT JOIN public.personal_biblioteca pb ON pb.id_personal = p.id_personal WHERE pb.id_personal IS NULL)
       OR EXISTS (SELECT 1 FROM public.devoluciones d LEFT JOIN public.prestamos p ON p.id_prestamo = d.id_prestamo WHERE p.id_prestamo IS NULL)
       OR EXISTS (SELECT 1 FROM public.devoluciones d LEFT JOIN public.bibliotecas b ON b.id_biblioteca = d.id_biblioteca WHERE b.id_biblioteca IS NULL)
       OR EXISTS (SELECT 1 FROM public.devoluciones d LEFT JOIN public.personal_biblioteca pb ON pb.id_personal = d.id_personal WHERE pb.id_personal IS NULL)
       OR EXISTS (SELECT 1 FROM public.ventas v LEFT JOIN public.libros l ON l.id_libro = v.id_libro WHERE l.id_libro IS NULL)
       OR EXISTS (SELECT 1 FROM public.ventas v LEFT JOIN public.bibliotecas b ON b.id_biblioteca = v.id_biblioteca WHERE b.id_biblioteca IS NULL)
       OR EXISTS (SELECT 1 FROM public.ventas v LEFT JOIN public.personal_biblioteca pb ON pb.id_personal = v.id_personal WHERE pb.id_personal IS NULL) THEN
        RAISE EXCEPTION 'Hay referencias huérfanas; resolverlas antes de crear claves foráneas';
    END IF;
END $$;

ALTER TABLE public.roles
    ADD CONSTRAINT uk_roles_nombre_rol UNIQUE (nombre_rol);
ALTER TABLE public.personal_biblioteca
    ADD CONSTRAINT uk_personal_usuario_biblioteca UNIQUE (id_usuario, id_biblioteca);

CREATE UNIQUE INDEX ux_bibliotecas_correo_lower
    ON public.bibliotecas (lower(correo))
    WHERE correo IS NOT NULL;

ALTER TABLE public.usuarios ADD CONSTRAINT fk_usuarios_rol
    FOREIGN KEY (id_rol) REFERENCES public.roles (id_rol) NOT VALID;
ALTER TABLE public.personal_biblioteca ADD CONSTRAINT fk_personal_usuario
    FOREIGN KEY (id_usuario) REFERENCES public.usuarios (id_usuario) NOT VALID;
ALTER TABLE public.personal_biblioteca ADD CONSTRAINT fk_personal_biblioteca
    FOREIGN KEY (id_biblioteca) REFERENCES public.bibliotecas (id_biblioteca) NOT VALID;
ALTER TABLE public.libros ADD CONSTRAINT fk_libros_categoria
    FOREIGN KEY (id_categoria) REFERENCES public.categorias (id_categoria) NOT VALID;
ALTER TABLE public.libros ADD CONSTRAINT fk_libros_clasificacion
    FOREIGN KEY (id_clasificacion) REFERENCES public.clasificaciones (id_clasificacion) NOT VALID;
ALTER TABLE public.libros ADD CONSTRAINT fk_libros_biblioteca
    FOREIGN KEY (id_biblioteca) REFERENCES public.bibliotecas (id_biblioteca) NOT VALID;
ALTER TABLE public.reservas ADD CONSTRAINT fk_reservas_usuario
    FOREIGN KEY (id_usuario) REFERENCES public.usuarios (id_usuario) NOT VALID;
ALTER TABLE public.reservas ADD CONSTRAINT fk_reservas_libro
    FOREIGN KEY (id_libro) REFERENCES public.libros (id_libro) NOT VALID;
ALTER TABLE public.prestamos ADD CONSTRAINT fk_prestamos_usuario
    FOREIGN KEY (id_usuario) REFERENCES public.usuarios (id_usuario) NOT VALID;
ALTER TABLE public.prestamos ADD CONSTRAINT fk_prestamos_libro
    FOREIGN KEY (id_libro) REFERENCES public.libros (id_libro) NOT VALID;
ALTER TABLE public.prestamos ADD CONSTRAINT fk_prestamos_biblioteca
    FOREIGN KEY (id_biblioteca) REFERENCES public.bibliotecas (id_biblioteca) NOT VALID;
ALTER TABLE public.prestamos ADD CONSTRAINT fk_prestamos_personal
    FOREIGN KEY (id_personal) REFERENCES public.personal_biblioteca (id_personal) NOT VALID;
ALTER TABLE public.devoluciones ADD CONSTRAINT fk_devoluciones_prestamo
    FOREIGN KEY (id_prestamo) REFERENCES public.prestamos (id_prestamo) NOT VALID;
ALTER TABLE public.devoluciones ADD CONSTRAINT fk_devoluciones_biblioteca
    FOREIGN KEY (id_biblioteca) REFERENCES public.bibliotecas (id_biblioteca) NOT VALID;
ALTER TABLE public.devoluciones ADD CONSTRAINT fk_devoluciones_personal
    FOREIGN KEY (id_personal) REFERENCES public.personal_biblioteca (id_personal) NOT VALID;
ALTER TABLE public.ventas ADD CONSTRAINT fk_ventas_libro
    FOREIGN KEY (id_libro) REFERENCES public.libros (id_libro) NOT VALID;
ALTER TABLE public.ventas ADD CONSTRAINT fk_ventas_biblioteca
    FOREIGN KEY (id_biblioteca) REFERENCES public.bibliotecas (id_biblioteca) NOT VALID;
ALTER TABLE public.ventas ADD CONSTRAINT fk_ventas_personal
    FOREIGN KEY (id_personal) REFERENCES public.personal_biblioteca (id_personal) NOT VALID;

ALTER TABLE public.usuarios VALIDATE CONSTRAINT fk_usuarios_rol;
ALTER TABLE public.personal_biblioteca VALIDATE CONSTRAINT fk_personal_usuario;
ALTER TABLE public.personal_biblioteca VALIDATE CONSTRAINT fk_personal_biblioteca;
ALTER TABLE public.libros VALIDATE CONSTRAINT fk_libros_categoria;
ALTER TABLE public.libros VALIDATE CONSTRAINT fk_libros_clasificacion;
ALTER TABLE public.libros VALIDATE CONSTRAINT fk_libros_biblioteca;
ALTER TABLE public.reservas VALIDATE CONSTRAINT fk_reservas_usuario;
ALTER TABLE public.reservas VALIDATE CONSTRAINT fk_reservas_libro;
ALTER TABLE public.prestamos VALIDATE CONSTRAINT fk_prestamos_usuario;
ALTER TABLE public.prestamos VALIDATE CONSTRAINT fk_prestamos_libro;
ALTER TABLE public.prestamos VALIDATE CONSTRAINT fk_prestamos_biblioteca;
ALTER TABLE public.prestamos VALIDATE CONSTRAINT fk_prestamos_personal;
ALTER TABLE public.devoluciones VALIDATE CONSTRAINT fk_devoluciones_prestamo;
ALTER TABLE public.devoluciones VALIDATE CONSTRAINT fk_devoluciones_biblioteca;
ALTER TABLE public.devoluciones VALIDATE CONSTRAINT fk_devoluciones_personal;
ALTER TABLE public.ventas VALIDATE CONSTRAINT fk_ventas_libro;
ALTER TABLE public.ventas VALIDATE CONSTRAINT fk_ventas_biblioteca;
ALTER TABLE public.ventas VALIDATE CONSTRAINT fk_ventas_personal;

COMMIT;
