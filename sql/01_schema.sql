--Tabla de usuarios para login

create table cat_roles (
    id_rol integer generated always as identity primary key,
    descripcion varchar(50) unique not null
);

insert into cat_roles (descripcion) values ('ADMINISTRADOR'), ('TECNICO');

create table tbl_usuarios (
    id_usuario integer generated always as identity primary key,
    usuario varchar (100) unique not null,
    password_hash varchar (100) not null,
    id_rol integer not null references cat_roles(id_rol)
);

create table cat_roles(
    id_rol integer generated always as identity primary key,
    descripcion varchar (50) not null
);

alter table tbl_usurios (
    add column rol_usuario integer unique not null references cat_rol (id_rol),
    );

--Tabla de personas
create table tbl_personas (
    id_persona integer generated always as identity primary key,
    nombre varchar (150) not null,
    apellido varchar(150) not null,
    telefono varchar(15),
    estado varchar (20) not null default 'Activo'
);

--Tabla de clientes
create table tbl_clientes(
    id_cliente integer generated always as identity primary key,
    id_persona integer unique not null references tbl_personas(id_persona),
    domicilio varchar(150),
    correo varchar(150)
);


-- Tabla de vehículos
create table tbl_unidades (
    id_unidad integer generated always as identity primary key ,
    numero_unidad varchar (20) unique not null,
    placas varchar (15) unique not null,
    estado varchar (20) not null default 'Disponible'
);

-- Tabla de rutas
create table tbl_rutas (
    id_ruta integer generated always as identity primary key,
    nombre varchar (50) unique not null,
    zona varchar (100) not null,
    estado varchar (20) not null default 'Activa'
);

--Tabla de tecnicos
create table tbl_tecnicos(
    id_tecnico integer generated always as identity primary key,
    id_persona integer unique not null references tbl_personas(id_persona),
    especialidad varchar(80),
    id_unidad integer references tbl_unidades(id_unidad),
    id_ruta integer references tbl_rutas(id_ruta)
);

alter table tbl_usuarios
    add column id_tecnico integer unique references tbl_tecnicos(id_tecnico);

-- Tabla de servicios ofrecidos
create table tbl_servicios (
    id_servicio integer generated always as identity primary key,
    nombre varchar(80) unique not null,
    descripcion varchar (150),
    precio numeric (10, 2) not null,
    estado varchar (20)not null default 'Activo'
);

--Tabla de contratos
create table tbl_contratos (
    id_contrato integer generated always as identity primary key,
    id_cliente integer not null  references tbl_clientes(id_cliente),
    id_tecnico integer not null references tbl_tecnicos(id_tecnico),
    id_servicio integer not null references tbl_servicios(id_servicio),
    fecha_visita date not null,
    estado varchar(20) not null default 'Pendiente'
);

