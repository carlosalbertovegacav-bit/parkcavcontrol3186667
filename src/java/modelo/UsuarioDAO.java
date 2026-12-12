/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class UsuarioDAO {

    /**
     * Valida el inicio de sesión comparando documento y password_hash.
     */
    public UsuarioVO validarLogin(String documento, String passwordIngresado) {
        String sql = "SELECT id_usuario, nombre, apellido, documento, correo, password_hash, estado "
                   + "FROM Usuario "
                   + "WHERE documento = ? AND estado = TRUE "
                   + "LIMIT 1";

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, documento.trim());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String passwordGuardado = rs.getString("password_hash");

                    if (passwordGuardado != null && passwordGuardado.equals(passwordIngresado)) {
                        UsuarioVO usuario = new UsuarioVO();
                        usuario.setIdUsuario(rs.getLong("id_usuario"));
                        usuario.setNombre(rs.getString("nombre"));
                        usuario.setApellido(rs.getString("apellido"));
                        usuario.setDocumento(rs.getString("documento"));
                        usuario.setCorreo(rs.getString("correo"));
                        usuario.setPasswordHash(passwordGuardado);
                        usuario.setEstado(rs.getBoolean("estado"));
                        return usuario;
                    }
                }
            }
        } catch (SQLException ex) {
            System.err.println("Error al validar usuario: " + ex.getMessage());
        }
        return null;
    }

    /**
     * Registra un nuevo usuario en la tabla Usuario y le asigna rol CLIENTE (id_rol = 2).
     * Retorna "OK" si se registró correctamente, o un mensaje de error si falla.
     */
    public String registrarUsuario(UsuarioVO usuario, String telefono) {
        String sqlUsuario = "INSERT INTO Usuario (nombre, apellido, documento, correo, password_hash, telefono, estado) "
                          + "VALUES (?, ?, ?, ?, ?, ?, TRUE)";
        String sqlRol = "INSERT INTO Usuario_Rol (id_usuario, id_rol) VALUES (?, 2)";

        try (Connection con = Conexion.getConnection();
             PreparedStatement psUsuario = con.prepareStatement(sqlUsuario, Statement.RETURN_GENERATED_KEYS)) {

            psUsuario.setString(1, usuario.getNombre().trim());
            psUsuario.setString(2, usuario.getApellido().trim());
            psUsuario.setString(3, usuario.getDocumento().trim());
            psUsuario.setString(4, usuario.getCorreo().trim());
            psUsuario.setString(5, usuario.getPasswordHash());
            psUsuario.setString(6, telefono != null ? telefono.trim() : "");

            int filas = psUsuario.executeUpdate();

            if (filas > 0) {
                try (ResultSet rsKeys = psUsuario.getGeneratedKeys()) {
                    if (rsKeys.next()) {
                        long idGenerado = rsKeys.getLong(1);
                        try (PreparedStatement psRol = con.prepareStatement(sqlRol)) {
                            psRol.setLong(1, idGenerado);
                            psRol.executeUpdate();
                        }
                    }
                }
                return "OK";
            }
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1062) {
                return "El documento o correo ya se encuentra registrado.";
            }
            System.err.println("Error al registrar usuario: " + ex.getMessage());
            return "Error en base de datos al registrar el usuario.";
        }
        return "No se pudo completar el registro.";
    }

    /**
     * Actualiza la contraseña (password_hash) si el documento y correo coinciden.
     */
    public boolean actualizarClave(String documento, String correo, String nuevaClave) {
        String sql = "UPDATE Usuario "
                   + "SET password_hash = ? "
                   + "WHERE documento = ? AND correo = ? AND estado = TRUE";

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nuevaClave);
            ps.setString(2, documento.trim());
            ps.setString(3, correo.trim());

            int filasActualizadas = ps.executeUpdate();
            return filasActualizadas > 0;
        } catch (SQLException ex) {
            System.err.println("Error al recuperar clave: " + ex.getMessage());
            return false;
        }
    }
}