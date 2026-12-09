package org.example;

import org.example.dao.ContactoDAO;
import org.example.modelo.Contacto;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Comprueba que el guion de AgendaRunner deja la base de datos en el mismo estado
 * aunque se ejecute varias veces seguidas.
 */
@SpringBootTest
class AgendaRunnerTest {

    @Autowired
    private AgendaRunner runner;

    @Autowired
    private ContactoDAO dao;

    @Autowired
    private DataSource dataSource;

    @BeforeEach
    void vaciarTabla() throws SQLException {
        try (Connection conn = dataSource.getConnection();
             Statement st = conn.createStatement()) {
            st.executeUpdate("DELETE FROM contactos");
        }
    }

    @AfterAll
    static void borrarCsv() throws Exception {
        Files.deleteIfExists(Path.of(AgendaRunner.ARCHIVO_CSV));
    }

    /** Estado de la tabla sin los ID, que cambian de una ejecución a otra. */
    private List<String> estado() {
        return dao.findAll().stream()
                .map(c -> c.getNombre() + "|" + c.getEmail() + "|" + c.getTelefono())
                .sorted()
                .toList();
    }

    @Test
    void elGuionDejaSoloAPedroConElTelefonoActualizado() {
        runner.run();

        List<Contacto> contactos = dao.findAll();
        assertThat(contactos).hasSize(1);
        assertThat(contactos.get(0).getNombre()).isEqualTo("Pedro Garcia");
        assertThat(contactos.get(0).getTelefono()).isEqualTo("666777666");
    }

    @Test
    void ejecutarElGuionVariasVecesDaElMismoResultado() {
        runner.run();
        List<String> primeraVez = estado();

        runner.run();
        runner.run();

        assertThat(estado()).isEqualTo(primeraVez);
    }
}
