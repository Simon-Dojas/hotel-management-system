package ConexioSQL;

import clases.*;

import java.sql.*;
import java.time.LocalDate;

public class HotelDAO {
    private static final AdministradoresDAO administradoresDAO = new AdministradoresDAO();
    private static final RecepcionistasDAO recepcionistasDAO = new RecepcionistasDAO();
    private static final PasajerosDAO pasajerosDAO = new PasajerosDAO();
    private static final EstadiasDAO estadiasDAO = new EstadiasDAO();
    private static final ReservasDAO reservasDAO = new ReservasDAO();
    private static final HabitacionesDAO habitacionesDAO = new HabitacionesDAO();

    // CREAR TODAS LAS TABLAS

    public static void crearTablas() throws SQLException{
        crearTablas(ConexioBD.BD);
    }

    public static void crearTablas(String nombreBD) throws SQLException {
        try (Connection cn = ConexioBD.conectar(nombreBD);
             Statement st = cn.createStatement()) {
            administradoresDAO.crearTabla(st);
            recepcionistasDAO.crearTabla(st);
            pasajerosDAO.crearTabla(st);
            habitacionesDAO.crearTabla(st);
            reservasDAO.crearTabla(st);
            estadiasDAO.crearTabla(st);
            actualizarEsquema(st);

            System.out.println("Tablas creadas correctamente");
        }
    }

    // GUARDAR PASAJERO
    public static void guardarPasajero(Pasajero p)
            throws SQLException {
        try (Connection cn = ConexioBD.conectar()) {
            pasajerosDAO.guardar(cn, p);
        }
    }

    // GUARDAR HABITACION
    public static void guardarHabitacion(Habitacion h)
            throws SQLException {
        try (Connection cn = ConexioBD.conectar()) {
            habitacionesDAO.guardar(cn, h);
        }
    }

    // CREATE TABLE IF NOT EXISTS no modifica tablas de versiones anteriores.
    static void actualizarEsquema(Statement st) throws SQLException {
        boolean clavePasajero;
        try (ResultSet rs = st.executeQuery("SHOW COLUMNS FROM pasajeros LIKE 'clave'")) {
            clavePasajero = rs.next();
        }
        if (!clavePasajero) st.executeUpdate("ALTER TABLE pasajeros ADD clave VARCHAR(100)");
        migrarClaves(st.getConnection(), "administradores");
        migrarClaves(st.getConnection(), "recepcionistas");
        boolean autoincremental;
        try (ResultSet rs = st.executeQuery("SHOW COLUMNS FROM reservas LIKE 'id'")) {
            autoincremental = rs.next() && rs.getString("Extra").contains("auto_increment");
        }
        if (!autoincremental) {
            st.executeUpdate("ALTER TABLE reservas MODIFY id INT NOT NULL AUTO_INCREMENT");
        }
        boolean vinculada;
        try (ResultSet rs = st.executeQuery("SHOW COLUMNS FROM estadias LIKE 'id_reserva'")) {
            vinculada = rs.next();
        }
        if (!vinculada) {
            st.executeUpdate("""
                ALTER TABLE estadias ADD id_reserva INT UNIQUE,
                ADD CONSTRAINT fk_estadia_reserva FOREIGN KEY (id_reserva) REFERENCES reservas(id)
                """);
        }
        // Vincular datos anteriores solo cuando hay una única coincidencia.
        st.executeUpdate("""
            UPDATE estadias e
            JOIN reservas r ON r.dni_pasajero = e.dni_pasajero
                AND r.numero_habitacion = e.numero_habitacion AND r.estado = 'CONFIRMADA'
                AND e.fecha_check_in >= r.fecha_entrada AND e.fecha_check_in < r.fecha_salida
            LEFT JOIN reservas otra ON otra.id <> r.id AND otra.dni_pasajero = r.dni_pasajero
                AND otra.numero_habitacion = r.numero_habitacion AND otra.estado = 'CONFIRMADA'
                AND e.fecha_check_in >= otra.fecha_entrada AND e.fecha_check_in < otra.fecha_salida
            SET e.id_reserva = r.id
            WHERE e.fecha_check_out IS NULL AND e.id_reserva IS NULL AND otra.id IS NULL
            """);
        try (ResultSet rs = st.executeQuery(
                "SELECT id FROM estadias WHERE fecha_check_out IS NULL AND id_reserva IS NULL LIMIT 1")) {
            if (rs.next()) throw new SQLException("Revisá la reserva de la estadía activa " + rs.getInt(1)
                    + ": no hay una coincidencia única para id_reserva.");
        }
    }

