package clases;

import ConexioSQL.ConexioBD;
import ConexioSQL.HotelDAO;
import ConexioSQL.HotelBackup;
import Enum.ETipoHabitacion;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

// Solo en una base nueva y de uso exclusivo de esta prueba.
@EnabledIfEnvironmentVariable(named = "DB_NAME", matches = "HotelTest[0-9]+")
@EnabledIfSystemProperty(named = "hotel.integration", matches = "true")
class HotelMySqlTest {
    private Hotel recargar() throws Exception {
        Hotel hotel = new Hotel("Prueba");
        HotelDAO.cargarDatos(hotel);
        return hotel;
    }

    @Test
    void conservaIdentidadesYOperacionesTrasReiniciar() throws Exception {
        ConexioBD.crearBaseDeDatos();
        try (var cn = ConexioBD.conectar(); var st = cn.createStatement();
             var tablas = st.executeQuery("""
                     SELECT 1 FROM information_schema.tables
                     WHERE table_schema IN (DATABASE(), CONCAT(DATABASE(), '_Backup'))
                     """)) {
            assertFalse(tablas.next(), "Usá una base y un respaldo vacíos");
        }
        HotelDAO.crearTablas();
        try (var cn = ConexioBD.conectar(); var st = cn.createStatement()) {
            st.executeUpdate("INSERT INTO administradores VALUES (1, 'Admin', 'demo', 'ejemplo')");
            st.executeUpdate("ALTER TABLE pasajeros DROP COLUMN clave");
            st.executeUpdate("ALTER TABLE estadias DROP FOREIGN KEY fk_estadia_reserva");
            st.executeUpdate("ALTER TABLE estadias DROP COLUMN id_reserva");
            st.executeUpdate("ALTER TABLE reservas MODIFY id INT NOT NULL");
            st.executeUpdate("INSERT INTO pasajeros (dni, nombre) VALUES ('888', 'Pedro')");
            st.executeUpdate("INSERT INTO habitaciones VALUES (202, 2, 'DOBLE', 'NO_DISPONIBLE', '')");
            st.executeUpdate("""
                    INSERT INTO reservas VALUES (501, '888', 202, CURRENT_DATE,
                        CURRENT_DATE + INTERVAL 1 DAY, 'CONFIRMADA')
                    """);
            st.executeUpdate("""
                    INSERT INTO estadias (dni_pasajero, numero_habitacion, fecha_check_in)
                    VALUES ('888', 202, CURRENT_DATE)
                    """);
        }
        HotelDAO.crearTablas();
        Hotel hotel = recargar();
        assertTrue(hotel.buscarUsuario("demo").iniciarSesion("demo", "ejemplo"));
        assertTrue(HotelDAO.habilitarAcceso(hotel.buscarPasajero("888"), "prueba"));
        assertFalse(HotelDAO.habilitarAcceso(hotel.buscarPasajero("888"), "otra"));
        assertTrue(recargar().buscarPasajero("888").autenticar("prueba"));
        Estadia anterior = hotel.obtenerEstadiaActual("888");
        assertEquals(501, anterior.getIdReserva());
        hotel.realizarCheckOutHotel(anterior);
        assertFalse(anterior.estaActiva());
        Habitacion h = new Habitacion(101, 1, ETipoHabitacion.DOBLE);
        assertTrue(hotel.agregarHabitacion(h));
        Pasajero p = new Pasajero("Ana", "12345678", "Salta", "Centro", hotel);
        LocalDate hoy = LocalDate.now();
        Reserva primera = new Reserva(p, h, hoy, hoy.plusDays(2));
        Reserva futura = new Reserva(p, h, hoy.plusDays(2), hoy.plusDays(4));
        Hotel otraTerminal = recargar();
        assertTrue(hotel.agregarReservaCompleta(primera));
        assertTrue(hotel.agregarReservaCompleta(futura));
        assertTrue(primera.getId() > 501);
        assertNotEquals(primera.getId(), futura.getId());

        Reserva duplicada = new Reserva(p, otraTerminal.buscarHabitacion(101), hoy, hoy.plusDays(1));
        assertFalse(otraTerminal.agregarReservaCompleta(duplicada));
        assertTrue(otraTerminal.getReservas().estaVacio());
        assertTrue(otraTerminal.buscarHabitacion(101).estaDisponible());
        hotel.realizarCheckInHotel(primera);
        Estadia activa = hotel.obtenerEstadiaActual(p.getDni());
        assertNotNull(activa);

        Hotel reiniciado = recargar();
        Estadia recuperada = reiniciado.obtenerEstadiaActual(p.getDni());
        assertEquals(activa.getId(), recuperada.getId());
        assertEquals(primera.getId(), recuperada.getIdReserva());
        assertFalse(reiniciado.eliminarReservaCompleta(reiniciado.buscarReserva(primera.getId())));
        // Forzar un error después de cerrar la estadía, antes del commit.
        try (var cn = ConexioBD.conectar(); var st = cn.createStatement()) {
            st.executeUpdate("""
                    CREATE TABLE impedir_baja (reserva INT PRIMARY KEY, FOREIGN KEY (reserva) REFERENCES reservas(id))
                    """);
            try {
                st.executeUpdate("INSERT INTO impedir_baja SELECT id FROM reservas");
                assertThrows(java.sql.SQLException.class,
                        () -> HotelDAO.actualizarCheckOut(recuperada, hoy));
                Hotel recuperado = recargar();
                assertEquals(primera.getId(), recuperado.obtenerEstadiaActual(p.getDni()).getIdReserva());
                assertEquals(2, recuperado.getReservas().cantidad());
            } finally {
                st.executeUpdate("DROP TABLE impedir_baja");
            }
        }
        reiniciado.realizarCheckOutHotel(recuperada);
        Hotel finalizado = recargar();
        assertNull(finalizado.obtenerEstadiaActual(p.getDni()));
        assertEquals(1, finalizado.getReservas().cantidad());
        assertTrue(finalizado.eliminarReservaCompleta(finalizado.buscarReserva(futura.getId())));
        assertTrue(recargar().buscarHabitacion(101).estaDisponible());
        Reserva siguiente = new Reserva(p, finalizado.buscarHabitacion(101), hoy, hoy.plusDays(1));
        assertTrue(finalizado.agregarReservaCompleta(siguiente));
        assertTrue(siguiente.getId() > futura.getId());
        HotelBackup.realizarBackup();
        assertTrue(finalizado.eliminarReservaCompleta(siguiente));
        HotelBackup.restaurarBackup();
        assertEquals(siguiente.getId(), recargar().buscarReserva(siguiente.getId()).getId());
    }
}
