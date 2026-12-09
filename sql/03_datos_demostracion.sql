-- =====================================================
-- DATOS DE DEMOSTRACIÓN PARA POOLSYNC
-- Ejecutar después de sql/01_schema.sql
-- =====================================================

begin;

-- 1. PERSONAS QUE SERÁN CLIENTES
insert into tbl_personas
    (nombre, apellido, telefono, estado)
values
    ('Carlos', 'Hernández', '7751234567', 'Activo'),
    ('María', 'López', '7752345678', 'Activo'),
    ('Roberto', 'Sánchez', '7753456789', 'Activo');

-- 2. CLIENTES
-- Se relacionan usando el nombre y teléfono de cada persona.
insert into tbl_clientes
    (id_persona, domicilio, correo)
values
    (
        (select id_persona
         from tbl_personas
         where nombre = 'Carlos'
           and apellido = 'Hernández'
           and telefono = '7751234567'),
        'Colonia Centro, Tulancingo, Hidalgo',
        'carlos.hernandez@example.com'
    ),
    (
        (select id_persona
         from tbl_personas
         where nombre = 'María'
           and apellido = 'López'
           and telefono = '7752345678'),
        'Jardines del Sur, Tulancingo, Hidalgo',
        'maria.lopez@example.com'
    ),
    (
        (select id_persona
         from tbl_personas
         where nombre = 'Roberto'
           and apellido = 'Sánchez'
           and telefono = '7753456789'),
        'Fraccionamiento La Morena, Tulancingo, Hidalgo',
        'roberto.sanchez@example.com'
    );

-- 3. PERSONAS QUE SERÁN TÉCNICOS
insert into tbl_personas
    (nombre, apellido, telefono, estado)
values
    ('Sofía', 'Santos', '7754567890', 'Activo'),
    ('Miguel', 'Ramírez', '7755678901', 'Activo'),
    ('Laura', 'Gómez', '7756789012', 'Activo');

-- 4. UNIDADES
-- Dos estarán asignadas y una quedará disponible para demostrar reasignación.
insert into tbl_unidades
    (numero_unidad, placas, estado)
values
    ('UN-001', 'HGA-101-A', 'Asignada'),
    ('UN-002', 'HGA-202-B', 'Asignada'),
    ('UN-003', 'HGA-303-C', 'Disponible');

-- 5. RUTAS
insert into tbl_rutas
    (nombre, zona, estado)
values
    ('Ruta Centro', 'Centro de Tulancingo', 'Activa'),
    ('Ruta Zona Plateada', 'Zona plateada de Tulancingo', 'Activa'),
    ('Ruta Sur', 'Zona sur de Tulancingo', 'Activa');

-- 6. TÉCNICOS
-- El tercer técnico queda sin unidad y ruta para demostrar la asignación.
insert into tbl_tecnicos
    (id_persona, especialidad, id_unidad, id_ruta)
values
    (
        (select id_persona
         from tbl_personas
         where nombre = 'Sofía'
           and apellido = 'Santos'
           and telefono = '7754567890'),
        'Mantenimiento preventivo',
        (select id_unidad
         from tbl_unidades
         where numero_unidad = 'UN-001'),
        (select id_ruta
         from tbl_rutas
         where nombre = 'Ruta Centro')
    ),
    (
        (select id_persona
         from tbl_personas
         where nombre = 'Miguel'
           and apellido = 'Ramírez'
           and telefono = '7755678901'),
        'Reparación de bombas',
        (select id_unidad
         from tbl_unidades
         where numero_unidad = 'UN-002'),
        (select id_ruta
         from tbl_rutas
         where nombre = 'Ruta Norte')
    ),
    (
        (select id_persona
         from tbl_personas
         where nombre = 'Laura'
           and apellido = 'Gómez'
           and telefono = '7756789012'),
        'Tratamiento químico',
        null,
        null
    );

-- 7. SERVICIOS
insert into tbl_servicios
    (nombre, descripcion, precio, estado)
values
    (
        'Limpieza general',
        'Limpieza de alberca y retiro de residuos',
        850.00,
        'Activo'
    ),
    (
        'Mantenimiento preventivo',
        'Revisión de bomba, filtro y niveles químicos',
        1250.00,
        'Activo'
    ),
    (
        'Reparación de bomba',
        'Diagnóstico y reparación básica de la bomba',
        2200.00,
        'Activo'
    ),
    (
        'Servicio de prueba',
        'Registro creado para demostrar actualización y eliminación',
        100.00,
        'Activo'
    );

-- 8. CONTRATOS
insert into tbl_contratos
    (id_cliente, id_tecnico, id_servicio, fecha_visita, estado)
values
    (
        (select c.id_cliente
         from tbl_clientes c
         join tbl_personas p on p.id_persona = c.id_persona
         where p.nombre = 'Carlos'
           and p.apellido = 'Hernández'),
        (select t.id_tecnico
         from tbl_tecnicos t
         join tbl_personas p on p.id_persona = t.id_persona
         where p.nombre = 'Sofía'
           and p.apellido = 'Santos'),
        (select id_servicio
         from tbl_servicios
         where nombre = 'Limpieza general'),
        current_date + 2,
        'Pendiente'
    ),
    (
        (select c.id_cliente
         from tbl_clientes c
         join tbl_personas p on p.id_persona = c.id_persona
         where p.nombre = 'María'
           and p.apellido = 'López'),
        (select t.id_tecnico
         from tbl_tecnicos t
         join tbl_personas p on p.id_persona = t.id_persona
         where p.nombre = 'Miguel'
           and p.apellido = 'Ramírez'),
        (select id_servicio
         from tbl_servicios
         where nombre = 'Reparación de bomba'),
        current_date + 4,
        'Confirmado'
    ),
    (
        (select c.id_cliente
         from tbl_clientes c
         join tbl_personas p on p.id_persona = c.id_persona
         where p.nombre = 'Roberto'
           and p.apellido = 'Sánchez'),
        (select t.id_tecnico
         from tbl_tecnicos t
         join tbl_personas p on p.id_persona = t.id_persona
         where p.nombre = 'Sofía'
           and p.apellido = 'Santos'),
        (select id_servicio
         from tbl_servicios
         where nombre = 'Mantenimiento preventivo'),
        current_date + 7,
        'Pendiente'
    );

commit;