/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Data Access Object (DAO) para consultar ingresos activos, liquidar tarifas,
 * registrar Salida y Pago, y liberar la plaza en MySQL.
 */
public class SalidaDAO {

    /**
     * Consulta un ingreso activo (sin salida previa) por placa y calcula permanencia y tarifa.
     */
    public SalidaVO consultarIngresoActivoPorPlaca(String placa) {
        String placaLimpia = placa.trim().toUpperCase().replace("-", "");

        String sql = "SELECT i.id_ingreso, i.fecha_hora_entrada, i.observaciones, i.placa, "
           + "COALESCE(v.tipo, 'CARRO') AS tipo_vehiculo, "
           + "p.id_plaza, p.codigo AS codigo_plaza, "
           + "COALESCE(t.valor_hora, 0) AS valor_hora, t.valor_dia, "
           + "COALESCE(CONCAT(u.nombre, ' ', u.apellido), 'Conductor no registrado') AS usuario_vehiculo "
           + "FROM Ingreso i "
           + "INNER JOIN Plaza p ON i.id_plaza = p.id_plaza "
           + "LEFT JOIN Vehiculo v ON i.placa = v.placa "
           + "LEFT JOIN Tarifa t ON i.id_tarifa = t.id_tarifa "
           + "LEFT JOIN Usuario u ON v.id_usuario = u.id_usuario "
           + "LEFT JOIN Salida s ON s.id_ingreso = i.id_ingreso "
           + "WHERE REPLACE(UPPER(i.placa), '-', '') = ? "
           + "AND s.id_salida IS NULL "
           + "ORDER BY i.fecha_hora_entrada DESC, i.id_ingreso DESC "
           + "LIMIT 1";

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, placaLimpia);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    SalidaVO vo = new SalidaVO();
                    vo.setIdIngreso(rs.getLong("id_ingreso"));
                    vo.setPlaca(rs.getString("placa"));
                    vo.setTipoVehiculo(rs.getString("tipo_vehiculo"));
                    vo.setIdPlaza(rs.getInt("id_plaza"));
                    vo.setCodigoPlaza(rs.getString("codigo_plaza"));

                    String obs = rs.getString("observaciones");
                    vo.setConductor(extraerConductor(obs, rs.getString("usuario_vehiculo")));

                    Timestamp tsEntrada = rs.getTimestamp("fecha_hora_entrada");
                    LocalDateTime entrada = (tsEntrada != null) ? tsEntrada.toLocalDateTime() : LocalDateTime.now();
                    LocalDateTime ahora = LocalDateTime.now();

                    vo.setFechaHoraEntrada(entrada);
                    vo.setFechaHoraSalida(ahora);

