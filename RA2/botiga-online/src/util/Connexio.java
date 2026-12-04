package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// Classe que s'encarrega d'obrir la connexió amb la base de dades MySQL.
public class Connexio {

    // Les dades es poden canviar amb variables d'entorn per no deixar
    // la contrasenya escrita al codi. Si no existeixen, s'usen aquests valors.
    private static final String URL = valor("BOTIGA_URL", "jdbc:mysql://localhost:3306/botiga");
    private static final String USER = valor("BOTIGA_USER", "usuari");
    private static final String PASSWORD = valor("BOTIGA_PASSWORD", "contrasenya");

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    private static String valor(String variable, String perDefecte) {
        String v = System.getenv(variable);
        return (v == null || v.isBlank()) ? perDefecte : v;
    }
}
