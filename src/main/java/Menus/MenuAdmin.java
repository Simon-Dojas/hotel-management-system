package Menus;

import Excepciones.ColeccionVaciaException;
import clases.*;
import Excepciones.IDNoEncontradoException;
import java.util.Scanner;

public class MenuAdmin {

    private Hotel hotel;
    private final Scanner sc;

    public MenuAdmin(Hotel hotel, Scanner sc) {
        this.hotel = hotel;
        this.sc = sc;
    }

    public boolean menuAdmin(Administrador a) {
        int opcion;

        do {
            System.out.println("=== MENU ADMIN === ADMIN: " + a.getNombre());
            System.out.println("1. Crear usuario.");
            System.out.println("2. Eliminar recepcionista.");
            System.out.println("3. Crear y agregar habitacion.");
            System.out.println("4. Eliminar habitacion.");
            System.out.println("5. Realizar backup del hotel a hotel_backup.");
            System.out.println("6. Restaurar backup del hotel_backup a hotel.");
            System.out.println("0. Cerrar sesion.");

            try {
                opcion = Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                opcion = -1;
            }

            switch (opcion) {
                case 1:
                    int opcion2;

                    System.out.println("Ingrese el tipo de usuario: ");
                    System.out.println("1. Administrador.");
                    System.out.println("2. Recepcionista.");
                    System.out.println("0. Volver.");

                    try {
                        opcion2 = Integer.parseInt(sc.nextLine());
                    } catch (NumberFormatException e) {
                        opcion2 = -1;
                    }

                    switch (opcion2) {
                        case 1:
                            a.agregarAdministrador(a.crearAdministrador());
                            break;

                        case 2:
                            a.agregarRecepcionista(a.crearRecepcionista());
                            break;

                        case 0:
                            System.out.println("Volviendo...");
                            break;

                        default:
                            System.out.println("Error, el dato es invalido");
                            break;
                    }
                    break;

                case 2:
                    try {
                        a.listarRecepcionistas();
                        System.out.println("Introduzca el ID del recepcionista: ");
                        int id = Integer.parseInt(sc.nextLine());

                        a.eliminarRecepcionista(id);

                    } catch (ColeccionVaciaException e){
                        System.out.println(e.getMessage());
                    } catch (NumberFormatException e) {
                        System.out.println(
                                "Error, el dato introducido es invalido");

                    } catch (IDNoEncontradoException e) {
                        System.out.println(e.getMessage());
                    }
                    break;

                case 3:
                    Habitacion nueva = a.crearHabitacion();
                    if (nueva != null) a.agregarHabitacion(nueva);
                    break;

                case 4:
                    try {
                        a.listarHabitaciones();

                        System.out.println(
                            "Ingresar numero de habitacion a eliminar: ");

                        int nroHabitacion =
                                Integer.parseInt(sc.nextLine());

                        a.eliminarHabitacion(nroHabitacion);

                    } catch (ColeccionVaciaException e){
                        System.out.println(e.getMessage());
                    } catch (NumberFormatException e) {
                        System.out.println("Error, dato invalido");
                    } catch (IDNoEncontradoException e){
                        System.out.println(e.getMessage());
                    }
                    break;

                case 5:
                    a.realizarBackup();
                    break;

                case 6:
                    System.out.println("Se reemplazarán los datos actuales. Escribí RESTAURAR para confirmar.");
                    if ("RESTAURAR".equals(sc.nextLine()) && a.restaurarBackup()) {
                        a.cerrarSesion();
                        System.out.println("Reiniciá el programa para cargar los datos restaurados.");
                        return true;
                    }
                    break;

                case 0:
                    a.cerrarSesion();
                    System.out.println("Saliendo...");
                    break;

                default:
                    System.out.println("Error, el dato es invalido");
                    break;
            }

        } while (opcion != 0);
        return false;
    }
}
