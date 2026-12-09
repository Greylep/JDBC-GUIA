# JDBC-GUIA · Agenda de contactos con Spring Boot, JDBC y MySQL

Proyecto de práctica para aprender acceso a datos con **JDBC** sobre **MySQL**, usando **Spring Boot** y `JdbcTemplate`.
La aplicación es una agenda de contactos de consola: crea la tabla, guarda, lista, actualiza, busca y elimina contactos, y los exporta e importa en CSV.

> La versión anterior, con JDBC puro (`DataManager`, `Connection`, `PreparedStatement`), sigue disponible en el historial: commit [`0a37782`](https://github.com/Greylep/JDBC-GUIA/tree/0a37782).

## Contenido del repositorio

| Ruta | Qué es |
|---|---|
| `JDBC-Practica/` | El proyecto Maven con Spring Boot |
| `PasosDesarrolloJDBCpractica.pdf` | Los pasos que se siguieron para construir el proyecto |
| `GuiaJDBCplantilla.pdf` | Guía para reutilizar el proyecto como plantilla con otra entidad (por ejemplo, `Alumno`) |

## Tecnologías

- Java 21
- Spring Boot 4.0.2 (`spring-boot-starter-jdbc`: `JdbcTemplate` y pool de conexiones HikariCP)
- MySQL con el driver `mysql-connector-j`
- Lombok
- Apache Commons CSV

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
    │   ├── dao/ContactoDAO.java   @Repository con JdbcTemplate
    │   └── utils/CSVUtils.java    @Component para exportar e importar CSV
    └── resources/
        ├── application.properties Conexión a MySQL
        └── schema.sql             CREATE TABLE contactos
```

## Cómo funciona

1. `Main` arranca Spring Boot.
2. Spring crea el `DataSource` (HikariCP) con los datos de `application.properties`. Si la base `agenda_db` no existe, la crea gracias a `createDatabaseIfNotExist=true`.
3. Spring ejecuta `schema.sql` (`spring.sql.init.mode=always`) y crea la tabla `contactos` si no existe.
4. Spring crea los beans `ContactoDAO` y `CSVUtils` y los inyecta en `AgendaRunner` por constructor.
5. `AgendaRunner.run()` ejecuta las historias de usuario: guardar, listar, actualizar, buscar por nombre, eliminar, exportar a `agenda.csv` e importar desde él.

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

## Del JDBC puro a Spring Boot

| JDBC puro (versión anterior) | Spring Boot (esta versión) |
|---|---|
| `DataManager` crea un `MysqlDataSource` (Singleton) | Spring crea el `DataSource` (HikariCP) desde `application.properties` |
| `DataManager.inicializarBaseDeDatos()` lee `data.sql` | Spring ejecuta `schema.sql` al arrancar |
| `Connection`, `PreparedStatement`, `ResultSet` y try-with-resources | `JdbcTemplate` abre y cierra los recursos |
| Método privado `mapper(ResultSet)` | `RowMapper<Contacto>` |
| `SQLException` comprobada | `DataAccessException` no comprobada (por ejemplo, `DuplicateKeyException`) |
| `new ContactoDAO(dataSource)` y `new CSVUtils()` en `main` | `@Repository` y `@Component`, inyectados por constructor |
| Todo el flujo en `main` | `AgendaRunner` (`CommandLineRunner`) |
