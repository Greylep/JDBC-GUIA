package org.example.utils;

import org.example.modelo.Contacto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests de CSVUtils: no necesitan Spring ni base de datos.
 */
class CSVUtilsTest {

    private final CSVUtils csv = new CSVUtils();

    @TempDir
    Path carpeta;

    @Test
    void exportarEImportarConservaLosDatosSinElId() throws Exception {
        String archivo = carpeta.resolve("agenda.csv").toString();
        List<Contacto> originales = List.of(
                new Contacto(1, "Pedro Garcia", "pedrito@correo.com", "666666666"),
                new Contacto(2, "López, María \"Mari\"", "mari@correo.com", "777777777"));

        csv.exportarCSV(originales, archivo);
        List<Contacto> importados = csv.importarCSV(archivo);

        assertThat(Files.readAllLines(Path.of(archivo)).get(0)).isEqualTo("id,nombre,email,telefono");
        assertThat(importados).containsExactly(
                new Contacto(null, "Pedro Garcia", "pedrito@correo.com", "666666666"),
                new Contacto(null, "López, María \"Mari\"", "mari@correo.com", "777777777"));
    }

    @Test
    void lasCeldasVaciasSeImportanComoNull() {
        String archivo = carpeta.resolve("agenda.csv").toString();
        csv.exportarCSV(List.of(new Contacto(1, "Sin datos", null, null)), archivo);

        Contacto importado = csv.importarCSV(archivo).get(0);

        assertThat(importado.getEmail()).isNull();
        assertThat(importado.getTelefono()).isNull();
    }

    @Test
    void importarUnArchivoQueNoExisteDevuelveListaVacia() {
        assertThat(csv.importarCSV(carpeta.resolve("no-existe.csv").toString())).isEmpty();
    }
}
