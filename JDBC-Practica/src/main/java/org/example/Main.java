package org.example;

import org.example.dao.ContactoDAO;
import org.example.dataprovider.DataManager;
import org.example.modelo.Contacto;
import org.example.utils.CSVUtils;

import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

/**
 * Clase principal de la aplicación AgendaContactos.
 */
public class Main {

    // Usamos un logger también en Main para un output limpio
    private static final Logger logger = Logger.getLogger(Main.class.getName());

    public static void main(String[] args) {

        logger.info("INICIANDO APLICACIÓN AGENDA");

        // INICIALIZACIÓN DE COMPONENTES

        // Crear la base de datos y tabla
        // Primero, nos aseguramos de que la BBDD y la tabla existan.
        logger.info("Ejecutando data.sql");
        DataManager.inicializarBaseDeDatos();

        // Obtenemos el DataSource (pool de conexiones)
        DataSource dataSource = DataManager.getDataSource();

        // Creamos las instancias de nuestras clases de servicio,
        // inyectando las dependencias necesarias.
        ContactoDAO contactoDAO = new ContactoDAO(dataSource);
        CSVUtils csvUtils = new CSVUtils();


        // EJECUCIÓN DE HISTORIAS DE USUARIO

        // Añadir un nuevo contacto
        logger.info("Guardando un nuevo contacto Pedro");
        Contacto ana = new Contacto(null, "Pedro Garcia", "pedrito@correo.com", "666666666");
        Optional<Contacto> anaGuardada = contactoDAO.save(ana);


        logger.info("Guardando otro contacto Francisco");
        Contacto luis = new Contacto(null, "Francisco Lopez", "francisko@correo.com", "777777777");
        contactoDAO.save(luis);


        // Ver todos los contactos guardados
        logger.info("Mostrando todos los contactos");
        List<Contacto> todos = contactoDAO.findAll();
        todos.forEach(contacto -> System.out.println("-> " + contacto));



        // Modificar los datos de un contacto)
        logger.info("Actualizando teléfono de Pedro García");
        if (anaGuardada.isPresent()) {
            Contacto pedroUpdated = anaGuardada.get();
            pedroUpdated.setTelefono("666777666");
            contactoDAO.update(pedroUpdated);
            logger.info("Actualizado.");
        } else {
            logger.warning("No se pudo actualizar");
        }


        // Buscar contactos por nombre
        logger.info("Buscando contactos por nombre: Pedro");
        List<Contacto> resultadosBusqueda = contactoDAO.findByNombre("Pedro");
        resultadosBusqueda.forEach(contacto -> System.out.println("-> " + contacto));



        // Eliminar un contacto)
        logger.info("Eliminando a Francisco Lopez");
        contactoDAO.delete(luis);
        logger.info("Contacto eliminado");
        contactoDAO.findAll().forEach(contacto -> System.out.println("-> " + contacto));


        // Volcar todos los contactos a un archivo CSV
        logger.info("Exportando contactos a 'agenda.csv'");
        List<Contacto> contactosActuales = contactoDAO.findAll();
        csvUtils.exportarCSV(contactosActuales, "agenda.csv");


        // Leer contactos desde un archivo CSV
        logger.info("Importando contactos");
        List<Contacto> contactosImportados = csvUtils.importarCSV("agenda.csv");

        // Cargarlos en BD
        logger.info("Guardando contactos importados en la base de datos");
        for (Contacto importado : contactosImportados) {
            // El DAO se encarga de guardarlos (generará nuevos IDs)
            contactoDAO.save(importado);
        }


        // Mostrar todos los contactos
        logger.info("Todos los contactos de la base de datos");
        contactoDAO.findAll().forEach(contacto -> System.out.println("-> " + contacto));

        logger.info("APLICACIÓN FINALIZADA");
    }
}