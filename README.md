# Sistema de administración hotelera

Aplicación de consola en Java 25 para gestionar habitaciones, pasajeros, reservas y estadías. Los menús distinguen entre pasajeros, recepcionistas y administradores. La persistencia utiliza JDBC y MySQL.

Este repositorio continúa el [proyecto universitario desarrollado en equipo](https://github.com/reduxlux/TPFinal2). Las mejoras de este fork incluyen la configuración de credenciales mediante variables de entorno y la migración a Maven.

## Compilar

Instalá un JDK 25 y configurá `JAVA_HOME` con la carpeta del JDK. Desde la raíz del repositorio, ejecutá en PowerShell

```powershell
.\mvnw.cmd clean verify
```

En Linux o macOS usá `./mvnw clean verify`. El Wrapper descarga Maven 3.9.16 y las dependencias en la primera ejecución. La compilación funciona sin un servidor MySQL activo.

El archivo ejecutable es `target/hotel-management-system.jar`. Incluye MySQL Connector/J y sus dependencias. El archivo con prefijo `original-` es el artefacto previo al empaquetado.

## Ejecutar con MySQL

1. Iniciá MySQL en `localhost:3306`. El proyecto se probó con MySQL 8.4.
2. Usá una cuenta local dedicada con permisos CREATE, REFERENCES, SELECT, INSERT, UPDATE y DELETE sobre `Hotel`. Para actualizar tablas anteriores también se necesita ALTER. El respaldo requiere los mismos permisos sobre `Hotel_Backup`. Las variables opcionales `DB_NAME` y `DB_PORT` permiten cambiar la base y el puerto. El respaldo usa el nombre configurado con el sufijo `_Backup`.
3. Definí `DB_USER` y `DB_PASSWORD` en el entorno del proceso. En PowerShell podés usar este bloque para pedir la contraseña sin escribirla en el historial.

```powershell
$env:DB_USER = 'hotel_app'
$clave = Read-Host 'Contraseña de MySQL' -AsSecureString
try {
    $env:DB_PASSWORD = [System.Net.NetworkCredential]::new('', $clave).Password
    java -jar target/hotel-management-system.jar
} finally {
    Remove-Item Env:DB_PASSWORD -ErrorAction SilentlyContinue
    $clave.Dispose()
}
```

El bloque asume que la cuenta se llama `hotel_app` y elimina la variable de contraseña de esa sesión al salir. Si ya configuraste ambas variables en la terminal, ejecutá directamente `java -jar target/hotel-management-system.jar`.

En IntelliJ IDEA, abrí el `pom.xml` como proyecto Maven, seleccioná JDK 25 y configurá ambas variables en la ejecución de `Main`. Las variables de esa configuración solo se aplican al iniciar la aplicación desde ella.

## Actualizar una instalación anterior

**Hacé una copia externa antes del primer arranque.** El programa actualiza el esquema automáticamente y MySQL puede confirmar cambios de estructura por separado. Probá primero con una copia. Conservá el respaldo externo también antes de restaurar una copia antigua desde el menú.

- Se agrega una clave de acceso para pasajeros y se convierten las contraseñas anteriores de empleados a PBKDF2-HMAC-SHA256 con sal aleatoria. Las cuentas con clave vacía requieren intervención manual.
- MySQL asigna los nuevos identificadores de reserva. Las estadías abiertas quedan vinculadas por `id_reserva`. Para datos anteriores se busca una sola reserva confirmada para el mismo DNI y habitación cuyo período incluya el check-in. Si falta o hay ambigüedad, el inicio se detiene indicando el ID que se debe revisar.
- El check-out finaliza la estadía, desvincula y elimina la reserva y actualiza la habitación en una sola transacción. El historial de estadías se conserva.
- Para pasajeros existentes sin contraseña, recepción debe verificar la identidad y usar la opción 13. Los nuevos pasajeros definen su clave durante el alta.

## Primera prueba

Al iniciar, la aplicación crea la base y las tablas si faltan. Verificá que aparezca el menú principal y elegí `0` para salir. Ejecutá [TPFinal.sql](TPFinal.sql) solo en una instancia de demostración. El script apunta a `Hotel` independientemente de `DB_NAME`. Las fechas de las reservas se calculan al insertar los ejemplos.

Reiniciá y elegí la opción 1. Para una demostración local con los datos de ejemplo usá `martina` y `Recep123!` en recepción o `simon` y `Admin123!` en administración. Son credenciales públicas de demostración. Para probar el circuito completo, registrá el check-in de la reserva 501 el día de la carga, reiniciá y usá el DNI 40000101 para consultar la estadía y registrar la salida.

## Reservas desde la consola

Ingresá las fechas como `dd/mm/aaaa`. Dejá la entrada vacía para elegir hoy. La salida debe ser posterior a la entrada, incluso si la estadía cruza el fin de año. Elegí una habitación de la lista o escribí `0` para volver. Guardá el ID de la reserva para el check-in y el ID de la estadía para el check-out.

Para cancelar, elegí la posición de la reserva en la lista y confirmá con `s`. Si ya comenzó la estadía, corresponde registrar la salida en recepción.

## Alcance

Proyecto educativo para datos ficticios. La consola puede mostrar los caracteres al escribir contraseñas. Las vistas en memoria se recargan al iniciar. Para restaurar, cerrá otras sesiones y escribí `RESTAURAR` cuando lo solicite el menú. Esto reemplaza los datos de destino y cierra la aplicación. La copia en el mismo servidor no protege ante pérdida del disco.

## Pruebas automatizadas

En IntelliJ, abrí el proyecto desde `pom.xml` y sincronizá Maven. Si aparece `package org.junit.jupiter.api does not exist`, revisá que `src/main/java` sea la raíz de producción y `src/test/java` la de pruebas. La carpeta `src` completa no debe figurar como raíz de producción. JUnit se usa solo al compilar y ejecutar las pruebas.

Ejecutá `.\mvnw.cmd test` en PowerShell o `./mvnw test` en Linux y macOS. JUnit 5 prueba la disponibilidad en memoria sin credenciales ni conexión a MySQL. Los casos cubren reservas consecutivas y superpuestas, cancelación, ocupación, estadías de cero noches y habitaciones inexistentes.

La fase `verify` también ejecuta estas pruebas y las de contraseñas. Los informes quedan en `target/surefire-reports/`.

La [prueba de integración](src/test/java/clases/HotelMySqlTest.java) requiere MySQL 8.4 descartable y dos bases vacías. Usa una cuenta exclusiva con permisos completos en ambas bases, incluidas las operaciones de modificación y eliminación de tablas. En una terminal de prueba configurá `DB_USER`, `DB_PASSWORD`, `DB_PORT` y un `DB_NAME` como `HotelTest123`. El nombre debe comenzar con `HotelTest` y terminar en dígitos. El respaldo será `HotelTest123_Backup`.

```powershell
.\mvnw.cmd "-Dhotel.integration=true" clean verify
```

El ensayo escribe datos ficticios y deja las tablas creadas. Usá una instancia nueva en cada ejecución. [GitHub Actions](.github/workflows/verify.yml) prepara un servidor temporal para cada pull request y cada push a main.
