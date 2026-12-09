package org.example;

import org.example.dao.ContactoDAO;
import org.example.modelo.Contacto;
import org.example.utils.CSVUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Ejecuta las historias de usuario de la agenda al arrancar la aplicación
 * (es el contenido del antiguo método main).
 *
 * <p>Spring inyecta ContactoDAO y CSVUtils por constructor:
 * ya no hace falta crearlos con new ni usar DataManager.</p>
 */
@Component
public class AgendaRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AgendaRunner.class);

    private final ContactoDAO contactoDAO;
    private final CSVUtils csvUtils;

    public AgendaRunner(ContactoDAO contactoDAO, CSVUtils csvUtils) {
        this.contactoDAO = contactoDAO;
        this.csvUtils = csvUtils;
    }

    @Override
    public void run(String... args) {
        log.info("INICIANDO APLICACIÓN AGENDA");

        // Añadir un nuevo contacto
        log.info("Guardando un nuevo contacto Pedro");
        Contacto pedro = new Contacto(null, "Pedro Garcia", "pedrito@correo.com", "666666666");
        Optional<Contacto> pedroGuardado = contactoDAO.save(pedro);

        log.info("Guardando otro contacto Francisco");
        Contacto francisco = new Contacto(null, "Francisco Lopez", "francisko@correo.com", "777777777");
        contactoDAO.save(francisco);

        // Ver todos los contactos guardados
        log.info("Mostrando todos los contactos");
        contactoDAO.findAll().forEach(c -> System.out.println("-> " + c));

        // Modificar los datos de un contacto
        log.info("Actualizando teléfono de Pedro García");
        if (pedroGuardado.isPresent()) {
            Contacto pedroActualizado = pedroGuardado.get();
            pedroActualizado.setTelefono("666777666");
            contactoDAO.update(pedroActualizado);
            log.info("Actualizado.");
        } else {
            log.warn("No se pudo actualizar");
        }

        // Buscar contactos por nombre
        log.info("Buscando contactos por nombre: Pedro");
        contactoDAO.findByNombre("Pedro").forEach(c -> System.out.println("-> " + c));

        // Eliminar un contacto (solo si se guardó y tiene ID)
        if (francisco.getId() != null) {
            log.info("Eliminando a Francisco Lopez");
            contactoDAO.delete(francisco);
        }
        contactoDAO.findAll().forEach(c -> System.out.println("-> " + c));

        // Volcar todos los contactos a un archivo CSV
        log.info("Exportando contactos a 'agenda.csv'");
        csvUtils.exportarCSV(contactoDAO.findAll(), "agenda.csv");

        // Leer contactos desde un archivo CSV y cargarlos en BD
        log.info("Importando contactos");
        List<Contacto> importados = csvUtils.importarCSV("agenda.csv");
        log.info("Guardando contactos importados en la base de datos");
        importados.forEach(contactoDAO::save);

        // Mostrar todos los contactos
        log.info("Todos los contactos de la base de datos");
        contactoDAO.findAll().forEach(c -> System.out.println("-> " + c));

        log.info("APLICACIÓN FINALIZADA");
    }
}
