package org.example.dao;

import org.example.modelo.Contacto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests del DAO contra una base de datos H2 en memoria (ver src/test/resources/application.properties).
 */
@SpringBootTest
class ContactoDAOTest {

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

    private Contacto nuevo(String nombre, String email) {
        return new Contacto(null, nombre, email, "600000000");
    }

    @Test
    void saveAsignaElIdGenerado() {
        Optional<Contacto> guardado = dao.save(nuevo("Ana", "ana@correo.com"));

        assertThat(guardado).isPresent();
        assertThat(guardado.get().getId()).isNotNull();
        assertThat(dao.findById(guardado.get().getId())).contains(guardado.get());
    }

    @Test
    void saveConEmailRepetidoDevuelveVacio() {
        dao.save(nuevo("Ana", "ana@correo.com"));

        assertThat(dao.save(nuevo("Otra Ana", "ana@correo.com"))).isEmpty();
        assertThat(dao.findAll()).hasSize(1);
    }

    @Test
    void findByIdInexistenteDevuelveVacio() {
        assertThat(dao.findById(9999)).isEmpty();
    }

    @Test
    void updateCambiaLosDatos() {
        Contacto ana = dao.save(nuevo("Ana", "ana@correo.com")).orElseThrow();
        ana.setTelefono("611111111");

        assertThat(dao.update(ana)).isPresent();
        assertThat(dao.findById(ana.getId()).orElseThrow().getTelefono()).isEqualTo("611111111");
    }

    @Test
    void updateDeContactoInexistenteDevuelveVacio() {
        assertThat(dao.update(new Contacto(9999, "Nadie", "nadie@correo.com", null))).isEmpty();
    }

    @Test
    void deleteBorraElContacto() {
        Contacto ana = dao.save(nuevo("Ana", "ana@correo.com")).orElseThrow();

        assertThat(dao.delete(ana)).isPresent();
        assertThat(dao.findById(ana.getId())).isEmpty();
        assertThat(dao.delete(ana)).isEmpty();
    }

    @Test
    void findByNombreBuscaPorParteDelNombre() {
        dao.save(nuevo("Pedro Garcia", "pedro@correo.com"));
        dao.save(nuevo("Pedro Lopez", "plopez@correo.com"));
        dao.save(nuevo("Ana", "ana@correo.com"));

        assertThat(dao.findByNombre("Pedro")).extracting(Contacto::getNombre)
                .containsExactlyInAnyOrder("Pedro Garcia", "Pedro Lopez");
    }

    @Test
    void findByEmailEsBusquedaExacta() {
        dao.save(nuevo("Ana", "ana@correo.com"));

        assertThat(dao.findByEmail("ana@correo.com")).map(Contacto::getNombre).contains("Ana");
        assertThat(dao.findByEmail("ana@")).isEmpty();
    }
}
