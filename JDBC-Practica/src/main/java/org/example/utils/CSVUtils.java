package org.example.utils;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;
import org.example.modelo.Contacto;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Exporta e importa contactos desde y hacia archivos CSV.
 * Es un bean de Spring (@Component) para poder inyectarlo.
 */
@Component
public class CSVUtils {

    private static final Logger logger = Logger.getLogger(CSVUtils.class.getName());

    // Cabecera del CSV: los nombres deben coincidir al exportar y al importar.
    private static final String[] HEADERS = {"id", "nombre", "email", "telefono"};

    // Formato para escribir: la cabecera se escribe en la primera línea.
    private static final CSVFormat FORMATO_ESCRITURA = CSVFormat.DEFAULT.builder()
            .setHeader(HEADERS)
            .get();

    // Formato para leer: se esperan estas cabeceras y se salta la primera línea.
    private static final CSVFormat FORMATO_LECTURA = CSVFormat.DEFAULT.builder()
            .setHeader(HEADERS)
            .setSkipHeaderRecord(true)
            .get();

    /**
     * Exporta una lista de contactos a un archivo CSV.
     * Los valores null se escriben como celdas vacías.
     */
    public void exportarCSV(List<Contacto> contactos, String filePath) {
        logger.info("Iniciando exportación a CSV en: " + filePath);

        // try-with-resources cierra el writer y el printer aunque haya un error
        try (BufferedWriter writer = Files.newBufferedWriter(Path.of(filePath));
             CSVPrinter csvPrinter = FORMATO_ESCRITURA.print(writer)) {

            for (Contacto contacto : contactos) {
                csvPrinter.printRecord(
                        contacto.getId(),
                        contacto.getNombre(),
                        contacto.getEmail(),
                        contacto.getTelefono());
            }
            logger.info("Exportación completada: se escribieron " + contactos.size() + " contactos.");

        } catch (IOException e) {
            logger.log(Level.SEVERE, "Error al escribir el archivo CSV " + filePath + ": " + e.getMessage(), e);
        }
    }

    /**
     * Importa contactos desde un archivo CSV.
     * No lee el id (lo genera la base de datos) y convierte las celdas vacías en null.
     * Si el archivo no existe o no se puede leer, devuelve una lista vacía.
     */
    public List<Contacto> importarCSV(String filePath) {
        logger.info("Iniciando importación desde CSV: " + filePath);
        List<Contacto> contactos = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(Path.of(filePath));
             CSVParser csvParser = FORMATO_LECTURA.parse(reader)) {

            for (CSVRecord record : csvParser) {
                Contacto contacto = new Contacto();
                contacto.setNombre(vacioANull(record.get("nombre")));
                contacto.setEmail(vacioANull(record.get("email")));
                contacto.setTelefono(vacioANull(record.get("telefono")));
                contactos.add(contacto);
            }
            logger.info("Importación completada: se leyeron " + contactos.size() + " contactos.");

        } catch (NoSuchFileException e) {
            // Files.newBufferedReader lanza NoSuchFileException (no FileNotFoundException)
            logger.severe("No se encontró el archivo CSV: " + filePath);
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Error al leer el archivo CSV " + filePath + ": " + e.getMessage(), e);
        }

        return contactos;
    }

    /** Una celda vacía en el CSV representa un valor null en la base de datos. */
    private static String vacioANull(String valor) {
        return (valor == null || valor.isBlank()) ? null : valor;
    }
}
