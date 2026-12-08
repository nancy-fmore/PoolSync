package com.poolsync.dao;

import com.poolsync.modelo.Cliente;
import com.poolsync.modelo.Contrato;
import com.poolsync.modelo.ContratoDetalle;
import com.poolsync.modelo.Ruta;
import com.poolsync.modelo.Tecnico;
import com.poolsync.modelo.Unidad;
import com.poolsync.util.Conexion;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class AdministracionDAO {

    public List<Unidad> obtenerUnidadesDisponibles() {
        List<Unidad> unidades = new ArrayList<>();
        String sql = "select id_unidad, numero_unidad, placas, estado from tbl_unidades " +
                "where lower(estado) = 'disponible' order by numero_unidad";
        try (Connection connection = Conexion.getConnection()) {
            if (connection == null) return unidades;
            try (PreparedStatement statement = connection.prepareStatement(sql);
                 ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    unidades.add(new Unidad(resultSet.getInt("id_unidad"),
                            resultSet.getString("numero_unidad"), resultSet.getString("placas"),
                            resultSet.getString("estado")));
                }
            }
        } catch (SQLException e) {
            System.out.println("No se pudieron consultar las unidades: " + e.getMessage());
        }
        return unidades;
    }

    public List<Unidad> obtenerUnidadesParaReasignacion(int idTecnico) {
        List<Unidad> unidades = new ArrayList<>();
        String sql = "select u.id_unidad, u.numero_unidad, u.placas, u.estado from tbl_unidades u " +
                "where lower(u.estado) = 'disponible' or u.id_unidad = " +
                "(select id_unidad from tbl_tecnicos where id_tecnico = ?) order by u.numero_unidad";
        try (Connection connection = Conexion.getConnection()) {
            if (connection == null) return unidades;
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, idTecnico);
                try (ResultSet resultSet = statement.executeQuery()) {
                    while (resultSet.next()) {
                        unidades.add(new Unidad(resultSet.getInt("id_unidad"),
                                resultSet.getString("numero_unidad"), resultSet.getString("placas"),
                                resultSet.getString("estado")));
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("No se pudieron consultar las unidades: " + e.getMessage());
        }
        return unidades;
    }

    public List<Ruta> obtenerRutasActivas() {
        List<Ruta> rutas = new ArrayList<>();
        String sql = "select id_ruta, nombre, zona, estado from tbl_rutas " +
                "where lower(estado) = 'activa' order by nombre";
        try (Connection connection = Conexion.getConnection()) {
            if (connection == null) return rutas;
            try (PreparedStatement statement = connection.prepareStatement(sql);
                 ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    rutas.add(new Ruta(resultSet.getInt("id_ruta"), resultSet.getString("nombre"),
                            resultSet.getString("zona"), resultSet.getString("estado")));
                }
            }
        } catch (SQLException e) {
            System.out.println("No se pudieron consultar las rutas: " + e.getMessage());
        }
        return rutas;
    }

    public List<Cliente> obtenerClientesActivos() {
        List<Cliente> clientes = new ArrayList<>();
        String sql = "select c.id_cliente, p.id_persona, p.nombre, p.apellido, p.telefono, " +
                "p.estado, c.domicilio, c.correo from tbl_clientes c " +
                "join tbl_personas p on p.id_persona = c.id_persona " +
                "where lower(p.estado) = 'activo' order by p.nombre, p.apellido";
        try (Connection connection = Conexion.getConnection()) {
            if (connection == null) return clientes;
            try (PreparedStatement statement = connection.prepareStatement(sql);
                 ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Cliente cliente = new Cliente(resultSet.getString("nombre"), resultSet.getString("apellido"),
                            resultSet.getString("telefono"), resultSet.getString("estado"),
                            resultSet.getInt("id_cliente"), resultSet.getString("domicilio"),
                            resultSet.getString("correo"));
                    cliente.setIdPersona(resultSet.getInt("id_persona"));
                    clientes.add(cliente);
                }
            }
        } catch (SQLException e) {
            System.out.println("No se pudieron consultar los clientes: " + e.getMessage());
        }
        return clientes;
    }

    public List<Tecnico> obtenerTecnicosActivos() {
        List<Tecnico> tecnicos = new ArrayList<>();
        String sql = "select t.id_tecnico, p.id_persona, p.nombre, p.apellido, p.telefono, p.estado, " +
                "t.especialidad, t.id_unidad, t.id_ruta from tbl_tecnicos t " +
                "join tbl_personas p on p.id_persona = t.id_persona " +
                "where lower(p.estado) = 'activo' order by p.nombre, p.apellido";
        try (Connection connection = Conexion.getConnection()) {
            if (connection == null) return tecnicos;
            try (PreparedStatement statement = connection.prepareStatement(sql);
                 ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Tecnico tecnico = new Tecnico(resultSet.getString("nombre"), resultSet.getString("apellido"),
                            resultSet.getString("telefono"), resultSet.getString("estado"),
                            resultSet.getInt("id_tecnico"), resultSet.getString("especialidad"),
                            resultSet.getInt("id_unidad"), resultSet.getInt("id_ruta"));
                    tecnico.setIdPersona(resultSet.getInt("id_persona"));
                    tecnicos.add(tecnico);
                }
            }
        } catch (SQLException e) {
            System.out.println("No se pudieron consultar los tecnicos: " + e.getMessage());
        }
        return tecnicos;
    }

    public List<Tecnico> obtenerTecnicosSinAsignacion() {
        List<Tecnico> tecnicos = new ArrayList<>();
        String sql = "select t.id_tecnico, p.id_persona, p.nombre, p.apellido, p.telefono, p.estado, " +
                "t.especialidad from tbl_tecnicos t join tbl_personas p on p.id_persona = t.id_persona " +
                "where lower(p.estado) = 'activo' and (t.id_unidad is null or t.id_ruta is null) " +
                "order by p.nombre, p.apellido";
        try (Connection connection = Conexion.getConnection()) {
            if (connection == null) return tecnicos;
            try (PreparedStatement statement = connection.prepareStatement(sql);
                 ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Tecnico tecnico = new Tecnico(resultSet.getString("nombre"), resultSet.getString("apellido"),
                            resultSet.getString("telefono"), resultSet.getString("estado"),
                            resultSet.getInt("id_tecnico"), resultSet.getString("especialidad"), 0, 0);
                    tecnico.setIdPersona(resultSet.getInt("id_persona"));
                    tecnicos.add(tecnico);
                }
            }
        } catch (SQLException e) {
            System.out.println("No se pudieron consultar los tecnicos pendientes: " + e.getMessage());
        }
        return tecnicos;
    }

    public void registrarUnidad(Unidad unidad) {
        String sql = "insert into tbl_unidades (numero_unidad, placas, estado) values (?, ?, ?)";
        try (Connection connection = Conexion.getConnection()) {
            if (connection == null) return;
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, unidad.getNumeroUnidad());
                statement.setString(2, unidad.getPlacas());
                statement.setString(3, unidad.getEstado());
                statement.executeUpdate();
                System.out.println("Unidad registrada correctamente.");
            }
        } catch (SQLException e) {
            System.out.println("No se pudo registrar la unidad: " + e.getMessage());
        }
    }

    public void mostrarUnidades() {
        String sql = "select id_unidad, numero_unidad, placas, estado from tbl_unidades order by id_unidad";
        try (Connection connection = Conexion.getConnection()) {
            if (connection == null) return;
            try (PreparedStatement statement = connection.prepareStatement(sql);
                 ResultSet resultSet = statement.executeQuery()) {
                boolean hayRegistros = false;
                while (resultSet.next()) {
                    hayRegistros = true;
                    System.out.printf("Unidad: %s | Placas: %s | Estado: %s%n",
                            resultSet.getString("numero_unidad"),
                            resultSet.getString("placas"), resultSet.getString("estado"));
                }
                if (!hayRegistros) System.out.println("No hay unidades registradas.");
            }
        } catch (SQLException e) {
            System.out.println("No se pudieron consultar las unidades: " + e.getMessage());
        }
    }

    public void registrarRuta(Ruta ruta) {
        String sql = "insert into tbl_rutas (nombre, zona, estado) values (?, ?, ?)";
        try (Connection connection = Conexion.getConnection()) {
            if (connection == null) return;
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, ruta.getNombre());
                statement.setString(2, ruta.getZona());
                statement.setString(3, ruta.getEstado());
                statement.executeUpdate();
                System.out.println("Ruta registrada correctamente.");
            }
        } catch (SQLException e) {
            System.out.println("No se pudo registrar la ruta: " + e.getMessage());
        }
    }

    public void mostrarRutas() {
        String sql = "select id_ruta, nombre, zona, estado from tbl_rutas order by id_ruta";
        try (Connection connection = Conexion.getConnection()) {
            if (connection == null) return;
            try (PreparedStatement statement = connection.prepareStatement(sql);
                 ResultSet resultSet = statement.executeQuery()) {
                boolean hayRegistros = false;
                while (resultSet.next()) {
                    hayRegistros = true;
                    System.out.printf("Ruta: %s | Zona: %s | Estado: %s%n",
                            resultSet.getString("nombre"),
                            resultSet.getString("zona"), resultSet.getString("estado"));
                }
                if (!hayRegistros) System.out.println("No hay rutas registradas.");
            }
        } catch (SQLException e) {
            System.out.println("No se pudieron consultar las rutas: " + e.getMessage());
        }
    }

    public void registrarCliente(Cliente cliente) {
        String sqlPersona = "insert into tbl_personas (nombre, apellido, telefono, estado) values (?, ?, ?, ?)";
        String sqlCliente = "insert into tbl_clientes (id_persona, domicilio, correo) values (?, ?, ?)";
        Connection connection = Conexion.getConnection();
        if (connection == null) return;
        try (connection) {
            connection.setAutoCommit(false);
            try (PreparedStatement persona = connection.prepareStatement(sqlPersona, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement clienteStatement = connection.prepareStatement(sqlCliente)) {
                persona.setString(1, cliente.getNombre());
                persona.setString(2, cliente.getApellido());
                persona.setString(3, cliente.getTelefono());
                persona.setString(4, cliente.getEstado());
                persona.executeUpdate();
                try (ResultSet claves = persona.getGeneratedKeys()) {
                    if (!claves.next()) throw new SQLException("No se obtuvo el ID de persona");
                    int idPersona = claves.getInt(1);
                    clienteStatement.setInt(1, idPersona);
                    clienteStatement.setString(2, cliente.getDomicilio());
                    clienteStatement.setString(3, cliente.getCorreo());
                    clienteStatement.executeUpdate();
                    cliente.setIdPersona(idPersona);
                }
                connection.commit();
                System.out.println("Cliente registrado correctamente.");
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        } catch (SQLException e) {
            System.out.println("No se pudo registrar el cliente: " + e.getMessage());
        }
    }

    public void mostrarClientes() {
        String sql = "select c.id_cliente, p.nombre, p.apellido, p.telefono, c.domicilio, c.correo, p.estado " +
                "from tbl_clientes c join tbl_personas p on p.id_persona = c.id_persona order by c.id_cliente";
        try (Connection connection = Conexion.getConnection()) {
            if (connection == null) return;
            try (PreparedStatement statement = connection.prepareStatement(sql);
                 ResultSet resultSet = statement.executeQuery()) {
                boolean hayRegistros = false;
                while (resultSet.next()) {
                    hayRegistros = true;
                    System.out.printf("%s %s | Telefono: %s | Domicilio: %s | Correo: %s | %s%n",
                            resultSet.getString("nombre"),
                            resultSet.getString("apellido"), resultSet.getString("telefono"),
                            resultSet.getString("domicilio"), resultSet.getString("correo"),
                            resultSet.getString("estado"));
                }
                if (!hayRegistros) System.out.println("No hay clientes registrados.");
            }
        } catch (SQLException e) {
            System.out.println("No se pudieron consultar los clientes: " + e.getMessage());
        }
    }

    public void registrarTecnico(Tecnico tecnico) {
        String sqlPersona = "insert into tbl_personas (nombre, apellido, telefono, estado) values (?, ?, ?, ?)";
        String sqlTecnico = "insert into tbl_tecnicos (id_persona, especialidad, id_unidad, id_ruta) values (?, ?, null, null)";
        Connection connection = Conexion.getConnection();
        if (connection == null) return;
        try (connection) {
            connection.setAutoCommit(false);
            try (PreparedStatement persona = connection.prepareStatement(sqlPersona, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement tecnicoStatement = connection.prepareStatement(sqlTecnico)) {
                persona.setString(1, tecnico.getNombre());
                persona.setString(2, tecnico.getApellido());
                persona.setString(3, tecnico.getTelefono());
                persona.setString(4, tecnico.getEstado());
                persona.executeUpdate();
                try (ResultSet claves = persona.getGeneratedKeys()) {
                    if (!claves.next()) throw new SQLException("No se obtuvo el ID de persona");
                    int idPersona = claves.getInt(1);
                    tecnicoStatement.setInt(1, idPersona);
                    tecnicoStatement.setString(2, tecnico.getEspecialidad());
                    tecnicoStatement.executeUpdate();
                    tecnico.setIdPersona(idPersona);
                }
                connection.commit();
                System.out.println("Tecnico registrado correctamente.");
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        } catch (SQLException e) {
            System.out.println("No se pudo registrar el tecnico: " + e.getMessage());
        }
    }

    public void asignarTecnico(int idTecnico, int idUnidad, int idRuta) {
        String sqlTecnico = "update tbl_tecnicos set id_unidad = ?, id_ruta = ? " +
                "where id_tecnico = ? and (id_unidad is null or id_ruta is null)";
        String sqlUnidad = "update tbl_unidades set estado = 'Asignada' " +
                "where id_unidad = ? and lower(estado) = 'disponible'";
        Connection connection = Conexion.getConnection();
        if (connection == null) return;
        try (connection) {
            connection.setAutoCommit(false);
            try (PreparedStatement tecnicoStatement = connection.prepareStatement(sqlTecnico);
                 PreparedStatement unidadStatement = connection.prepareStatement(sqlUnidad)) {
                unidadStatement.setInt(1, idUnidad);
                if (unidadStatement.executeUpdate() == 0) {
                    throw new SQLException("La unidad seleccionada ya no esta disponible");
                }
                tecnicoStatement.setInt(1, idUnidad);
                tecnicoStatement.setInt(2, idRuta);
                tecnicoStatement.setInt(3, idTecnico);
                if (tecnicoStatement.executeUpdate() == 0) {
                    throw new SQLException("El tecnico ya tiene asignacion o no existe");
                }
                connection.commit();
                System.out.println("Unidad y ruta asignadas correctamente.");
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        } catch (SQLException e) {
            System.out.println("No se pudo realizar la asignacion: " + e.getMessage());
        }
    }

    public void reasignarTecnico(int idTecnico, int idUnidadNueva, int idRutaNueva) {
        String consultar = "select id_unidad, id_ruta from tbl_tecnicos where id_tecnico = ?";
        String reservar = "update tbl_unidades set estado = 'Asignada' where id_unidad = ? " +
                "and (lower(estado) = 'disponible' or id_unidad = ?)";
        String actualizar = "update tbl_tecnicos set id_unidad = ?, id_ruta = ? where id_tecnico = ?";
        String liberar = "update tbl_unidades set estado = 'Disponible' where id_unidad = ?";
        Connection connection = Conexion.getConnection();
        if (connection == null) return;
        try (connection) {
            connection.setAutoCommit(false);
            int idUnidadAnterior;
            int idRutaAnterior;
            try (PreparedStatement statement = connection.prepareStatement(consultar)) {
                statement.setInt(1, idTecnico);
                try (ResultSet resultSet = statement.executeQuery()) {
                    if (!resultSet.next()) throw new SQLException("El tecnico no existe");
                    idUnidadAnterior = resultSet.getInt("id_unidad");
                    idRutaAnterior = resultSet.getInt("id_ruta");
                }
            }
            if (idUnidadAnterior == idUnidadNueva && idRutaAnterior == idRutaNueva) {
                System.out.println("El tecnico ya tiene asignadas esa unidad y esa ruta. No se realizaron cambios.");
                return;
            }
            try (PreparedStatement statement = connection.prepareStatement(reservar)) {
                statement.setInt(1, idUnidadNueva);
                statement.setInt(2, idUnidadAnterior);
                if (statement.executeUpdate() == 0) throw new SQLException("La nueva unidad no esta disponible");
            }
            try (PreparedStatement statement = connection.prepareStatement(actualizar)) {
                statement.setInt(1, idUnidadNueva);
                statement.setInt(2, idRutaNueva);
                statement.setInt(3, idTecnico);
                statement.executeUpdate();
            }
            if (idUnidadAnterior > 0 && idUnidadAnterior != idUnidadNueva) {
                try (PreparedStatement statement = connection.prepareStatement(liberar)) {
                    statement.setInt(1, idUnidadAnterior);
                    statement.executeUpdate();
                }
            }
            connection.commit();
            System.out.println("Asignacion actualizada correctamente.");
        } catch (SQLException e) {
            try {
                if (!connection.isClosed()) connection.rollback();
            } catch (SQLException ignored) {
            }
            System.out.println("No se pudo cambiar la asignacion: " + e.getMessage());
        }
    }

    public void mostrarTecnicos() {
        String sql = "select t.id_tecnico, p.nombre, p.apellido, t.especialidad, " +
                "coalesce(u.numero_unidad, 'Sin asignar') as numero_unidad, " +
                "coalesce(r.nombre, 'Sin asignar') as ruta, p.estado " +
                "from tbl_tecnicos t join tbl_personas p on p.id_persona = t.id_persona " +
                "left join tbl_unidades u on u.id_unidad = t.id_unidad " +
                "left join tbl_rutas r on r.id_ruta = t.id_ruta order by t.id_tecnico";
        try (Connection connection = Conexion.getConnection()) {
            if (connection == null) return;
            try (PreparedStatement statement = connection.prepareStatement(sql);
                 ResultSet resultSet = statement.executeQuery()) {
                boolean hayRegistros = false;
                while (resultSet.next()) {
                    hayRegistros = true;
                    System.out.printf("%s %s | Especialidad: %s | Unidad: %s | Ruta: %s | %s%n",
                            resultSet.getString("nombre"),
                            resultSet.getString("apellido"), resultSet.getString("especialidad"),
                            resultSet.getString("numero_unidad"), resultSet.getString("ruta"),
                            resultSet.getString("estado"));
                }
                if (!hayRegistros) System.out.println("No hay tecnicos registrados.");
            }
        } catch (SQLException e) {
            System.out.println("No se pudieron consultar los tecnicos: " + e.getMessage());
        }
    }

    public void mostrarTecnico(int idTecnico) {
        String sql = "select p.nombre, p.apellido, t.especialidad, " +
                "coalesce(u.numero_unidad, 'Sin asignar') as numero_unidad, " +
                "coalesce(u.placas, 'Sin asignar') as placas, " +
                "coalesce(r.nombre, 'Sin asignar') as ruta, " +
                "coalesce(r.zona, 'Sin asignar') as zona, p.estado " +
                "from tbl_tecnicos t join tbl_personas p on p.id_persona = t.id_persona " +
                "left join tbl_unidades u on u.id_unidad = t.id_unidad " +
                "left join tbl_rutas r on r.id_ruta = t.id_ruta where t.id_tecnico = ?";
        try (Connection connection = Conexion.getConnection()) {
            if (connection == null) return;
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, idTecnico);
                try (ResultSet resultSet = statement.executeQuery()) {
                    if (resultSet.next()) {
                        System.out.printf("Tecnico: %s %s%nEspecialidad: %s%nUnidad: %s | Placas: %s%nRuta: %s | Zona: %s%nEstado: %s%n",
                                resultSet.getString("nombre"), resultSet.getString("apellido"),
                                resultSet.getString("especialidad"), resultSet.getString("numero_unidad"),
                                resultSet.getString("placas"), resultSet.getString("ruta"),
                                resultSet.getString("zona"), resultSet.getString("estado"));
                    } else {
                        System.out.println("No se encontro la informacion del tecnico.");
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("No se pudo consultar el tecnico: " + e.getMessage());
        }
    }

    public void registrarContrato(Contrato contrato) {
        String sql = "insert into tbl_contratos (id_cliente, id_tecnico, id_servicio, fecha_visita, estado) values (?, ?, ?, ?, ?)";
        try (Connection connection = Conexion.getConnection()) {
            if (connection == null) return;
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, contrato.getIdCliente());
                statement.setInt(2, contrato.getIdTecnico());
                statement.setInt(3, contrato.getIdServicio());
                statement.setDate(4, Date.valueOf(contrato.getFechaVisita()));
                statement.setString(5, contrato.getEstado());
                statement.executeUpdate();
                System.out.println("Contrato registrado correctamente.");
            }
        } catch (SQLException e) {
            System.out.println("No se pudo registrar el contrato: " + e.getMessage());
        }
    }

    public void mostrarContratos() {
        mostrarListaContratos(obtenerContratos());
    }

    public List<ContratoDetalle> obtenerContratos() {
        return consultarContratos("", null);
    }

    public List<ContratoDetalle> obtenerContratosPorCliente(int idCliente) {
        return consultarContratos(" where c.id_cliente = ? ", idCliente);
    }

    public List<ContratoDetalle> obtenerContratosPorTecnico(int idTecnico) {
        return consultarContratos(" where c.id_tecnico = ? ", idTecnico);
    }

    private List<ContratoDetalle> consultarContratos(String condicion, Integer idFiltro) {
        List<ContratoDetalle> contratos = new ArrayList<>();
        String sql = "select c.id_contrato, p.nombre || ' ' || p.apellido as cliente, " +
                "pt.nombre || ' ' || pt.apellido as tecnico, s.nombre as servicio, c.fecha_visita, c.estado " +
                ", coalesce(r.nombre, 'Sin asignar') as ruta, coalesce(u.numero_unidad, 'Sin asignar') as unidad " +
                "from tbl_contratos c join tbl_clientes cl on cl.id_cliente = c.id_cliente " +
                "join tbl_personas p on p.id_persona = cl.id_persona " +
                "join tbl_tecnicos t on t.id_tecnico = c.id_tecnico " +
                "join tbl_personas pt on pt.id_persona = t.id_persona " +
                "join tbl_servicios s on s.id_servicio = c.id_servicio " +
                "left join tbl_rutas r on r.id_ruta = t.id_ruta " +
                "left join tbl_unidades u on u.id_unidad = t.id_unidad " + condicion +
                "order by c.fecha_visita, c.id_contrato";
        try (Connection connection = Conexion.getConnection()) {
            if (connection == null) return contratos;
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                if (idFiltro != null) statement.setInt(1, idFiltro);
                try (ResultSet resultSet = statement.executeQuery()) {
                    while (resultSet.next()) {
                        contratos.add(new ContratoDetalle(
                                resultSet.getInt("id_contrato"), resultSet.getString("cliente"),
                                resultSet.getString("tecnico"), resultSet.getString("servicio"),
                                resultSet.getDate("fecha_visita").toLocalDate(),
                                resultSet.getString("estado"), resultSet.getString("ruta"),
                                resultSet.getString("unidad")
                        ));
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("No se pudieron consultar los contratos: " + e.getMessage());
        }
        return contratos;
    }

    public void mostrarListaContratos(List<ContratoDetalle> contratos) {
        if (contratos.isEmpty()) {
            System.out.println("No hay contratos para mostrar.");
            return;
        }
        for (ContratoDetalle contrato : contratos) {
            System.out.printf("Cliente: %s | Tecnico: %s | Servicio: %s | Fecha: %s | Estado: %s | Ruta: %s | Unidad: %s%n",
                    contrato.getCliente(), contrato.getTecnico(), contrato.getServicio(),
                    contrato.getFechaVisita(), contrato.getEstado(), contrato.getRuta(), contrato.getUnidad());
        }
    }

    public void actualizarContrato(int idContrato, String estado, java.time.LocalDate nuevaFecha) {
        String sql = "update tbl_contratos set estado = ?, fecha_visita = coalesce(?, fecha_visita) where id_contrato = ?";
        try (Connection connection = Conexion.getConnection()) {
            if (connection == null) return;
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, estado);
                if (nuevaFecha == null) statement.setNull(2, java.sql.Types.DATE);
                else statement.setDate(2, Date.valueOf(nuevaFecha));
                statement.setInt(3, idContrato);
                if (statement.executeUpdate() > 0) {
                    System.out.println("Contrato actualizado correctamente.");
                } else {
                    System.out.println("No se encontro el contrato.");
                }
            }
        } catch (SQLException e) {
            System.out.println("No se pudo actualizar el contrato: " + e.getMessage());
        }
    }
}
