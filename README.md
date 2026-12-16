# CineEstrellaEx

Aplicación de escritorio para registrar y consultar entradas de CineEstrella. Permite elegir entradas Tradicionales o VIP, asociarlas a clientes, calcular precios y puntos, y avanzar el estado de cada entrada.

## Tecnologías

- Java 21
- JavaFX y FXML
- Maven
- MySQL Connector/J
- MySQL local en Laragon

## Funciones principales

- Registro de entradas Tradicionales 2D/3D y VIP con opciones de butaca y combo.
- Validación del código de butaca con formato `S1-A01` a `S3-J20`.
- Cálculo de precio y puntos según el tipo de entrada.
- Estados `Reservada`, `Pagada` y `Utilizada`.
- Capacidad de 20 entradas Tradicionales y 8 VIP que no estén Utilizadas.
- Tabla con distinción visual de cada estado.

## Estructura

- `model/`: clientes, entradas, reglas y fidelización.
- `Controller/`: eventos y validación de la interfaz.
- `dao/`: contrato DAO y acceso a MySQL.
- `repository/`: operaciones que consume el controlador.
- `conexion/`: configuración JDBC.
- `src/main/resources/`: vista FXML y estilos CSS.
- `scripts/cineestrellaex_mysql.sql`: creación del esquema relacional.

## Preparar la base de datos

1. Inicia MySQL desde Laragon.
2. Abre `scripts/cineestrellaex_mysql.sql` en HeidiSQL o en la consola de MySQL.
3. Ejecuta el script para crear la base `cineestrellaex` y sus tablas.
4. Si tu configuración local de MySQL es distinta, ajusta la URL, usuario y clave en `ConexionBD.java`.

## Ejecutar

Abre la carpeta como proyecto Maven en IntelliJ IDEA y ejecuta la clase `tobal.cl.cineestrellaex.App`. También puedes ejecutar `mvn javafx:run` desde una instalación de Maven con JDK 21.

Los datos de las entradas y clientes se guardan en MySQL; el programa no usa archivos locales como almacenamiento final.
