/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) para registrar y consultar ingresos en MySQL.
 */
public class IngresoDAO {

    /**
     * Registra un ingreso validando/creando el vehículo si no existe,
     * obteniendo una plaza disponible y la tarifa vigente según tipo de vehículo.
     */
    public String registrarIngreso(String placa, String tipoVehiculo, String asignacion,
                                   String conductor, long idUsuarioLogueado) {

        String placaLimpia = placa.trim().toUpperCase().replace("-", "");
        String tipoLimpio = tipoVehiculo.trim().toUpperCase();

        try (Connection con = Conexion.getConnection()) {
            con.setAutoCommit(false); // Transacción para asegurar consistencia

            try {
                // 1. Verificar si la placa existe en Vehiculo; si no existe, registrarla
                if (!existeVehiculo(con, placaLimpia)) {
                    insertarVehiculoSiNoExiste(con, placaLimpia, tipoLimpio, idUsuarioLogueado);
                }

                // 2. Obtener una plaza disponible (o cualquiera disponible en Plaza)
                int idPlaza = obtenerPlazaDisponible(con);
                if (idPlaza <= 0) {
                    con.rollback();
                    return "No hay plazas disponibles en este momento.";
                }

                // 3. Obtener la tarifa vigente más reciente para el tipo de vehículo
                int idTarifa = obtenerTarifaVigente(con, tipoLimpio);
                if (idTarifa <= 0) {
                    con.rollback();
                    return "No existe una tarifa configurada para el tipo de vehículo: " + tipoLimpio;
                }

                // 4. Armar observaciones incluyendo conductor si fue digitado
                String obs = "Asignación: " + asignacion;
                if (conductor != null && !conductor.trim().isEmpty()) {
                    obs += " | Conductor: " + conductor.trim();
                }

                // 5. Insertar en la tabla Ingreso
                String sqlIngreso = "INSERT INTO Ingreso (fecha_hora_entrada, observaciones, placa, id_plaza, id_tarifa) "
                                  + "VALUES (CURRENT_TIMESTAMP, ?, ?, ?, ?)";
                try (PreparedStatement psIng = con.prepareStatement(sqlIngreso)) {
                    psIng.setString(1, obs);
                    psIng.setString(2, placaLimpia);
                    psIng.setInt(3, idPlaza);
                    psIng.setInt(4, idTarifa);
                    psIng.executeUpdate();
                }

                // 6. Marcar la plaza como OCUPADA
                String sqlPlaza = "UPDATE Plaza SET estado = 'OCUPADA' WHERE id_plaza = ?";
                try (PreparedStatement psPlz = con.prepareStatement(sqlPlaza)) {
                    psPlz.setInt(1, idPlaza);
                    psPlz.executeUpdate();
                }

                con.commit();
                return "OK";

            } catch (SQLException ex) {
                con.rollback();
                System.err.println("Error en transacción de registrarIngreso: " + ex.getMessage());
                return "Error al guardar el ingreso en la base de datos: " + ex.getMessage();
            } finally {
                con.setAutoCommit(true);
            }

        } catch (SQLException ex) {
            System.err.println("Error de conexión en registrarIngreso: " + ex.getMessage());
            return "No se pudo conectar con la base de datos.";
        }
    }

    private boolean existeVehiculo(Connection con, String placa) throws SQLException {
        String sql = "SELECT 1 FROM Vehiculo WHERE placa = ? LIMIT 1";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, placa);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private void insertarVehiculoSiNoExiste(Connection con, String placa, String tipo, long idUsuario) throws SQLException {
        String sql = "INSERT INTO Vehiculo (placa, marca, modelo, color, tipo, id_usuario) "
                   + "VALUES (?, 'Sin especificar', 'N/A', 'N/A', ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, placa);
            ps.setString(2, tipo);
            ps.setLong(3, idUsuario);
            ps.executeUpdate();
        }
    }

    private int obtenerPlazaDisponible(Connection con) throws SQLException {
        String sql = "SELECT id_plaza FROM Plaza WHERE estado = 'DISPONIBLE' ORDER BY id_plaza ASC LIMIT 1";
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt("id_plaza");
            }
        }
        return -1;
    }

    private int obtenerTarifaVigente(Connection con, String tipoVehiculo) throws SQLException {
        String sql = "SELECT id_tarifa FROM Tarifa "
                   + "WHERE UPPER(tipo_vehiculo) = ? AND fecha_vigencia <= CURDATE() "
                   + "ORDER BY fecha_vigencia DESC, id_tarifa DESC LIMIT 1";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, tipoVehiculo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id_tarifa");
                }
            }
        }
        return -1;
    }

    /**
     * Consulta los últimos ingresos registrados para mostrar en menu.jsp.
     */
    public List<IngresoVO> listarUltimosIngresos(int limite) {
        List<IngresoVO> lista = new ArrayList<>();
        String sql = "SELECT i.id_ingreso, i.fecha_hora_entrada, i.observaciones, i.placa, "
                   + "v.tipo AS tipo_vehiculo, p.codigo AS codigo_plaza, "
                   + "CONCAT(u.nombre, ' ', u.apellido) AS conductor "
                   + "FROM Ingreso i "
                   + "INNER JOIN Vehiculo v ON i.placa = v.placa "
                   + "INNER JOIN Plaza p ON i.id_plaza = p.id_plaza "
                   + "INNER JOIN Usuario u ON v.id_usuario = u.id_usuario "
                   + "ORDER BY i.fecha_hora_entrada DESC, i.id_ingreso DESC "
                   + "LIMIT ?";

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, limite);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    IngresoVO vo = new IngresoVO();
                    vo.setIdIngreso(rs.getLong("id_ingreso"));
                    Timestamp ts = rs.getTimestamp("fecha_hora_entrada");
                    if (ts != null) {
                        vo.setFechaHoraEntrada(ts.toLocalDateTime());
                    }
                    vo.setObservaciones(rs.getString("observaciones"));
                    vo.setPlaca(rs.getString("placa"));
                    vo.setTipoVehiculo(rs.getString("tipo_vehiculo"));
                    vo.setCodigoPlaza(rs.getString("codigo_plaza"));
                    vo.setConductor(rs.getString("conductor"));
                    lista.add(vo);
                }
            }
        } catch (SQLException ex) {
            System.err.println("Error al listar últimos ingresos: " + ex.getMessage());
        }
        return lista;
    }
}