    private static void migrarClaves(Connection cn, String tabla) throws SQLException {
        try (Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery("SELECT id, contrasenia FROM " + tabla);
             PreparedStatement ps = cn.prepareStatement(
                     "UPDATE " + tabla + " SET contrasenia = ? WHERE id = ? AND contrasenia = ?")) {
            while (rs.next()) {
                String anterior = rs.getString("contrasenia");
                if (anterior.startsWith("pbkdf2-sha256$") || anterior.isBlank()) continue;
                ps.setString(1, Clave.generar(anterior));
                ps.setInt(2, rs.getInt("id"));
                ps.setString(3, anterior);
                ps.executeUpdate();
            }
        }
    }

    public static boolean habilitarAcceso(Pasajero p, String clave) throws SQLException {
        String hash = Clave.generar(clave);
        try (Connection cn = ConexioBD.conectar();
             PreparedStatement ps = cn.prepareStatement(
                     "UPDATE pasajeros SET clave = ? WHERE dni = ? AND clave IS NULL")) {
            ps.setString(1, hash);
            ps.setString(2, p.getDni());
            if (ps.executeUpdate() != 1) return false;
            p.cargarClave(hash);
            return true;
        }
    }

    @FunctionalInterface
    private interface Operacion {
        void ejecutar(Connection cn) throws SQLException;
    }

    private static void enTransaccion(Operacion operacion) throws SQLException {
        try (Connection cn = ConexioBD.conectar()) {
            cn.setAutoCommit(false);
            try {
                operacion.ejecutar(cn);
                cn.commit();
            } catch (SQLException | RuntimeException e) {
                cn.rollback();
                throw e;
            }
        }
    }

