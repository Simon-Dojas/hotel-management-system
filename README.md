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
2. Usá una cuenta local dedicada con permisos para crear la base `Hotel` y sus tablas, consultar, insertar, actualizar y eliminar registros. La función de respaldo requiere permisos adicionales sobre `Hotel_Backup`.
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

## Primera prueba

Al iniciar, la aplicación crea la base y las tablas si faltan. Verificá que aparezca el menú principal y elegí `0` para salir. Para cargar datos de ejemplo, ejecutá [TPFinal.sql](TPFinal.sql) en una base local de prueba después del primer inicio. El script usa fechas fijas y contiene credenciales de demostración.

## Alcance

Proyecto educativo. Usá datos ficticios. Las contraseñas de los empleados se almacenan en texto plano y el acceso de pasajeros usa únicamente el DNI. Las credenciales de conexión a MySQL se gestionan por separado. La restauración de un respaldo reemplaza los datos de destino.

## Pruebas automatizadas

Ejecutá `.\mvnw.cmd test` en PowerShell o `./mvnw test` en Linux y macOS. JUnit 5 prueba la disponibilidad en memoria sin credenciales ni conexión a MySQL. Los casos cubren reservas consecutivas y superpuestas, cancelación, ocupación, estadías de cero noches y habitaciones inexistentes.

La fase `verify` también ejecuta estas pruebas. Los informes quedan en `target/surefire-reports/`. La conexión a MySQL se verifica por separado con la prueba de arranque.
