package org.example;

import org.example.dao.ContactoDAO;
import org.example.modelo.Contacto;
import org.example.utils.CSVUtils;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

/**
 * Ejecuta las historias de usuario de la agenda al arrancar la aplicación
 * (es el contenido del antiguo método main).
 *
 * <p>Spring inyecta ContactoDAO y CSVUtils por constructor:
 * ya no hace falta crearlos con new ni usar DataManager.</p>
 *
 * <p>El guion se puede ejecutar varias veces seguidas con el mismo resultado:
 * si un contacto ya existe (mismo email) se reutiliza en lugar de intentar guardarlo otra vez.</p>
 */
@Component
public class AgendaRunner implements CommandLineRunner {

    private static final Logger logger = Logger.getLogger(AgendaRunner.class.getName());

    static final String ARCHIVO_CSV = "agenda.csv";

    private final ContactoDAO contactoDAO;
    private final CSVUtils csvUtils;

    public AgendaRunner(ContactoDAO contactoDAO, CSVUtils csvUtils) {
        this.contactoDAO = contactoDAO;
        this.csvUtils = csvUtils;
    }

    @Override
    public void run(String... args) {
        logger.info("INICIANDO APLICACIÓN AGENDA");

        // Añadir contactos (o reutilizarlos si ya estaban de una ejecución anterior)
        logger.info("Guardando el contacto Pedro");
        Optional<Contacto> pedro = guardarSiNoExiste(
                new Contacto(null, "Pedro Garcia", "pedrito@correo.com", "666666666"));

        logger.info("Guardando el contacto Francisco");
        Optional<Contacto> francisco = guardarSiNoExiste(
                new Contacto(null, "Francisco Lopez", "francisko@correo.com", "777777777"));

        // Ver todos los contactos guardados
        logger.info("Mostrando todos los contactos");
        mostrar(contactoDAO.findAll());

        // Modificar los datos de un contacto y comprobarlo buscándolo por su ID
        logger.info("Actualizando teléfono de Pedro García");
        if (pedro.isPresent()) {
            Contacto pedroActualizado = pedro.get();
            pedroActualizado.setTelefono("666777666");
            contactoDAO.update(pedroActualizado);
            contactoDAO.findById(pedroActualizado.getId())
                    .ifPresent(c -> logger.info("Comprobado en la base de datos: " + c));
        } else {
            logger.warning("No se pudo actualizar: Pedro no está en la base de datos");
        }

        // Buscar contactos por nombre
        logger.info("Buscando contactos por nombre: Pedro");
        mostrar(contactoDAO.findByNombre("Pedro"));

        // Eliminar un contacto
        if (francisco.isPresent()) {
            logger.info("Eliminando a Francisco Lopez");
            contactoDAO.delete(francisco.get());
        }
        mostrar(contactoDAO.findAll());

        // Volcar todos los contactos a un archivo CSV (copia de seguridad)
        logger.info("Exportando contactos a '" + ARCHIVO_CSV + "'");
        csvUtils.exportarCSV(contactoDAO.findAll(), ARCHIVO_CSV);

        // Simular una pérdida de datos para que la importación tenga algo que recuperar
        if (pedro.isPresent()) {
            logger.info("Simulando pérdida de datos: se elimina a Pedro de la base de datos");
            contactoDAO.delete(pedro.get());
        }

        // Leer contactos desde el CSV y cargar solo los que falten en la base de datos
        logger.info("Importando contactos desde '" + ARCHIVO_CSV + "'");
        List<Contacto> importados = csvUtils.importarCSV(ARCHIVO_CSV);
        int restaurados = 0;
        for (Contacto contacto : importados) {
            if (contacto.getEmail() != null && contactoDAO.findByEmail(contacto.getEmail()).isPresent()) {
                logger.info("Se omite " + contacto.getEmail() + ": ya está en la base de datos");
            } else if (contactoDAO.save(contacto).isPresent()) {
                restaurados++;
            }
        }
        logger.info("Contactos restaurados desde el CSV: " + restaurados);

        // Mostrar todos los contactos
        logger.info("Todos los contactos de la base de datos");
        mostrar(contactoDAO.findAll());

        logger.info("APLICACIÓN FINALIZADA");
    }

    /**
     * Devuelve el contacto que ya existe con ese email o, si no existe, lo guarda.
     * Así el guion no falla con el UNIQUE del email al ejecutarlo varias veces.
     */
    private Optional<Contacto> guardarSiNoExiste(Contacto contacto) {
        Optional<Contacto> existente = contactoDAO.findByEmail(contacto.getEmail());
        if (existente.isPresent()) {
            logger.info(contacto.getNombre() + " ya existía con ID " + existente.get().getId() + ": se reutiliza");
            return existente;
        }
        return contactoDAO.save(contacto);
    }

    private static void mostrar(List<Contacto> contactos) {
        contactos.forEach(c -> System.out.println("-> " + c));
    }
}
