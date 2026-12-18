package Menus;

import Excepciones.FechaInvalidaException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Scanner;

public record FechasReserva(LocalDate entrada, LocalDate salida) {
    private static final DateTimeFormatter FORMATO =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    public static FechasReserva leer(Scanner sc) throws FechaInvalidaException {
        try {
            System.out.print("Entrada (dd/mm/aaaa, Enter para hoy): ");
            String texto = sc.nextLine().strip();
            LocalDate entrada = texto.isEmpty() ? LocalDate.now() : LocalDate.parse(texto, FORMATO);
            if (entrada.isBefore(LocalDate.now())) {
                throw new FechaInvalidaException("La entrada no puede ser anterior a hoy.");
            }
            System.out.print("Salida (dd/mm/aaaa): ");
            LocalDate salida = LocalDate.parse(sc.nextLine().strip(), FORMATO);
            if (!salida.isAfter(entrada)) {
                throw new FechaInvalidaException("La salida debe ser posterior a la entrada.");
            }
            return new FechasReserva(entrada, salida);
        } catch (DateTimeParseException e) {
            throw new FechaInvalidaException("Fecha inválida. Usá el formato dd/mm/aaaa.");
        }
    }
}
