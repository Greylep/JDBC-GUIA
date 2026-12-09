# JDBC-GUIA · Agenda de contactos con Spring Boot, JDBC y MySQL

Proyecto de práctica para aprender acceso a datos con **JDBC puro** sobre **MySQL**: `Connection`, `PreparedStatement`, `ResultSet` y try-with-resources, como en clase. **Spring Boot** solo crea la conexión (`DataSource`), ejecuta el script SQL y conecta las clases.
La aplicación es una agenda de contactos de consola: crea la tabla, guarda, lista, actualiza, busca y elimina contactos, y los exporta e importa en CSV. El guion se puede ejecutar varias veces seguidas con el mismo resultado.

> La versión original sin Spring, con la clase `DataManager`, sigue disponible en el historial: commit [`0a37782`](https://github.com/Greylep/JDBC-GUIA/tree/0a37782).

## Contenido del repositorio

| Ruta | Qué es |
|---|---|
| `JDBC-Practica/` | El proyecto Maven con Spring Boot |
| `PasosDesarrolloJDBCpractica.pdf` | Los pasos que se siguieron para construir el proyecto |
| `GuiaJDBCplantilla.pdf` | Guía para reutilizar el proyecto como plantilla con otra entidad (por ejemplo, `Alumno`) |

## Tecnologías

- Java 21
- Spring Boot 4.0.2 (`spring-boot-starter-jdbc`: crea el `DataSource`, un pool de conexiones HikariCP). No se usa `JdbcTemplate`.
- MySQL con el driver `mysql-connector-j`
- Lombok
- Apache Commons CSV 1.14.1
- JUnit 5 y H2 (base de datos en memoria) para los tests

## Estructura del proyecto

```
JDBC-Practica/
├── pom.xml
└── src/main/
    ├── java/org/example/
    │   ├── Main.java              @SpringBootApplication: arranca Spring
    │   ├── AgendaRunner.java      CommandLineRunner: ejecuta las historias de usuario
    │   ├── modelo/Contacto.java   Entidad (POJO con Lombok)
    │   ├── dao/DAO.java           Interfaz genérica CRUD
    │   ├── dao/ContactoDAO.java   @Repository con JDBC puro (recibe el DataSource)
    │   └── utils/CSVUtils.java    @Component para exportar e importar CSV
    └── resources/
        ├── application.properties Conexión a MySQL
        └── schema.sql             CREATE TABLE contactos
└── src/test/
    ├── java/org/example/
    │   ├── AgendaRunnerTest.java  El guion da el mismo resultado al repetirlo
    │   ├── dao/ContactoDAOTest.java
    │   └── utils/CSVUtilsTest.java
    └── resources/
        └── application.properties Conexión a H2 en memoria (modo MySQL)
```

## Cómo funciona

1. `Main` arranca Spring Boot.
2. Spring crea el `DataSource` (HikariCP) con los datos de `application.properties`. Si la base `agenda_db` no existe, la crea gracias a `createDatabaseIfNotExist=true`.
3. Spring ejecuta `schema.sql` (`spring.sql.init.mode=always`) y crea la tabla `contactos` si no existe.
4. Spring crea `ContactoDAO` (pasándole el `DataSource`) y `CSVUtils`, y los inyecta en `AgendaRunner` por constructor. El DAO abre una conexión con `dataSource.getConnection()` en cada método y la cierra con try-with-resources.
5. `AgendaRunner.run()` ejecuta las historias de usuario:
   1. Guarda a Pedro y a Francisco. Si ya existen de una ejecución anterior (mismo email), los reutiliza en lugar de chocar con el `UNIQUE`.
   2. Lista todos los contactos, cambia el teléfono de Pedro y lo comprueba con `findById`.
   3. Busca por nombre y elimina a Francisco.
   4. Exporta los contactos a `agenda.csv`.
   5. Simula una pérdida de datos borrando a Pedro e importa el CSV: omite los contactos que ya están en la base de datos y restaura los que faltan.

## Requisitos

- JDK 21 o superior
- Maven (o IntelliJ IDEA, que lo incluye)
- Un servidor MySQL en `localhost:3306`

## Configuración

`JDBC-Practica/src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/agenda_db?createDatabaseIfNotExist=true
spring.datasource.username=${DB_USER:root}
spring.datasource.password=${DB_PASSWORD:root}
spring.sql.init.mode=always
```

Por defecto se usa el usuario `root` con contraseña `root`. Para usar otros, define las variables de entorno antes de ejecutar:

```powershell
$env:DB_USER="tu_usuario"; $env:DB_PASSWORD="tu_password"
```

## Ejecución

Desde IntelliJ, abre `JDBC-Practica` como proyecto Maven y ejecuta `Main`. Desde la terminal:

```powershell
cd JDBC-Practica
mvn spring-boot:run
```

El archivo `agenda.csv` se genera en la carpeta desde la que se ejecuta la aplicación.

## Tests

Los tests usan una base de datos H2 en memoria, así que **no necesitan MySQL**:

```powershell
cd JDBC-Practica
mvn test
```

| Test | Qué comprueba |
|---|---|
| `ContactoDAOTest` | Cada operación del DAO, incluido el email repetido y los ID inexistentes |
| `CSVUtilsTest` | Exportar e importar (con comas y comillas), celdas vacías como `null` y archivo inexistente |
| `AgendaRunnerTest` | El guion deja la base de datos igual aunque se ejecute varias veces |

## Del proyecto de clase a esta versión

El código de acceso a datos es el mismo que en clase. Lo que cambia es quién crea la conexión y los objetos:

| Proyecto de clase (sin Spring) | Esta versión (Spring Boot + JDBC puro) |
|---|---|
| `DataManager` crea un `MysqlDataSource` (Singleton) | Spring crea el `DataSource` (HikariCP) desde `application.properties` |
| `DataManager.inicializarBaseDeDatos()` lee `data.sql` | Spring ejecuta `schema.sql` al arrancar |
| `new ContactoDAO(DataManager.getDataSource())` | `@Repository`: Spring le pasa el `DataSource` por constructor |
| `new CSVUtils()` | `@Component`, inyectado por constructor |
| `Connection`, `PreparedStatement`, `ResultSet` y try-with-resources | Igual |
| Método privado `mapper(ResultSet)` | Igual |
| `catch (SQLException e)` y `Optional.empty()` | Igual |
| `Logger` de `java.util.logging` | Igual |
| Todo el flujo en `main` | `AgendaRunner` (`CommandLineRunner`) |
| Sin tests | Tests con JUnit 5 sobre H2 en memoria |
