package ConexioSQL;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class ConexioBD {

    private static String url() {
        String puerto = System.getenv().getOrDefault("DB_PORT", "3306");
        if (!puerto.matches("[0-9]{1,5}") || Integer.parseInt(puerto) < 1 || Integer.parseInt(puerto) > 65535) {
            throw new IllegalStateException("DB_PORT inválido");
        }
        return "jdbc:mysql://localhost:" + puerto + "/";
    }
    static final String BD = System.getenv().getOrDefault("DB_NAME", "Hotel");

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

        if (!nombreBD.matches("[A-Za-z][A-Za-z0-9_]{0,63}")) throw new SQLException("Nombre de base inválido");
        String sql = "CREATE DATABASE IF NOT EXISTS " + nombreBD;

        try (Connection conexion = abrirConexion(url());
             Statement st = conexion.createStatement()) {
            st.executeUpdate(sql);
            System.out.println("Base de datos creada correctamente");
        }
    }

    public static Connection conectar(String nombreBD) throws SQLException {
        if (!nombreBD.matches("[A-Za-z][A-Za-z0-9_]{0,63}")) throw new SQLException("Nombre de base inválido");
        return abrirConexion(url() + nombreBD);
    }
}
