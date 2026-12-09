package com.poolsync.dao;

import com.poolsync.modelo.Servicio;
import com.poolsync.util.Conexion;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;


public class ServicioDAO implements IServicioDAO {
    @Override
    public List<Servicio> obtenerServicios() {
        List<Servicio> servicios = new ArrayList<>();
        String sql = "select id_servicio, nombre, descripcion, precio, estado " +
                "from tbl_servicios order by nombre";
        try (Connection connection = Conexion.getConnection()) {
            if (connection == null) return servicios;
            try (PreparedStatement statement = connection.prepareStatement(sql);
                 ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    servicios.add(new Servicio(
                            resultSet.getInt("id_servicio"),
                            resultSet.getString("nombre"),
                            resultSet.getString("descripcion"),
                            resultSet.getDouble("precio"),
                            resultSet.getString("estado")
                    ));
                }
            }
        } catch (SQLException e) {
            System.out.println("No se pudieron consultar los servicios: " + e.getMessage());
        }
        return servicios;
    }

    @Override
    public List<Servicio> obtenerServiciosActivos() {
        List<Servicio> servicios = new ArrayList<>();
        String sql = "select id_servicio, nombre, descripcion, precio, estado " +
                "from tbl_servicios where lower(estado) = 'activo' order by nombre";
        try (Connection connection = Conexion.getConnection()) {
            if (connection == null) return servicios;
            try (PreparedStatement statement = connection.prepareStatement(sql);
                 ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    servicios.add(new Servicio(
                            resultSet.getInt("id_servicio"),
                            resultSet.getString("nombre"),
                            resultSet.getString("descripcion"),
                            resultSet.getDouble("precio"),
                            resultSet.getString("estado")
                    ));
                }
            }
        } catch (SQLException e) {
            System.out.println("No se pudieron consultar los servicios: " + e.getMessage());
        }
        return servicios;
    }

    @Override
    public void registrarServicio(Servicio servicio){
        String sql = "insert into tbl_servicios (nombre, descripcion, precio, estado ) values (?, ?, ?, ?)";
        Connection connection = Conexion.getConnection();
        if (connection == null){
            System.out.println("No se pudo registrar el servicio,la conexion fallo.");
            return;
        }try (PreparedStatement preparedStatement = connection.prepareStatement(sql)){
            preparedStatement.setString(1, servicio.getNombre());
            preparedStatement.setString(2, servicio.getDescripcion());
            preparedStatement.setDouble(3, servicio.getPrecio());
            preparedStatement.setString(4, servicio.getEstado());

            int filasAfectadas = preparedStatement.executeUpdate();
            if (filasAfectadas > 0){
                System.out.println("Servicio registrado correctamente");
            }else {
                System.out.println("No se pudo registrar el servicio");
            }
        }catch (SQLException e){
            System.out.println("algo salio mal..." + e.getMessage());
        }finally {
            try {
                connection.close();
            }catch (SQLException e){
                System.out.println("Error al cerrar la conexion..." + e.getMessage());
            }
        }
    }
    @Override
    public void mostrarServicios(){
        String sql = "select id_servicio, nombre, descripcion, precio, estado from tbl_servicios order by id_servicio";
        Connection connection = Conexion.getConnection();
        if (connection == null){
            System.out.println("No se pudieron consultar los registros.");
            return;
        }try (PreparedStatement preparedStatement = connection.prepareStatement(sql)){
            ResultSet resultSet = preparedStatement.executeQuery();

            while (resultSet.next()){
                int idServicio = resultSet.getInt("id_servicio");
                String nombre = resultSet.getString("nombre");
                String descripcion = resultSet.getString("descripcion");
                double precio = resultSet.getDouble("precio");
                String estado = resultSet.getString("estado");

                Servicio servicioEncontrado = new Servicio (idServicio, nombre, descripcion, precio, estado);

                System.out.printf("%s | %s | $%.2f | %s%n",
                        servicioEncontrado.getNombre(), servicioEncontrado.getDescripcion(),
                        servicioEncontrado.getPrecio(), servicioEncontrado.getEstado());
            }


        }catch (SQLException e){
            System.out.println("Algo salio mal... " + e.getMessage());
        }finally {
            try {
                connection.close();
            }catch (SQLException e){
                System.out.println("Error al cerrar la conexion... " + e.getMessage());
            }
        }
    }
    @Override
    public void actualizarServicio(Servicio servicio) {
        String sql = "update tbl_servicios set nombre = ?, descripcion =?, precio=?, estado =? where id_servicio =?";
        Connection connection = Conexion.getConnection();
        if (connection == null) {
            System.out.println("No se pudo actualizar el registro");
            return;
        }try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, servicio.getNombre());
            preparedStatement.setString(2, servicio.getDescripcion());
            preparedStatement.setDouble(3, servicio.getPrecio());
            preparedStatement.setString(4, servicio.getEstado());
            preparedStatement.setInt(5, servicio.getIdServicio());

            int filasActualizadas = preparedStatement.executeUpdate();
            if (filasActualizadas > 0) {
                System.out.println("El registro fue actualizado correctamente");
            } else {
                System.out.println("El registro no pudo ser actualizado");
            }
        }catch (SQLException e){
            System.out.println("Algo salio mal ..." + e.getMessage());
        }finally {
            try {
                connection.close();
            }catch (SQLException e){
                System.out.println("Error al cerrar la conexion " + e.getMessage());
            }
        }
    }
    @Override
    public void eliminarServicio(int idServicio) {
        String sql = "delete from tbl_servicios where id_servicio = ?";
        Connection connection = Conexion.getConnection();
        if (connection == null) {
            System.out.println("No se pudo eliminar el registro");
            return;
        }
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setInt(1, idServicio);
            int filasBorradas = preparedStatement.executeUpdate();
            if (filasBorradas > 0) {
                System.out.println("El registro fue borrado exitosamente");
            } else {
                System.out.println("El registro no pudo ser eliminado");
            }
        } catch (SQLException e) {
            System.out.println("Algo salio mal..." + e.getMessage());
        } finally {
            try {
                connection.close();
            } catch (SQLException e) {
                System.out.println("Error al cerrar a la conexion" + e.getMessage());
            }
        }
    }
}
