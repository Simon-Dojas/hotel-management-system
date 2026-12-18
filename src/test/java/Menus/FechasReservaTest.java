package Menus;

import Excepciones.FechaInvalidaException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class FechasReservaTest {
    @Test
    void permiteCruzarElFinDeAnioSinConsumirLaSiguienteOpcion() throws Exception {
        Scanner sc = new Scanner("31/12/2099\n01/01/2100\n101\n");
        FechasReserva fechas = FechasReserva.leer(sc);
        assertEquals(LocalDate.of(2099, 12, 31), fechas.entrada());
        assertEquals(fechas.entrada().plusDays(1), fechas.salida());
        assertEquals("101", sc.nextLine());
    }

    @ParameterizedTest
    @ValueSource(strings = {"31/02/2099", "15/05/2099", "14/05/2099", "texto"})
    void rechazaSalidasInvalidas(String salida) {
        Scanner sc = new Scanner("15/05/2099\n" + salida + "\n");
        assertThrows(FechaInvalidaException.class, () -> FechasReserva.leer(sc));
    }
}
