# Sistema de administración hotelera

[![Verificación](https://github.com/Simon-Dojas/hotel-management-system/actions/workflows/verify.yml/badge.svg)](https://github.com/Simon-Dojas/hotel-management-system/actions/workflows/verify.yml)

Aplicación de consola en **Java 25, JDBC y MySQL**. Permite consultar disponibilidad por fechas, reservar habitaciones y registrar entradas y salidas. Cada perfil tiene su propio menú.

[Descargar código ZIP](https://github.com/Simon-Dojas/hotel-management-system/archive/refs/heads/main.zip) · [Ver modelo de datos](DIAGRAMA.jpeg) · [Ir a las pruebas](#pruebas-automatizadas)

## Probar con Docker

Necesitás Docker Desktop iniciado en modo de contenedores Linux o Docker Engine con Compose v2 actualizado. Docker se encarga de Java, Maven y MySQL. La primera ejecución requiere internet y puede tardar varios minutos.

1. Descargá el ZIP, extraelo y abrí la carpeta que contiene `compose.yaml`.
2. En Windows, hacé doble clic en **demo.cmd**. En macOS o Linux, ejecutá **`sh demo.sh`** desde esa carpeta.
3. Al ver el menú principal, ingresá cada dato en una línea. Para entrar a recepción, escribí `1`, luego `martina` y después `Recep123!`.

Si preferís la terminal, los lanzadores ejecutan este comando desde la raíz del proyecto.

```sh
docker compose run --rm --build hotel
```

| Perfil | Opción inicial | Usuario o DNI | Contraseña |
| --- | --- | --- | --- |
| Recepción | 1 | martina | `Recep123!` |
| Administración | 1 | simon | `Admin123!` |
| Pasajero | 2 | 40000108 | `Pasajero123!` |

Son cuentas públicas de demostración. Usá únicamente datos ficticios. La demo incluye 12 habitaciones, 8 reservas y una estadía abierta.

### Recorrido por recepción

1. Elegí `12` para consultar las reservas. La **501** corresponde a la habitación **101** y comienza el día de la carga.
2. Ese mismo día, elegí `3` e ingresá `501`. Anotá el **ID de estadía** que devuelve el check-in.
3. Salí con `0` en ambos menús y volvé a ejecutar la demo para comprobar que se guardó.
4. Ingresá a recepción, elegí `4`, escribí el DNI `40000101` y luego el ID de estadía del paso 2.

### Cerrar o reiniciar

La base sigue activa al salir de Java. Usá `docker compose down` para detenerla y conservar los cambios. Los ejemplos se cargan solo al crear el volumen.

**Para borrar todos los datos de esta demo**, incluido el respaldo de demostración, ejecutá `docker compose down -v` desde esta carpeta. El próximo inicio recreará los ejemplos con fechas nuevas.

Si el puerto 13306 está ocupado, creá un archivo `.env` junto a `compose.yaml` con `HOTEL_PORT=13307`. Usá ese nuevo puerto también en el editor. Si Docker no responde, comprobá que esté iniciado con `docker info`.

## Ejecutar desde IntelliJ IDEA o VS Code

1. Instalá un JDK 25. En VS Code instalá también Extension Pack for Java.
2. Abrí la carpeta del proyecto, importá `pom.xml` como proyecto Maven y elegí el JDK 25.
3. Iniciá solo MySQL con `docker compose up -d --wait db`. No vuelvas a importar el SQL.
4. En la configuración de ejecución de `src/main/java/Main.java`, agregá las siguientes variables de entorno. En IntelliJ podés pegar la línea completa en **Environment variables**.

```text
DB_USER=hotel_demo;DB_PASSWORD=local_demo_25;DB_NAME=Hotel;DB_PORT=13306
```

En VS Code podés usar el archivo [launch.json](.vscode/launch.json) incluido. Elegí **Hotel (demo local)** en Ejecutar y depurar. Usá una sola sesión a la vez.

## Ejecutar el JAR

Con Java 25 o superior y la base de Docker iniciada como en el paso 3, colocá `hotel-management-system.jar` en la raíz. Si lo compilaste localmente, usá la ruta `target/hotel-management-system.jar` en el comando.

**PowerShell**

```powershell
$env:DB_USER='hotel_demo'
$env:DB_PASSWORD='local_demo_25'
$env:DB_NAME='Hotel'
$env:DB_PORT='13306'
java -jar hotel-management-system.jar
```

**macOS y Linux**

```sh
DB_USER=hotel_demo DB_PASSWORD=local_demo_25 DB_NAME=Hotel DB_PORT=13306 java -jar hotel-management-system.jar
```

## Arquitectura y autoría

- [Menus](src/main/java/Menus) gestiona la interacción por consola según el perfil.
- [clases](src/main/java/clases) contiene las entidades y las reglas de disponibilidad, reservas y estadías.
- [ConexioSQL](src/main/java/ConexioSQL) implementa la persistencia mediante JDBC y las operaciones de respaldo.

Este repositorio continúa el [proyecto universitario desarrollado en equipo](https://github.com/reduxlux/TPFinal2). Las mejoras de este fork incluyen la configuración mediante variables de entorno, Maven, pruebas automatizadas y el entorno de demostración con Docker.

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

## Primera prueba con MySQL manual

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
