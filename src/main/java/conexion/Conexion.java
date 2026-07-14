package conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexion {
    private static final String URL = "jdbc:mysql://localhost:3306/Supermercado";
    private static final String USER = "root";
    private static final String PASSWORD = "root";

    public static Connection conectar() {
        System.out.println("Entró al método conectar");
        Connection conexion = null;

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            conexion = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("Conexion exitosa");

        } catch (ClassNotFoundException e) {
            System.out.println("Driver no encontrado");
            e.printStackTrace();

        } catch (SQLException e) {
            System.out.println("Error de conexion");
            e.printStackTrace();
        }

        return conexion;
    }
}
