package org.example.utils;

import org.example.modelo.Contacto;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Component;

import java.io.*; // Usamos las clases de java.io (Reader/Writer)
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Clase de utilidad para manejar la importación y exportación
 * de contactos desde y hacia archivos CSV.
 * Es un bean de Spring (@Component) para poder inyectarlo.
 */
@Component
public class CSVUtils {

    private static final Logger logger = Logger.getLogger(CSVUtils.class.getName());

    // Definimos la cabecera del CSV. Es vital que coincida.
    private static final String[] HEADERS = {"id", "nombre", "email", "telefono"};

    /**
     * Exporta una lista de contactos a un archivo CSV.
     */
    public void exportarCSV(List<Contacto> contactos, String filePath) {
        logger.info("Iniciando exportación a CSV en: " + filePath);

        // Usamos try-with-resources para asegurar que el writer y el printer se cierren
        try (
                // BufferedWriter para escribir en el archivo
                BufferedWriter writer = Files.newBufferedWriter(Paths.get(filePath));

                // CSVPrinter formato estándar
                CSVPrinter csvPrinter = new CSVPrinter(writer, CSVFormat.DEFAULT.withHeader(HEADERS))
        ) {

            // Iteramos sobre la lista de contactos
            for (Contacto contacto : contactos) {
                // Escribimos una fila (record) por cada contacto
                csvPrinter.printRecord(
                        contacto.getId(),
                        contacto.getNombre(),
                        contacto.getEmail(),
                        contacto.getTelefono()
                );
            }

            // flush para asegurar que todos los datos se escriban en el archivo
            csvPrinter.flush();
            logger.info("Exportación a CSV completada exitosamente. Se escribieron " + contactos.size() + " contactos.");

        } catch (IOException e) {
            logger.log(Level.SEVERE, "Error al escribir el archivo CSV: " + e.getMessage(), e);
        }
    }

    /**
     * Importa contactos desde un archivo CSV.
     */
    public List<Contacto> importarCSV(String filePath) {
        logger.info("Iniciando importación desde CSV: " + filePath);
        List<Contacto> contactos = new ArrayList<>();

        // Usamos try-with-resources para el Reader y el Parser
        try (
                Reader reader = Files.newBufferedReader(Paths.get(filePath));

                // Configuramos el CSVParser para que use la primera fila como cabecera
                // y se la salte (withSkipHeaderRecord)
                CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT
                        .withHeader(HEADERS) // Le decimos qué cabeceras esperar
                        .withFirstRecordAsHeader() // Indica que la primera línea es la cabecera
                        .withSkipHeaderRecord(true) // Se salta la cabecera y no la lee como un contacto
                )
        ) {

            // Iteramos sobre cada registro (fila) del CSV
            for (CSVRecord record : csvParser) {
                // Creamos un nuevo contacto por cada fila
                Contacto contacto = new Contacto();

                // Leemos los datos usando el nombre de la cabecera
                // NO leemos el ID, dejaremos que la BBDD lo genere.
                contacto.setNombre(record.get("nombre"));
                contacto.setEmail(record.get("email"));
                contacto.setTelefono(record.get("telefono"));

                contactos.add(contacto);
            }

            logger.info("Importación desde CSV completada. Se leyeron " + contactos.size() + " contactos.");

        } catch (FileNotFoundException e) {
            logger.log(Level.SEVERE, "No se encontró el archivo CSV: " + filePath, e);
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Error al leer el archivo CSV: " + e.getMessage(), e);
        }

        return contactos; // Devolvemos la lista (vacía si falla)
    }
}