package com.poolsync.dao;

import com.poolsync.util.Conexion;
import com.poolsync.modelo.SesionUsuario;
import com.poolsync.modelo.Tecnico;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {

    public boolean conexionDisponible() {
        try (Connection connection = Conexion.getConnection()) {
            return connection != null;
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean existenUsuarios() {
        String sql = "select exists(select 1 from tbl_usuarios)";
        try (Connection connection = Conexion.getConnection()) {
            if (connection == null) {
                return false;
            }
            try (PreparedStatement statement = connection.prepareStatement(sql);
                 ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() && resultSet.getBoolean(1);
            }
        } catch (SQLException e) {
            System.out.println("Error al consultar usuarios: " + e.getMessage());
            return false;
        }
    }

    public boolean registrarUsuario(String usuario, String password) {
        String sql = "insert into tbl_usuarios (usuario, password_hash, id_rol) " +
                "values (?, ?, (select id_rol from cat_roles where descripcion = 'ADMINISTRADOR'))";
        try (Connection connection = Conexion.getConnection()) {
            if (connection == null) {
                return false;
            }
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, usuario);
                statement.setString(2, generarHash(password));
                statement.executeUpdate();
                System.out.println("Usuario registrado correctamente.");
                return true;
            }
        } catch (SQLException e) {
            System.out.println("No se pudo registrar el usuario: " + e.getMessage());
            return false;
        }
    }

    public boolean registrarUsuarioTecnico(String usuario, String password, int idTecnico) {
        String sql = "insert into tbl_usuarios (usuario, password_hash, id_rol, id_tecnico) " +
                "values (?, ?, (select id_rol from cat_roles where descripcion = 'TECNICO'), ?)";
        try (Connection connection = Conexion.getConnection()) {
            if (connection == null) return false;
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, usuario);
                statement.setString(2, generarHash(password));
                statement.setInt(3, idTecnico);
                statement.executeUpdate();
                System.out.println("Cuenta de tecnico registrada correctamente.");
                return true;
            }
        } catch (SQLException e) {
            System.out.println("No se pudo registrar la cuenta: " + e.getMessage());
            return false;
        }
    }

    public List<Tecnico> obtenerTecnicosSinCuenta() {
        List<Tecnico> tecnicos = new ArrayList<>();
        String sql = "select t.id_tecnico, p.id_persona, p.nombre, p.apellido, p.telefono, p.estado, " +
                "t.especialidad, coalesce(t.id_unidad, 0) as id_unidad, coalesce(t.id_ruta, 0) as id_ruta " +
                "from tbl_tecnicos t join tbl_personas p on p.id_persona = t.id_persona " +
                "left join tbl_usuarios u on u.id_tecnico = t.id_tecnico " +
                "where u.id_usuario is null and lower(p.estado) = 'activo' order by p.nombre, p.apellido";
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
            System.out.println("No se pudieron consultar los tecnicos sin cuenta: " + e.getMessage());
        }
        return tecnicos;
    }

    public SesionUsuario autenticar(String usuario, String password) {
        String sql = "select u.id_usuario, u.usuario, r.descripcion as rol, u.id_tecnico " +
                "from tbl_usuarios u join cat_roles r on r.id_rol = u.id_rol " +
                "where u.usuario = ? and u.password_hash = ?";
        try (Connection connection = Conexion.getConnection()) {
            if (connection == null) {
                return null;
            }
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, usuario);
                statement.setString(2, generarHash(password));
                try (ResultSet resultSet = statement.executeQuery()) {
                    if (!resultSet.next()) return null;
                    int idTecnico = resultSet.getInt("id_tecnico");
                    Integer tecnico = resultSet.wasNull() ? null : idTecnico;
                    return new SesionUsuario(resultSet.getInt("id_usuario"),
                            resultSet.getString("usuario"), resultSet.getString("rol"), tecnico);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al iniciar sesion: " + e.getMessage());
            return null;
        }
    }

    public boolean cambiarPassword(int idUsuario, String nuevaPassword) {
        String sql = "update tbl_usuarios set password_hash = ? where id_usuario = ?";
        try (Connection connection = Conexion.getConnection()) {
            if (connection == null) return false;
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, generarHash(nuevaPassword));
                statement.setInt(2, idUsuario);
                if (statement.executeUpdate() > 0) {
                    System.out.println("Contrasena actualizada correctamente.");
                    return true;
                }
            }
        } catch (SQLException e) {
            System.out.println("No se pudo cambiar la contrasena: " + e.getMessage());
        }
        return false;
    }

    private String generarHash(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder resultado = new StringBuilder();
            for (byte valor : hash) {
                resultado.append(String.format("%02x", valor));
            }
            return resultado.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("No fue posible proteger la contrasena", e);
        }
    }
}
