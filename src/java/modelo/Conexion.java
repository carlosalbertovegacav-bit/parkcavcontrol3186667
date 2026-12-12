/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexion {

    // URL de conexión a la base de datos parkcavcontrol en MySQL 8
    private static final String URL = "jdbc:mysql://localhost:3306/parkcavcontrol?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Bogota";
    private static final String USER = "root";
    private static final String PASSWORD = "Elian.0710*"; // Coloca aquí tu contraseña de MySQL si tienes una

    public static Connection getConnection() throws SQLException {
        try {
            // Carga el driver JDBC de MySQL
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException ex) {
            throw new SQLException("Error: no se encontró el driver de MySQL.", ex);
        }
    }
}
