package cl.duoc.levelup.conexion;


import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    private static final String URL = "jdbc:mysql://127.0.0.1:3306/levelup";
    private static final String USUARIO = "root";
    private static final String CLAVE = "";

    private ConexionBD()  {
    }

    public static Connection getConnection() throws SQLException{
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

}
