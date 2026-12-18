import ConexioSQL.ConexioBD;
import ConexioSQL.HotelDAO;
import Menus.MenuPrincipal;
import clases.Hotel;

import java.sql.SQLException;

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
  if (hotel.getAdministradores().estaVacio() && hotel.getRecepcionistas().estaVacio()) {
    System.out.println("No hay empleados registrados. Para una demostración, consultá la sección Primera prueba del README.");
  }
  try {
    new MenuPrincipal(hotel, hotel.entrada()).menuPrincipal();
  } catch (java.util.NoSuchElementException e) {
    if (hotel.entrada().hasNextLine()) throw e;
    System.out.println("Entrada cerrada. Fin del programa.");
  }
}
