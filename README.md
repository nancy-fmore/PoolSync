# PoolSync

PoolSync es una aplicación de consola desarrollada en Java para apoyar la administración de una empresa dedicada al mantenimiento de albercas.

El sistema permite gestionar clientes, técnicos, unidades, rutas, servicios y contratos de visita. La información se almacena de manera persistente en una base de datos PostgreSQL.

## Funcionalidades

- Inicio de sesión con roles de administrador y técnico.
- Registro y consulta de clientes.
- Registro y consulta de unidades.
- Registro y consulta de rutas.
- Registro y asignación de técnicos.
- CRUD completo de servicios.
- Registro y seguimiento de contratos.
- Consulta de contratos por cliente y técnico.
- Cambio de estado y reprogramación de contratos.
- Demostración de los cuatro pilares de POO.

## Tecnologías

- Java 21
- PostgreSQL
- JDBC
- Maven
- IntelliJ IDEA

## Requisitos

- JDK 21
- PostgreSQL
- Maven
- Una base de datos llamada `poolsync1`

## Configuración de la base de datos

Para una instalación nueva, ejecutar:

```text
sql/01_schema.sql