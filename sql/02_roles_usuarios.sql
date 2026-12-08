-- Ejecutar una sola vez en bases creadas antes de agregar roles.

create table if not exists cat_roles (
    id_rol integer generated always as identity primary key,
    descripcion varchar(50) unique not null
);

insert into cat_roles (descripcion)
values ('ADMINISTRADOR'), ('TECNICO')
on conflict (descripcion) do nothing;

alter table tbl_usuarios add column if not exists id_rol integer;
alter table tbl_usuarios add column if not exists id_tecnico integer;

update tbl_usuarios
set id_rol = (select id_rol from cat_roles where descripcion = 'ADMINISTRADOR')
where id_rol is null;

alter table tbl_usuarios alter column id_rol set not null;

do $$
begin
    if not exists (select 1 from pg_constraint where conname = 'fk_usuarios_roles') then
        alter table tbl_usuarios
            add constraint fk_usuarios_roles foreign key (id_rol) references cat_roles(id_rol);
    end if;

    if not exists (select 1 from pg_constraint where conname = 'fk_usuarios_tecnicos') then
        alter table tbl_usuarios
            add constraint fk_usuarios_tecnicos foreign key (id_tecnico) references tbl_tecnicos(id_tecnico);
    end if;

    if not exists (select 1 from pg_constraint where conname = 'uq_usuarios_tecnico') then
        alter table tbl_usuarios
            add constraint uq_usuarios_tecnico unique (id_tecnico);
    end if;
end $$;
