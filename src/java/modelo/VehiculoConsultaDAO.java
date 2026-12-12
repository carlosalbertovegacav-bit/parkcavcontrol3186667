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
 * Data Access Object (DAO) para consultar vehículos por placa o nombre de conductor,
 * incluyendo fechas de ingreso/salida y estado ("EN PARQUEADERO" o "SALIDA").
 */
public class VehiculoConsultaDAO {

    /**
     * Busca vehículos por placa o por nombre de conductor.
     *
     * @param criterio      Texto ingresado por el usuario (placa o nombre de conductor).
     * @param tipoBusqueda  "PLACA", "CONDUCTOR" o "TODOS".
     */
    public List<VehiculoConsultaVO> buscarVehiculos(String criterio, String tipoBusqueda) {
        List<VehiculoConsultaVO> resultados = new ArrayList<>();

        String texto = (criterio != null) ? criterio.trim() : "";
        String modo = (tipoBusqueda != null) ? tipoBusqueda.trim().toUpperCase() : "TODOS";

        StringBuilder sql = new StringBuilder();
        sql.append("SELECT v.placa, v.tipo AS tipo_vehiculo, ");
        sql.append("i.fecha_hora_entrada, i.observaciones, s.fecha_hora_salida, ");
        sql.append("CONCAT(u.nombre, ' ', u.apellido) AS nombre_usuario, ");
        sql.append("CASE WHEN i.id_ingreso IS NOT NULL AND s.id_salida IS NULL THEN 'EN PARQUEADERO' ELSE 'SALIDA' END AS estado_operacion ");
        sql.append("FROM Vehiculo v ");
        sql.append("LEFT JOIN Ingreso i ON i.placa = v.placa ");
        sql.append("LEFT JOIN Salida s ON s.id_ingreso = i.id_ingreso ");
        sql.append("LEFT JOIN Usuario u ON v.id_usuario = u.id_usuario ");
        sql.append("WHERE 1=1 ");

        List<Object> parametros = new ArrayList<>();

        if (!texto.isEmpty()) {
            if ("PLACA".equals(modo)) {
                String placaLimpia = texto.toUpperCase().replace("-", "").replace(" ", "");
                sql.append("AND REPLACE(REPLACE(UPPER(v.placa), '-', ''), ' ', '') LIKE ? ");
                parametros.add("%" + placaLimpia + "%");
            } else if ("CONDUCTOR".equals(modo)) {
                sql.append("AND (UPPER(CONCAT(u.nombre, ' ', u.apellido)) LIKE ? OR UPPER(i.observaciones) LIKE ?) ");
                String patronConductor = "%" + texto.toUpperCase() + "%";
                parametros.add(patronConductor);
                parametros.add(patronConductor);
            } else {
                String placaLimpia = texto.toUpperCase().replace("-", "").replace(" ", "");
                sql.append("AND (REPLACE(REPLACE(UPPER(v.placa), '-', ''), ' ', '') LIKE ? ");
                sql.append("OR UPPER(CONCAT(u.nombre, ' ', u.apellido)) LIKE ? ");
                sql.append("OR UPPER(i.observaciones) LIKE ?) ");
                String patronTexto = "%" + texto.toUpperCase() + "%";
                parametros.add("%" + placaLimpia + "%");
                parametros.add(patronTexto);
                parametros.add(patronTexto);
            }
        }

        sql.append("ORDER BY COALESCE(i.fecha_hora_entrada, '1970-01-01 00:00:00') DESC, v.placa ASC ");
        sql.append("LIMIT 50");

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {

            for (int i = 0; i < parametros.size(); i++) {
                ps.setObject(i + 1, parametros.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    VehiculoConsultaVO vo = new VehiculoConsultaVO();
                    vo.setPlaca(rs.getString("placa"));
                    vo.setTipoVehiculo(rs.getString("tipo_vehiculo"));

                    String obs = rs.getString("observaciones");
                    String usuarioNombre = rs.getString("nombre_usuario");
                    vo.setConductor(resolverConductor(obs, usuarioNombre));

                    Timestamp tsEntrada = rs.getTimestamp("fecha_hora_entrada");
                    if (tsEntrada != null) {
                        vo.setFechaHoraIngreso(tsEntrada.toLocalDateTime());
                    }

                    Timestamp tsSalida = rs.getTimestamp("fecha_hora_salida");
                    if (tsSalida != null) {
                        vo.setFechaHoraSalida(tsSalida.toLocalDateTime());
                    }

                    vo.setEstadoOperacion(rs.getString("estado_operacion"));
                    resultados.add(vo);
                }
            }

        } catch (SQLException ex) {
            System.err.println("Error al buscar vehículos: " + ex.getMessage());
        }

        return resultados;
    }

    /**
     * Prioriza el conductor registrado en observaciones ("Conductor: ...")
     * y, si no viene allí, usa el nombre completo del usuario vinculado al vehículo.
     */
    private String resolverConductor(String observaciones, String usuarioNombre) {
        if (observaciones != null && observaciones.contains("Conductor:")) {
            int idx = observaciones.indexOf("Conductor:") + "Conductor:".length();
            String extraido = observaciones.substring(idx).trim();
            if (!extraido.isEmpty()) {
                return extraido;
            }
        }
        if (usuarioNombre != null && !usuarioNombre.trim().isEmpty()) {
            return usuarioNombre.trim();
        }
        return "No registrado";
    }
}
