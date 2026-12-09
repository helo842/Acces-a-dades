import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

import dao.ClientDAO;
import dao.ComandaDAO;
import dao.ConsultesDAO;
import dao.DescompteDAO;
import dao.ProducteDAO;
import model.Client;
import model.Comanda;
import model.Descompte;
import model.LiniaComanda;
import model.Producte;
import util.Connexio;

// Classe principal: menú per provar el CRUD, les comandes, els descomptes i les consultes.
public class App {

    private static final Scanner sc = new Scanner(System.in);

    private static final ProducteDAO producteDAO = new ProducteDAO();
    private static final ClientDAO clientDAO = new ClientDAO();
    private static final DescompteDAO descompteDAO = new DescompteDAO();
    private static final ComandaDAO comandaDAO = new ComandaDAO();
    private static final ConsultesDAO consultesDAO = new ConsultesDAO();

    public static void main(String[] args) {
        // Forcem el punt com a separador decimal.
        sc.useLocale(Locale.ROOT);

        // Si botiga.db no existeix o és buida, es creen les taules amb sql/schema.sql.
        try {
            Connexio.inicialitzar();
        } catch (SQLException | IOException e) {
            System.out.println("No s'ha pogut crear la base de dades: " + e.getMessage());
            System.out.println("Executa el programa des de la carpeta botiga-sqlite.");
            return;
        }

        int opcio;
        do {
            System.out.println("\n===== BOTIGA ONLINE =====");
            System.out.println("1. Gestionar Productes");
            System.out.println("2. Gestionar Clients");
            System.out.println("3. Gestionar Descomptes");
            System.out.println("4. Crear Comanda");
            System.out.println("5. Llistar Comandes d'un client");
            System.out.println("6. Totals de totes les comandes");
            System.out.println("7. Reiniciar la base de dades");
            System.out.println("0. Sortir");
            opcio = llegirEnter("Opció: ");

            try {
                switch (opcio) {
                    case 1 -> menuProductes();
                    case 2 -> menuClients();
                    case 3 -> menuDescomptes();
                    case 4 -> crearComanda();
                    case 5 -> consultesDAO.comandesDeClient(llegirEnter("Id del client: "));
                    case 6 -> consultesDAO.totalsComandes();
                    case 7 -> reiniciarBD();
                    case 0 -> System.out.println("Fins aviat!");
                    default -> System.out.println("Opció incorrecta.");
                }
            } catch (SQLException e) {
                mostrarError(e);
            }
        } while (opcio != 0);

        sc.close();
    }

    // ---------------- PRODUCTES ----------------

    private static void menuProductes() throws SQLException {
        System.out.println("\n--- Productes ---");
        System.out.println("1. Afegir  2. Llistar  3. Actualitzar  4. Eliminar  0. Tornar");
        switch (llegirEnter("Opció: ")) {
            case 1 -> {
                Producte p = new Producte(0, llegirText("Nom: "), llegirDecimal("Preu: "), llegirEnter("Estoc: "));
                producteDAO.inserir(p);
                System.out.println("Producte afegit amb id " + p.getId() + ".");
            }
            case 2 -> {
                List<Producte> productes = producteDAO.llistar();
                if (productes.isEmpty()) {
                    System.out.println("No hi ha productes.");
                }
                productes.forEach(System.out::println);
            }
            case 3 -> {
                Producte p = producteDAO.cercarPerId(llegirEnter("Id del producte: "));
                if (p == null) {
                    System.out.println("No existeix aquest producte.");
                    return;
                }
                System.out.println("Actual: " + p);
                p.setNom(llegirText("Nou nom: "));
                p.setPreu(llegirDecimal("Nou preu: "));
                p.setEstoc(llegirEnter("Nou estoc: "));
                producteDAO.actualitzar(p);
                System.out.println("Producte actualitzat.");
            }
            case 4 -> {
                boolean eliminat = producteDAO.eliminar(llegirEnter("Id del producte: "));
                System.out.println(eliminat ? "Producte eliminat." : "No existeix aquest producte.");
            }
            case 0 -> { }
            default -> System.out.println("Opció incorrecta.");
        }
    }

    // ---------------- CLIENTS ----------------

    private static void menuClients() throws SQLException {
        System.out.println("\n--- Clients ---");
        System.out.println("1. Afegir  2. Llistar  3. Actualitzar  4. Eliminar  0. Tornar");
        switch (llegirEnter("Opció: ")) {
            case 1 -> {
                Client c = new Client(0, llegirText("Nom: "), llegirText("Correu: "));
                clientDAO.inserir(c);
                System.out.println("Client afegit amb id " + c.getId() + ".");
            }
            case 2 -> {
                List<Client> clients = clientDAO.llistar();
                if (clients.isEmpty()) {
                    System.out.println("No hi ha clients.");
                }
                clients.forEach(System.out::println);
            }
            case 3 -> {
                Client c = clientDAO.cercarPerId(llegirEnter("Id del client: "));
                if (c == null) {
                    System.out.println("No existeix aquest client.");
                    return;
                }
                System.out.println("Actual: " + c);
                c.setNom(llegirText("Nou nom: "));
                c.setCorreu(llegirText("Nou correu: "));
                clientDAO.actualitzar(c);
                System.out.println("Client actualitzat.");
            }
            case 4 -> {
                boolean eliminat = clientDAO.eliminar(llegirEnter("Id del client: "));
                System.out.println(eliminat ? "Client eliminat." : "No existeix aquest client.");
            }
            case 0 -> { }
            default -> System.out.println("Opció incorrecta.");
        }
    }

