package clases;

import Enum.ETipoHabitacion;
import Excepciones.FechaInvalidaException;
import Excepciones.IDNoEncontradoException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class HotelDisponibilidadTest {
    private final Hotel hotel = new Hotel("Hotel de prueba");
    private final Habitacion habitacion = new Habitacion(101, 1, ETipoHabitacion.DOBLE);
    private final LocalDate entrada = LocalDate.now().plusDays(10);
    private final LocalDate salida = entrada.plusDays(3);

    @BeforeEach
    void prepararHotel() {
        // Cargar en memoria evita que agregarHabitacion escriba en MySQL.
        hotel.getHabitaciones().put(101, habitacion);
    }

    private Reserva reservar() throws Exception {
        Reserva reserva = new Reserva(new Pasajero("Ana", "12345678"), habitacion, entrada, salida);
        assertTrue(hotel.agregarReservaHotel(reserva));
        return reserva;
    }

    @ParameterizedTest(name = "Días {0} a {1} respecto de la entrada: disponible = {2}")
    @CsvSource({
        "-2, 0, true",
        " 3, 5, true",
        "-1, 1, false",
        " 2, 4, false",
        " 0, 3, false",
        " 1, 2, false",
        "-1, 4, false"
    })
    void respetaLosLimitesDeUnaReserva(int desde, int hasta, boolean disponible) throws Exception {
        reservar();
        assertEquals(disponible, hotel.consultarDisponibilidad(
                101, entrada.plusDays(desde), entrada.plusDays(hasta)));
    }

    @Test
    void cancelarLiberaLasFechasYNoSePuedeRepetir() throws Exception {
        Reserva reserva = reservar();
        assertTrue(reserva.cancelar());
        assertFalse(reserva.cancelar());
        assertTrue(hotel.consultarDisponibilidad(101, entrada, salida));
    }

    @Test
    void habitacionOcupadaNoEstaDisponible() throws Exception {
        habitacion.ocupar();
        assertFalse(hotel.consultarDisponibilidad(101, entrada, salida));
    }

    @Test
    void rechazaEstadiaDeCeroNoches() {
        assertThrows(FechaInvalidaException.class,
                () -> hotel.consultarDisponibilidad(101, entrada, entrada));
    }

    @Test
    void rechazaHabitacionInexistente() {
        assertThrows(IDNoEncontradoException.class,
                () -> hotel.consultarDisponibilidad(999, entrada, salida));
    }
}
