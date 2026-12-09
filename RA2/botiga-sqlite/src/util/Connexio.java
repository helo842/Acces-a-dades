package util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

// Classe que s'encarrega d'obrir la connexió amb la base de dades SQLite.
public class Connexio {

    // La BD és el fitxer botiga.db de la carpeta des d'on s'executa el programa.
    // SQLite no comprova les claus foranes si no s'activa a cada connexió:
    // per això afegim foreign_keys=on a la URL.
    private static final String URL = "jdbc:sqlite:botiga.db?foreign_keys=on";
    private static final Path SCHEMA = Path.of("sql/schema.sql");

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    // Crea les taules i les dades de prova si la BD encara és buida.
    public static void inicialitzar() throws SQLException, IOException {
        try (Connection conn = getConnection()) {
            if (existeixTaula(conn, "Clients")) {
                return;
            }
            System.out.println("Creant la base de dades a partir de " + SCHEMA + "...");
            executarScript(conn);
        }
    }

    // Esborra totes les dades i torna a deixar la BD com al principi.
    public static void reiniciar() throws SQLException, IOException {
        try (Connection conn = getConnection()) {
            executarScript(conn);
        }
    }

    private static void executarScript(Connection conn) throws SQLException, IOException {
        String script = Files.readString(SCHEMA);
        // Desactivem les claus foranes mentre esborrem i creem les taules.
        try (Statement st = conn.createStatement()) {
            st.execute("PRAGMA foreign_keys = OFF");
            // Executem l'script dins d'una transacció: o es crea tot o res.
            conn.setAutoCommit(false);
            try {
                // El driver de SQLite executa totes les sentències separades per ';'.
                st.executeUpdate(script);
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
                st.execute("PRAGMA foreign_keys = ON");
            }
        }
    }

    private static boolean existeixTaula(Connection conn, String nom) throws SQLException {
        DatabaseMetaData meta = conn.getMetaData();
        try (ResultSet rs = meta.getTables(null, null, nom, new String[] {"TABLE"})) {
            return rs.next();
        }
    }
}