    public static void guardarReservaCompleta(Pasajero p, Reserva r) throws SQLException {
        enTransaccion(cn -> {
            int numero = r.getHabitacion().getNumero();
            // Serializar las altas de una misma habitación incluso entre dos terminales.
            try (PreparedStatement ps = cn.prepareStatement(
                    "SELECT estado FROM habitaciones WHERE numero = ? FOR UPDATE")) {
                ps.setInt(1, numero);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next() || "NO_DISPONIBLE".equals(rs.getString(1))) {
                        throw new SQLException("Habitación no disponible");
                    }
                }
            }
            try (PreparedStatement ps = cn.prepareStatement("""
                    SELECT id FROM reservas WHERE numero_habitacion = ? AND estado = 'CONFIRMADA'
                    AND fecha_entrada < ? AND fecha_salida > ? FOR UPDATE
                    """)) {
                ps.setInt(1, numero);
                ps.setObject(2, r.getFechaSalida());
                ps.setObject(3, r.getFechaEntrada());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) throw new SQLException("Las fechas ya están reservadas");
                }
            }
            try (PreparedStatement ps = cn.prepareStatement("SELECT dni FROM pasajeros WHERE dni = ?")) {
                ps.setString(1, p.getDni());
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) pasajerosDAO.guardar(cn, p);
                }
            }
            reservasDAO.guardar(cn, r);
            actualizarDisponibilidad(cn, numero);
        });
    }

    private static void actualizarDisponibilidad(Connection cn, int numero) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement("""
                UPDATE habitaciones SET estado = CASE WHEN EXISTS (
                    SELECT 1 FROM reservas WHERE numero_habitacion = ?
                    AND estado = 'CONFIRMADA' AND fecha_salida > ?
                ) THEN 'RESERVADA' ELSE 'DISPONIBLE' END
                WHERE numero = ? AND estado <> 'NO_DISPONIBLE'
                """)) {
            ps.setInt(1, numero);
            ps.setObject(2, LocalDate.now());
            ps.setInt(3, numero);
            ps.executeUpdate();
        }
    }

    public static void guardarEstadiaYActualizarHabitacion(Estadia estadia) throws SQLException {
        enTransaccion(cn -> {
            try (PreparedStatement ps = cn.prepareStatement("""
                    UPDATE habitaciones SET estado = 'NO_DISPONIBLE', motivo_no_disponible = ''
                    WHERE numero = ? AND estado <> 'NO_DISPONIBLE'
                    """)) {
                ps.setInt(1, estadia.getHabitacion().getNumero());
                if (ps.executeUpdate() != 1) throw new SQLException("Habitación no disponible");
            }
            estadiasDAO.guardar(cn, estadia);
        });
    }

    public static void actualizarCheckOut(Estadia estadia, LocalDate salida) throws SQLException {
        enTransaccion(cn -> {
            int numero = estadia.getHabitacion().getNumero();
            try (PreparedStatement ps = cn.prepareStatement("""
                    UPDATE estadias SET fecha_check_out = ?, id_reserva = NULL
                    WHERE id = ? AND numero_habitacion = ? AND id_reserva = ? AND fecha_check_out IS NULL
                    """)) {
                ps.setObject(1, salida);
                ps.setInt(2, estadia.getId());
                ps.setInt(3, numero);
                ps.setInt(4, estadia.getIdReserva());
                if (ps.executeUpdate() != 1) throw new SQLException("Estadía sin reserva activa vinculada");
            }
            reservasDAO.eliminarReserva(cn, estadia.getIdReserva());
            try (PreparedStatement ps = cn.prepareStatement(
                    "UPDATE habitaciones SET estado = 'DISPONIBLE' WHERE numero = ?")) {
                ps.setInt(1, numero);
                if (ps.executeUpdate() != 1) throw new SQLException("Habitación inexistente");
            }
            actualizarDisponibilidad(cn, numero);
        });
    }

    // GUARDAR ADMINISTRADOR
    public static void guardarAdministrador(Administrador a) throws SQLException{
        try (Connection cn = ConexioBD.conectar()) {
            administradoresDAO.guardar(cn, a);
        }
    }

    // GUARDAR RECEPCIONISTA
    public static void guardarRecepcionista(Recepcionista r) throws SQLException{
        try (Connection cn = ConexioBD.conectar()) {
            recepcionistasDAO.guardar(cn, r);
        }
    }

    // CARGAR TODOS LOS DATOS

    public static void cargarDatos(Hotel hotel) throws SQLException {
        try (Connection con = ConexioBD.conectar()) {

            // Primero cargamos los objetos independientes
            habitacionesDAO.cargar(hotel, con);
            pasajerosDAO.cargar(hotel, con);

            // Después los que dependen de ellos
            administradoresDAO.cargar(hotel, con);
            recepcionistasDAO.cargar(hotel, con);
            reservasDAO.cargar(hotel, con);
            estadiasDAO.cargar(hotel, con);
            hotel.recalcularHabitaciones();
        }
    }


    // ELIMINACION
    public static void eliminarHabitacion(int numero) throws SQLException {
        habitacionesDAO.eliminarHabitacion(numero);
    }

    public static void eliminarReserva(Reserva reserva) throws SQLException {
        enTransaccion(cn -> {
            reservasDAO.eliminarReserva(cn, reserva.getId());
            actualizarDisponibilidad(cn, reserva.getHabitacion().getNumero());
        });
    }

    public static void eliminarRecepcionista(int id) throws SQLException {
        recepcionistasDAO.eliminarRecepcionista(id);
    }
}

