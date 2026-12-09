package org.example.dao;

import org.example.modelo.Contacto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

/**
 * DAO de {@link Contacto} implementado con {@link JdbcTemplate}.
 *
 * <p>Spring se encarga de abrir y cerrar conexiones, PreparedStatements y ResultSets,
 * y traduce las {@code SQLException} a excepciones {@code DataAccessException}
 * (no comprobadas). Por eso ya no hacen falta los try-with-resources.</p>
 */
@Repository
public class ContactoDAO implements DAO<Contacto> {

    private static final Logger log = LoggerFactory.getLogger(ContactoDAO.class);

    // --- CONSTANTES SQL ---
    // Se nombran las columnas en lugar de usar SELECT *: si la tabla cambia, la consulta no.
    private static final String COLUMNAS = "id, nombre, email, telefono";
    private static final String FIND_ALL = "SELECT " + COLUMNAS + " FROM contactos";
    private static final String FIND_BY_ID = FIND_ALL + " WHERE id = ?";
    private static final String SAVE = "INSERT INTO contactos (nombre, email, telefono) VALUES (?, ?, ?)";
    private static final String UPDATE = "UPDATE contactos SET nombre = ?, email = ?, telefono = ? WHERE id = ?";
    private static final String DELETE = "DELETE FROM contactos WHERE id = ?";
    private static final String FIND_BY_NAME = FIND_ALL + " WHERE nombre LIKE ?";
    private static final String FIND_BY_EMAIL = FIND_ALL + " WHERE email = ?";

    /** Convierte una fila del ResultSet en un Contacto (sustituye al método mapper). */
    private static final RowMapper<Contacto> MAPPER = (rs, rowNum) -> new Contacto(
            rs.getInt("id"),
            rs.getString("nombre"),
            rs.getString("email"),
            rs.getString("telefono"));

    private final JdbcTemplate jdbc;

    /** Spring inyecta el JdbcTemplate (configurado con application.properties). */
    public ContactoDAO(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<Contacto> save(Contacto contacto) {
        log.info("Intentando guardar nuevo contacto: {}", contacto.getNombre());
        KeyHolder keyHolder = new GeneratedKeyHolder();
        try {
            int rows = jdbc.update(conn -> {
                PreparedStatement pst = conn.prepareStatement(SAVE, Statement.RETURN_GENERATED_KEYS);
                pst.setString(1, contacto.getNombre());
                pst.setString(2, contacto.getEmail());
                pst.setString(3, contacto.getTelefono());
                return pst;
            }, keyHolder);

            if (rows > 0 && keyHolder.getKey() != null) {
                contacto.setId(keyHolder.getKey().intValue());
                log.info("Contacto guardado con ID: {}", contacto.getId());
                return Optional.of(contacto);
            }
        } catch (DuplicateKeyException e) {
            // email es UNIQUE: igual que antes, se registra y se devuelve vacío
            log.warn("No se guardó {}: el email {} ya existe", contacto.getNombre(), contacto.getEmail());
        }
        return Optional.empty();
    }

    @Override
    public List<Contacto> findAll() {
        log.info("Buscando todos los contactos...");
        List<Contacto> contactos = jdbc.query(FIND_ALL, MAPPER);
        log.info("Se encontraron {} contactos.", contactos.size());
        return contactos;
    }

    @Override
    public Optional<Contacto> findById(Integer id) {
        log.info("Buscando contacto por ID: {}", id);
        return jdbc.query(FIND_BY_ID, MAPPER, id).stream().findFirst();
    }

    @Override
    public Optional<Contacto> update(Contacto contacto) {
        log.info("Actualizando contacto con ID: {}", contacto.getId());
        int rows = jdbc.update(UPDATE,
                contacto.getNombre(), contacto.getEmail(), contacto.getTelefono(), contacto.getId());
        if (rows > 0) {
            log.info("Contacto actualizado exitosamente.");
            return Optional.of(contacto);
        }
        log.warn("No se actualizó ningún contacto (ID: {} no encontrado).", contacto.getId());
        return Optional.empty();
    }

    @Override
    public Optional<Contacto> delete(Contacto contacto) {
        log.info("Eliminando contacto con ID: {}", contacto.getId());
        int rows = jdbc.update(DELETE, contacto.getId());
        if (rows > 0) {
            log.info("Contacto eliminado exitosamente.");
            return Optional.of(contacto);
        }
        log.warn("No se eliminó ningún contacto (ID: {} no encontrado).", contacto.getId());
        return Optional.empty();
    }

    // --- MÉTODOS DE BÚSQUEDA ESPECÍFICOS ---

    public List<Contacto> findByNombre(String nombre) {
        log.info("Buscando contactos por nombre (LIKE): {}", nombre);
        return jdbc.query(FIND_BY_NAME, MAPPER, "%" + nombre + "%");
    }

    /** El email es UNIQUE, así que como mucho hay un contacto: se devuelve un Optional. */
    public Optional<Contacto> findByEmail(String email) {
        log.info("Buscando contacto por email (exacto): {}", email);
        return jdbc.query(FIND_BY_EMAIL, MAPPER, email).stream().findFirst();
    }
}