                    long minutos = Math.max(1L, Duration.between(entrada, ahora).toMinutes());
                    BigDecimal horasDecimales = BigDecimal.valueOf(minutos)
                            .divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);

                    vo.setTiempoTotalHoras(horasDecimales);
                    vo.setTiempoFormateado(formatearMinutos(minutos));

                    BigDecimal valorHora = rs.getBigDecimal("valor_hora");
                    if (valorHora == null) {
                        valorHora = BigDecimal.ZERO;
                    }
                    BigDecimal valorDia = rs.getBigDecimal("valor_dia");

                    vo.setValorHora(valorHora);
                    vo.setValorDia(valorDia);
                    vo.setValorTotal(calcularTarifa(minutos, valorHora, valorDia));

                    return vo;
                }
            }
        } catch (SQLException ex) {
            System.err.println("Error al consultar ingreso activo por placa: " + ex.getMessage());
        }
        return null;
    }

    /**
     * Registra la salida en Salida, inserta el registro en Pago y libera la plaza.
     */
    public String confirmarSalida(long idIngreso, int idPlaza, String metodoPago) {
        try (Connection con = Conexion.getConnection()) {
            con.setAutoCommit(false);

            try {
                // 1. Verificar datos del ingreso activo y su tarifa
                String sqlDatos = "SELECT i.fecha_hora_entrada, t.valor_hora, t.valor_dia "
                                + "FROM Ingreso i "
                                + "INNER JOIN Tarifa t ON i.id_tarifa = t.id_tarifa "
                                + "LEFT JOIN Salida s ON s.id_ingreso = i.id_ingreso "
                                + "WHERE i.id_ingreso = ? AND s.id_salida IS NULL "
                                + "LIMIT 1";

                LocalDateTime entrada;
                BigDecimal valorHora = BigDecimal.ZERO;
                BigDecimal valorDia = null;

                try (PreparedStatement psDatos = con.prepareStatement(sqlDatos)) {
                    psDatos.setLong(1, idIngreso);
                    try (ResultSet rs = psDatos.executeQuery()) {
                        if (!rs.next()) {
                            con.rollback();
                            return "No se encontró un ingreso activo para este registro.";
                        }
                        Timestamp ts = rs.getTimestamp("fecha_hora_entrada");
                        entrada = (ts != null) ? ts.toLocalDateTime() : LocalDateTime.now();
                        if (rs.getBigDecimal("valor_hora") != null) {
                            valorHora = rs.getBigDecimal("valor_hora");
                        }
                        valorDia = rs.getBigDecimal("valor_dia");
                    }
                }

                LocalDateTime salidaActual = LocalDateTime.now();
                long minutos = Math.max(1L, Duration.between(entrada, salidaActual).toMinutes());
                BigDecimal tiempoTotalHoras = BigDecimal.valueOf(minutos)
                        .divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);
                BigDecimal totalPagar = calcularTarifa(minutos, valorHora, valorDia);

                // 2. Insertar en Salida (id_salida es AUTO_INCREMENT)
                String sqlSalida = "INSERT INTO Salida (fecha_hora_salida, tiempo_total, valor_total, id_ingreso) "
                                 + "VALUES (?, ?, ?, ?)";
                long idSalidaGenerado = -1;

                try (PreparedStatement psSalida = con.prepareStatement(sqlSalida, Statement.RETURN_GENERATED_KEYS)) {
                    psSalida.setTimestamp(1, Timestamp.valueOf(salidaActual));
                    psSalida.setBigDecimal(2, tiempoTotalHoras);
                    psSalida.setBigDecimal(3, totalPagar);
                    psSalida.setLong(4, idIngreso);
                    psSalida.executeUpdate();

                    try (ResultSet rsKeys = psSalida.getGeneratedKeys()) {
                        if (rsKeys.next()) {
                            idSalidaGenerado = rsKeys.getLong(1);
                        }
                    }
                }

                // 3. Insertar en Pago con monto, metodo_pago, fecha_pago, estado_pago e id_salida
                if (idSalidaGenerado > 0) {
                    registrarPago(con, idSalidaGenerado, totalPagar, metodoPago);
                }

                // 4. Liberar la plaza marcándola como DISPONIBLE
                String sqlPlaza = "UPDATE Plaza SET estado = 'DISPONIBLE' WHERE id_plaza = ?";
                try (PreparedStatement psPlaza = con.prepareStatement(sqlPlaza)) {
                    psPlaza.setInt(1, idPlaza);
                    psPlaza.executeUpdate();
                }

                con.commit();
                return "OK";

            } catch (SQLException ex) {
                con.rollback();
                System.err.println("Error en transacción confirmarSalida: " + ex.getMessage());
                return "Error al registrar la salida: " + ex.getMessage();
            } finally {
                con.setAutoCommit(true);
            }

        } catch (SQLException ex) {
            System.err.println("Error de conexión en confirmarSalida: " + ex.getMessage());
            return "No se pudo conectar con la base de datos.";
        }
    }

    private void registrarPago(Connection con, long idSalida, BigDecimal monto, String metodoPago) throws SQLException {
        String sqlPago = "INSERT INTO Pago (monto, metodo_pago, fecha_pago, estado_pago, id_salida) "
                       + "VALUES (?, ?, CURRENT_TIMESTAMP, 'PAGADO', ?)";
        String metodoLimpio = (metodoPago != null && !metodoPago.trim().isEmpty())
                ? metodoPago.trim().toUpperCase()
                : "EFECTIVO";

        try (PreparedStatement psPago = con.prepareStatement(sqlPago)) {
            psPago.setBigDecimal(1, monto);
            psPago.setString(2, metodoLimpio);
            psPago.setLong(3, idSalida);
            psPago.executeUpdate();
        }
    }

    private BigDecimal calcularTarifa(long minutos, BigDecimal valorHora, BigDecimal valorDia) {
        long horasCobrables = Math.max(1L, (minutos + 59L) / 60L);
        BigDecimal totalPorHoras = valorHora.multiply(BigDecimal.valueOf(horasCobrables));

        if (horasCobrables >= 12L && valorDia != null && valorDia.compareTo(BigDecimal.ZERO) > 0) {
            return totalPorHoras.min(valorDia).setScale(2, RoundingMode.HALF_UP);
        }
        return totalPorHoras.setScale(2, RoundingMode.HALF_UP);
    }

    private String formatearMinutos(long totalMinutos) {
        long horas = totalMinutos / 60L;
        long minutos = totalMinutos % 60L;
        if (horas > 0) {
            return horas + "h " + minutos + "m";
        }
        return minutos + "m";
    }

    private String extraerConductor(String observaciones, String respaldoUsuario) {
        if (observaciones != null && observaciones.contains("Conductor:")) {
            int idx = observaciones.indexOf("Conductor:") + "Conductor:".length();
            String extraido = observaciones.substring(idx).trim();
            if (!extraido.isEmpty()) {
                return extraido;
            }
        }
        return respaldoUsuario;
    }
}
