package ConexioSQL;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class ConexioBD {

    private static final String URL = "jdbc:mysql://localhost:3306/";
    private static final String BD = "Hotel";

    private static String obtenerVariableEntorno(String nombre) {
        String valor = System.getenv(nombre);
        if (valor == null || valor.isBlank()) {
            throw new IllegalStateException("Falta definir " + nombre + " o su valor está vacío.");
        }
        return valor;
    }

    private static Connection abrirConexion(String url) throws SQLException {
        String usuario = obtenerVariableEntorno("DB_USER");
        String password = obtenerVariableEntorno("DB_PASSWORD");
        return DriverManager.getConnection(url, usuario, password);
    }

    public static void crearBaseDeDatos() throws SQLException {
        crearBaseDeDatos(BD);
    }

    public static Connection conectar() throws SQLException {
        return conectar(BD);
    }

    public static void crearBaseDeDatos(String nombreBD) throws SQLException {

        String sql = "CREATE DATABASE IF NOT EXISTS " + nombreBD;

        try (Connection conexion = abrirConexion(URL);
             Statement st = conexion.createStatement()) {
            st.executeUpdate(sql);
            System.out.println("Base de datos creada correctamente");
        }
    }

    public static Connection conectar(String nombreBD) throws SQLException {
        return abrirConexion(URL + nombreBD);
    }
}
