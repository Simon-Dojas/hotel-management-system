import ConexioSQL.ConexioBD;
import ConexioSQL.HotelDAO;
import Menus.MenuPrincipal;
import clases.Hotel;

import java.sql.SQLException;
import java.util.Scanner;


void main() {
  Hotel hotel = new Hotel("Hotel");
  try {
    ConexioBD.crearBaseDeDatos();
    HotelDAO.crearTablas();

    HotelDAO.cargarDatos(hotel);

  } catch (IllegalStateException e) {
    System.err.println("Error de configuración: " + e.getMessage());
    return;
  } catch (SQLException e) {
    System.err.println("Error SQL: " + e.getMessage());
    return;
  }
  new MenuPrincipal(hotel, new Scanner(System.in)).menuPrincipal();
}