    // ---------------- DESCOMPTES ----------------

    private static void menuDescomptes() throws SQLException {
        System.out.println("\n--- Descomptes ---");
        System.out.println("1. Afegir  2. Llistar  3. Actualitzar  4. Eliminar  0. Tornar");
        switch (llegirEnter("Opció: ")) {
            case 1 -> {
                Descompte d = new Descompte(0, llegirEnter("Id del producte: "), llegirTipus(), llegirDecimal("Valor: "));
                descompteDAO.inserir(d);
                System.out.println("Descompte afegit amb id " + d.getId() + ".");
            }
            case 2 -> {
                List<Descompte> descomptes = descompteDAO.llistar();
                if (descomptes.isEmpty()) {
                    System.out.println("No hi ha descomptes.");
                }
                descomptes.forEach(System.out::println);
            }
            case 3 -> {
                Descompte d = descompteDAO.cercarPerId(llegirEnter("Id del descompte: "));
                if (d == null) {
                    System.out.println("No existeix aquest descompte.");
                    return;
                }
                System.out.println("Actual: " + d);
                d.setProducteId(llegirEnter("Nou id de producte: "));
                d.setTipus(llegirTipus());
                d.setValor(llegirDecimal("Nou valor: "));
                descompteDAO.actualitzar(d);
                System.out.println("Descompte actualitzat.");
            }
            case 4 -> {
                boolean eliminat = descompteDAO.eliminar(llegirEnter("Id del descompte: "));
                System.out.println(eliminat ? "Descompte eliminat." : "No existeix aquest descompte.");
            }
            case 0 -> { }
            default -> System.out.println("Opció incorrecta.");
        }
    }

    // ---------------- COMANDES ----------------

    private static void crearComanda() throws SQLException {
        int clientId = llegirEnter("Id del client: ");
        if (clientDAO.cercarPerId(clientId) == null) {
            System.out.println("No existeix aquest client.");
            return;
        }

        System.out.println("Productes disponibles:");
        producteDAO.llistar().forEach(System.out::println);

        List<LiniaComanda> linies = new ArrayList<>();
        while (true) {
            int producteId = llegirEnter("Id del producte (0 per acabar): ");
            if (producteId == 0) {
                break;
            }
            int quantitat = llegirEnter("Quantitat: ");
            linies.add(new LiniaComanda(producteId, quantitat));
        }

        if (linies.isEmpty()) {
            System.out.println("Comanda cancel·lada: no s'ha afegit cap producte.");
            return;
        }

        Comanda comanda = comandaDAO.crearComanda(clientId, linies);
        System.out.printf("Total final de la comanda %d: %.2f €%n", comanda.getId(), comanda.getTotal());
    }

    // ---------------- UTILITATS ----------------

    private static void reiniciarBD() throws SQLException {
        String resposta = llegirText("S'esborraran totes les dades. Continuar? (s/n): ");
        if (!resposta.equalsIgnoreCase("s")) {
            return;
        }
        try {
            Connexio.reiniciar();
            System.out.println("Base de dades reiniciada amb les dades de prova.");
        } catch (IOException e) {
            System.out.println("No s'ha pogut llegir sql/schema.sql: " + e.getMessage());
        }
    }

    private static void mostrarError(SQLException e) {
        System.out.println("Error de base de dades: " + e.getMessage());
        // SQLite fa servir el mateix codi (19, SQLITE_CONSTRAINT) per a totes les restriccions,
        // així que mirem el text del missatge per saber quina ha fallat.
        String missatge = String.valueOf(e.getMessage());
        if (missatge.contains("FOREIGN KEY")) {
            System.out.println("L'id no existeix a la taula relacionada, o el registre està en ús "
                    + "en altres taules (comandes o descomptes).");
        } else if (missatge.contains("UNIQUE")) {
            System.out.println("Ja existeix un registre amb aquest valor únic.");
        } else if (missatge.contains("CHECK")) {
            System.out.println("Algun valor no és vàlid (per exemple, estoc negatiu).");
        }
    }

    private static int llegirEnter(String missatge) {
        while (true) {
            System.out.print(missatge);
            String linia = sc.nextLine().trim();
            try {
                return Integer.parseInt(linia);
            } catch (NumberFormatException e) {
                System.out.println("Has d'introduir un número enter.");
            }
        }
    }

    private static double llegirDecimal(String missatge) {
        while (true) {
            System.out.print(missatge);
            String linia = sc.nextLine().trim().replace(',', '.');
            try {
                return Double.parseDouble(linia);
            } catch (NumberFormatException e) {
                System.out.println("Has d'introduir un número (ex: 19.99).");
            }
        }
    }

    private static String llegirText(String missatge) {
        while (true) {
            System.out.print(missatge);
            String linia = sc.nextLine().trim();
            if (!linia.isEmpty()) {
                return linia;
            }
            System.out.println("El camp no pot estar buit.");
        }
    }

    private static String llegirTipus() {
        while (true) {
            String tipus = llegirText("Tipus (% o €): ");
            if (tipus.equals("%") || tipus.equals("€")) {
                return tipus;
            }
            System.out.println("El tipus ha de ser % o €.");
        }
    }
}
