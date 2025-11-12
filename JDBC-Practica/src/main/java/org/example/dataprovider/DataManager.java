package org.example.dataprovider;

import com.mysql.cj.jdbc.MysqlDataSource;

import javax.sql.DataSource;
import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class DataManager {

    private static DataSource dataSource;

    private DataManager() {}

    /**
     * Método estático público para obtener la instancia del DataSource.
     */
    public static DataSource getDataSource() {
        if (dataSource == null) {
            synchronized (DataManager.class) {
                if (dataSource == null) {
                    // Implementacion de mysql para datasource
                    var ds = new MysqlDataSource();
                    ds.setURL("jdbc:mysql://localhost:3306/agenda_db");
                    ds.setUser("root");
                    ds.setPassword("root");

                    dataSource = ds;
                }
            }
        }
        return dataSource;
    }

    /**
        Lee el archivo data.sql y ejecutamos
        las sentencias SQL para inicializar la base de datos
     */
    public static void inicializarBaseDeDatos() {
        try {
            // 5. Localizar el archivo 'data.sql' en 'resources'
            URL resource = DataManager.class.getClassLoader().getResource("data.sql");
            if (resource == null) {
                System.err.println("No existe el archivo data.sql en resources");
                return;
            }
            Path scriptPath = Paths.get(resource.toURI());

            // Leer todo el contenido del archivo a un String
            String sqlScript = Files.readString(scriptPath);

            // try/catch para la conexión y statement

            try (Connection conn = getDataSource().getConnection();
                 Statement stmt = conn.createStatement()) {

                // Dividimos el script en sentencias individuales (separadas por ';')

                String[] queries = sqlScript.split(";");

                for (String query : queries) {
                        // Ignoramos líneas vacías o comentarios
                    String trimmedQuery = query.trim();
                    if (!trimmedQuery.isEmpty() && !trimmedQuery.startsWith("/*")) {
                        // Añadimos cada sentencia a un lote (batch)
                        stmt.addBatch(trimmedQuery);
                    }
                }

                // Ejecutamos todas las sentencias del lote de una sola vez

                stmt.executeBatch();
                System.out.println("Script ejecutado correctamente, base de datos ready");

            } catch (SQLException e) {
                System.err.println("Error ejecutando script SQL: " + e.getMessage());
            }

        } catch (IOException | URISyntaxException e) {
            System.err.println("Error leyendo archivo data.sql: " + e.getMessage());
        }
    }
}