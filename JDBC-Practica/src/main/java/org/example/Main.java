package org.example;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada de Spring Boot.
 *
 * <p>Al arrancar, Spring crea el DataSource (HikariCP), ejecuta schema.sql,
 * crea los beans (ContactoDAO, CSVUtils, AgendaRunner) y ejecuta AgendaRunner.</p>
 */
@SpringBootApplication
public class Main {

    public static void main(String[] args) {
        SpringApplication.run(Main.class, args);
    }
}
