package org.example.dao;

import org.example.modelo.Contacto;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Implementación concreta del DAO (Data Access Object) para la entidad {@link Contacto}.
 *
 * <p>Esta clase encapsula toda la lógica de acceso a datos (JDBC) para la tabla 'contactos'.
 * Usa JDBC puro: {@link Connection}, {@link PreparedStatement} y {@link ResultSet},
 * cerrados con try-with-resources.</p>
 *
 * <p>Es un {@code @Repository}: Spring crea una instancia y le inyecta el {@link DataSource}
 * (el pool de conexiones configurado en application.properties).</p>
 */
@Repository
public class ContactoDAO implements DAO<Contacto> {

    private static final Logger logger = Logger.getLogger(ContactoDAO.class.getName());

    private final DataSource dataSource;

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


    /**
     * Constructor para la Inyección de Dependencias.
     *
     * <p>Spring le pasa el {@link DataSource} (pool de conexiones). Antes lo
     * obteníamos con {@code DataManager.getDataSource()}; ahora lo crea Spring.</p>
     *
     * @param dataSource El DataSource configurado para la base de datos 'agenda_db'.
     */
    public ContactoDAO(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /**
     * Método de utilidad privado (helper) para "mapear" una fila de un {@link ResultSet}
     * a un objeto {@link Contacto}.
     *
     * @param rs El ResultSet posicionado en la fila actual.
     * @return Un objeto {@link Contacto} poblado con los datos de la fila.
     * @throws SQLException Si ocurre un error al acceder a las columnas del ResultSet.
     */
    private Contacto mapper(ResultSet rs) throws SQLException {
        Integer id = rs.getInt("id");
        String nombre = rs.getString("nombre");
        String email = rs.getString("email");
        String telefono = rs.getString("telefono");
        return new Contacto(id, nombre, email, telefono);
    }


    // --- IMPLEMENTACIÓN DE MÉTODOS CRUD ---

    /**
     * Guarda un nuevo contacto en la BBDD. Utiliza {@link Statement#RETURN_GENERATED_KEYS}
     * para recuperar y asignar el ID auto-generado al objeto Contacto.
     *
     * @param contacto El objeto {@link Contacto} a guardar (sin ID).
     * @return Un {@link Optional} con el contacto guardado (con el ID asignado)
     * o {@link Optional#empty()} si falla la inserción (por ejemplo, email repetido).
     */
    @Override
    public Optional<Contacto> save(Contacto contacto) {
        logger.info("Intentando guardar nuevo contacto: " + contacto.getNombre());

        // try-with-resources: cierra automáticamente conn y pst
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pst = conn.prepareStatement(SAVE, Statement.RETURN_GENERATED_KEYS)) {

            // PreparedStatement previene SQL Injection
            pst.setString(1, contacto.getNombre());
            pst.setString(2, contacto.getEmail());
            pst.setString(3, contacto.getTelefono());

            int rowsAffected = pst.executeUpdate();

            if (rowsAffected > 0) {
                // Recuperamos el ID generado
                try (ResultSet keys = pst.getGeneratedKeys()) {
                    if (keys.next()) {
                        contacto.setId(keys.getInt(1));
                        logger.info("Contacto guardado con ID: " + contacto.getId());
                        return Optional.of(contacto);
                    }
                }
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error al guardar contacto: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    /**
     * Recupera todos los contactos de la base de datos.
     *
     * @return Una {@link List} de {@link Contacto}. Si no hay contactos o
     * ocurre un error, devuelve una lista vacía (nunca {@code null}).
     */
    @Override
    public List<Contacto> findAll() {
        logger.info("Buscando todos los contactos...");
        List<Contacto> contactos = new ArrayList<>();

        try (Connection conn = dataSource.getConnection();
             PreparedStatement pst = conn.prepareStatement(FIND_ALL);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                contactos.add(mapper(rs)); // Reutilizamos el mapper
            }
            logger.info("Se encontraron " + contactos.size() + " contactos.");
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error al buscar todos los contactos: " + e.getMessage(), e);
        }
        return contactos;
    }

    /**
     * Busca un contacto específico por su clave primaria (ID).
     *
     * @param id La clave primaria (ID) del contacto a buscar.
     * @return Un {@link Optional} con el {@link Contacto} si se encuentra,
     * o {@link Optional#empty()} si no existe o si ocurre un error.
     */
    @Override
    public Optional<Contacto> findById(Integer id) {
        logger.info("Buscando contacto por ID: " + id);

        try (Connection conn = dataSource.getConnection();
             PreparedStatement pst = conn.prepareStatement(FIND_BY_ID)) {

            pst.setInt(1, id);

            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    logger.info("Contacto encontrado con ID: " + id);
                    return Optional.of(mapper(rs));
                } else {
                    logger.warning("No se encontró contacto con ID: " + id);
                }
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error al buscar contacto por ID: " + id, e);
        }
        return Optional.empty();
    }

    /**
     * Actualiza los datos de un contacto existente, identificado por su ID.
     *
     * @param contacto El objeto {@link Contacto} con los datos actualizados (debe incluir el ID).
     * @return Un {@link Optional} con el contacto actualizado si la operación
     * fue exitosa (afectó > 0 filas), o {@link Optional#empty()} si falló.
     */
    @Override
    public Optional<Contacto> update(Contacto contacto) {
        logger.info("Actualizando contacto con ID: " + contacto.getId());

        try (Connection conn = dataSource.getConnection();
             PreparedStatement pst = conn.prepareStatement(UPDATE)) {

            pst.setString(1, contacto.getNombre());
            pst.setString(2, contacto.getEmail());
            pst.setString(3, contacto.getTelefono());
            pst.setInt(4, contacto.getId()); // El ID va en el WHERE

            int rowsAffected = pst.executeUpdate();
            if (rowsAffected > 0) {
                logger.info("Contacto actualizado exitosamente.");
                return Optional.of(contacto);
            } else {
                logger.warning("No se actualizó ningún contacto (ID: " + contacto.getId() + " no encontrado).");
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error al actualizar contacto: " + contacto.getId(), e);
        }
        return Optional.empty();
    }

    /**
     * Elimina un contacto de la base de datos usando su ID.
     *
     * @param contacto El objeto {@link Contacto} a eliminar (solo se usa el ID).
     * @return Un {@link Optional} con el contacto que se eliminó si la
     * operación fue exitosa, o {@link Optional#empty()} si falló.
     */
    @Override
    public Optional<Contacto> delete(Contacto contacto) {
        logger.info("Eliminando contacto con ID: " + contacto.getId());

        try (Connection conn = dataSource.getConnection();
             PreparedStatement pst = conn.prepareStatement(DELETE)) {

            pst.setInt(1, contacto.getId());

            int rowsAffected = pst.executeUpdate();
            if (rowsAffected > 0) {
                logger.info("Contacto eliminado exitosamente.");
                return Optional.of(contacto);
            } else {
                logger.warning("No se eliminó ningún contacto (ID: " + contacto.getId() + " no encontrado).");
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error al eliminar contacto: " + contacto.getId(), e);
        }
        return Optional.empty();
    }


    // --- MÉTODOS DE BÚSQUEDA ESPECÍFICOS ---

    /**
     * Busca contactos cuyo nombre contenga el texto proporcionado (búsqueda LIKE).
     *
     * @param nombre El texto a buscar dentro de los nombres de los contactos.
     * @return Una {@link List} de {@link Contacto} que coinciden con la búsqueda.
     * Devuelve una lista vacía si no hay coincidencias o hay un error.
     */
    public List<Contacto> findByNombre(String nombre) {
        logger.info("Buscando contactos por nombre (LIKE): " + nombre);
        List<Contacto> contactos = new ArrayList<>();

        try (Connection conn = dataSource.getConnection();
             PreparedStatement pst = conn.prepareStatement(FIND_BY_NAME)) {

            pst.setString(1, "%" + nombre + "%");

            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    contactos.add(mapper(rs));
                }
                logger.info("Búsqueda por nombre '" + nombre + "' encontró " + contactos.size() + " resultados.");
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error al buscar por nombre: " + nombre, e);
        }
        return contactos;
    }

    /**
     * Busca el contacto que tenga exactamente ese email.
     * El email es UNIQUE, así que como mucho hay uno: se devuelve un {@link Optional}.
     *
     * @param email El email exacto a buscar.
     * @return Un {@link Optional} con el contacto, o {@link Optional#empty()} si no existe.
     */
    public Optional<Contacto> findByEmail(String email) {
        logger.info("Buscando contacto por email (exacto): " + email);

        try (Connection conn = dataSource.getConnection();
             PreparedStatement pst = conn.prepareStatement(FIND_BY_EMAIL)) {

            pst.setString(1, email);

            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapper(rs));
                }
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error al buscar por email: " + email, e);
        }
        return Optional.empty();
    }
}
