package ConexioSQL;

import clases.Estadia;
import clases.Habitacion;
import clases.Hotel;
import clases.Pasajero;
import interfaces.IntDAO;

import java.sql.*;

public class EstadiasDAO implements IntDAO<Estadia> {

    @Override
    public void crearTabla(Statement st) throws SQLException {
        String sqlEstadias = """
                CREATE TABLE IF NOT EXISTS estadias (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    dni_pasajero VARCHAR(25) NOT NULL,
                    numero_habitacion INT NOT NULL,
                    fecha_check_in DATE NOT NULL,
                    fecha_check_out DATE,
                    id_reserva INT UNIQUE,
                    CONSTRAINT fk_estadia_reserva FOREIGN KEY (id_reserva) REFERENCES reservas(id),

                    UNIQUE (
                        dni_pasajero,
                        numero_habitacion,
                        fecha_check_in
                    ),

                    FOREIGN KEY (dni_pasajero)
                        REFERENCES pasajeros(dni),

                    FOREIGN KEY (numero_habitacion)
                        REFERENCES habitaciones(numero)
                )
                """;

        st.executeUpdate(sqlEstadias);
    }

    @Override
    public void cargar(Hotel hotel, Connection c) throws SQLException {
        String sql = """
            SELECT * FROM estadias
            ORDER BY fecha_check_in
            """;

        try (PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Pasajero p = hotel.getPasajeros().obtener(
                        rs.getString("dni_pasajero")
                );

                Habitacion h = hotel.buscarHabitacion(
                        rs.getInt("numero_habitacion")
                );

                Date salida = rs.getDate("fecha_check_out");

                Estadia o = new Estadia(
                        p,
                        h,
                        rs.getDate("fecha_check_in").toLocalDate(),
                        salida == null
                                ? null
                                : salida.toLocalDate(),
                        rs.getInt("id_reserva")
                );

                o.setId(rs.getInt("id"));
                hotel.getEstadias().agregar(o);
                p.agregarEstadia(o);
            }
        }
    }

    @Override
    public void guardar(Connection cn, Estadia estadia) throws SQLException {
        String sql = """
            INSERT INTO estadias
                (dni_pasajero, numero_habitacion, fecha_check_in, fecha_check_out, id_reserva)
            VALUES (?, ?, ?, ?, ?)
            """;
        try (PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, estadia.getPasajero().getDni());
            ps.setInt(2, estadia.getHabitacion().getNumero());
            ps.setDate(3, Date.valueOf(estadia.getFechaCheckIn()));
            ps.setObject(4, estadia.getFechaCheckOut());
            ps.setObject(5, estadia.estaActiva() ? estadia.getIdReserva() : null);
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (!claves.next()) throw new SQLException("No se obtuvo el ID de estadía");
                estadia.setId(claves.getInt(1));
            }
        }
    }
}
