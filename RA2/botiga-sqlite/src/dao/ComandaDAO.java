package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.sql.Statement;
import java.util.List;

import model.Comanda;
import model.LiniaComanda;
import util.Connexio;

// Creació de comandes amb transaccions i aplicació de descomptes amb savepoint.
public class ComandaDAO {

    /*
     * Crea una comanda dins d'una transacció:
     *   1. Comprova l'estoc dels productes.
     *   2. Decrementa l'estoc.
     *   3. Insereix el registre a Comandes.
     *   4. Insereix les línies a LiniesComanda.
     *   5. Calcula el total.
     * Si alguna operació falla es fa rollback() de tot.
     *
     * Després de les línies es crea un savepoint i s'intenten aplicar els
     * descomptes. Si falla, es torna al savepoint i la comanda es desa sense descompte.
     */
    public Comanda crearComanda(int clientId, List<LiniaComanda> linies) throws SQLException {
        if (linies == null || linies.isEmpty()) {
            throw new SQLException("La comanda no té cap línia.");
        }

        try (Connection conn = Connexio.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // 1 i 2. Comprovar i decrementar l'estoc de cada producte.
                for (LiniaComanda linia : linies) {
                    if (linia.getQuantitat() <= 0) {
                        throw new SQLException("La quantitat ha de ser més gran que 0.");
                    }
                    linia.setPreuUnitari(comprovarEstoc(conn, linia));
                    decrementarEstoc(conn, linia);
                }

                // 3. Inserir la comanda (el total es calcula després).
                Comanda comanda = new Comanda();
                comanda.setClientId(clientId);
                comanda.setId(inserirComanda(conn, clientId));

                // 4. Inserir les línies i 5. calcular el total.
                double total = 0;
                for (LiniaComanda linia : linies) {
                    linia.setComandaId(comanda.getId());
                    inserirLinia(conn, linia);
                    comanda.afegirLinia(linia);
                    total += linia.getSubtotal();
                }
                total = arrodonir(total);
                actualitzarTotal(conn, comanda.getId(), total);
                comanda.setTotal(total);
                System.out.printf("Total sense descomptes: %.2f €%n", total);

                // Savepoint després d'afegir les línies.
                Savepoint despresLinies = conn.setSavepoint("DespresLinies");
                try {
                    double totalAmbDescompte = aplicarDescomptes(conn, linies);
                    actualitzarTotal(conn, comanda.getId(), totalAmbDescompte);
                    comanda.setTotal(totalAmbDescompte);
                    System.out.printf("Total amb descomptes: %.2f €%n", totalAmbDescompte);
                } catch (SQLException e) {
                    // Només desfem els descomptes; la comanda i les línies es conserven.
                    conn.rollback(despresLinies);
                    comanda.setTotal(total);
                    System.out.println("No s'han pogut aplicar els descomptes: " + e.getMessage());
                    System.out.println("El tiquet es guarda sense descompte.");
                }

                conn.commit();
                System.out.println("Comanda " + comanda.getId() + " creada correctament.");
                return comanda;
            } catch (SQLException e) {
                // Qualsevol error abans del savepoint desfà tota la comanda.
                conn.rollback();
                throw new SQLException("S'ha fet rollback de la comanda: " + e.getMessage(), e);
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    // Retorna el preu del producte si hi ha prou estoc.
    // SQLite no té SELECT ... FOR UPDATE: bloqueja tot el fitxer quan la transacció escriu,
    // i l'UPDATE amb "estoc >= ?" de decrementarEstoc() evita igualment l'estoc negatiu.
    private double comprovarEstoc(Connection conn, LiniaComanda linia) throws SQLException {
        String sql = "SELECT nom, preu, estoc FROM Productes WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, linia.getProducteId());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("No existeix el producte amb id " + linia.getProducteId() + ".");
                }
                int estoc = rs.getInt("estoc");
                if (estoc < linia.getQuantitat()) {
                    throw new SQLException("Estoc insuficient de " + rs.getString("nom")
                            + " (demanat " + linia.getQuantitat() + ", disponible " + estoc + ").");
                }
                return rs.getDouble("preu");
            }
        }
    }

    private void decrementarEstoc(Connection conn, LiniaComanda linia) throws SQLException {
        // La condició "estoc >= ?" evita que l'estoc quedi negatiu.
        String sql = "UPDATE Productes SET estoc = estoc - ? WHERE id = ? AND estoc >= ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, linia.getQuantitat());
            ps.setInt(2, linia.getProducteId());
            ps.setInt(3, linia.getQuantitat());
            if (ps.executeUpdate() == 0) {
                throw new SQLException("No s'ha pogut decrementar l'estoc del producte " + linia.getProducteId() + ".");
            }
        }
    }

    private int inserirComanda(Connection conn, int clientId) throws SQLException {
        String sql = "INSERT INTO Comandes (client_id) VALUES (?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, clientId);
            ps.executeUpdate();
            try (ResultSet claus = ps.getGeneratedKeys()) {
                if (claus.next()) {
                    return claus.getInt(1);
                }
            }
        }
        throw new SQLException("No s'ha pogut obtenir l'id de la comanda.");
    }

    private void inserirLinia(Connection conn, LiniaComanda linia) throws SQLException {
        String sql = "INSERT INTO LiniesComanda (comanda_id, producte_id, quantitat, preuUnitari) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, linia.getComandaId());
            ps.setInt(2, linia.getProducteId());
            ps.setInt(3, linia.getQuantitat());
            ps.setDouble(4, linia.getPreuUnitari());
            ps.executeUpdate();
            try (ResultSet claus = ps.getGeneratedKeys()) {
                if (claus.next()) {
                    linia.setId(claus.getInt(1));
                }
            }
        }
    }

    private void actualitzarTotal(Connection conn, int comandaId, double total) throws SQLException {
        String sql = "UPDATE Comandes SET total = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, total);
            ps.setInt(2, comandaId);
            ps.executeUpdate();
        }
    }

    /*
     * Calcula el total aplicant els descomptes de cada producte:
     *   - "%": percentatge sobre el preu de la línia.
     *   - "€": import fix que es resta a cada unitat.
     * Si un descompte no és vàlid es llança una SQLException perquè es faci rollback al savepoint.
     */
    private double aplicarDescomptes(Connection conn, List<LiniaComanda> linies) throws SQLException {
        String sql = "SELECT tipus, valor FROM Descomptes WHERE producte_id = ?";
        double total = 0;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (LiniaComanda linia : linies) {
                double preu = linia.getPreuUnitari();
                ps.setInt(1, linia.getProducteId());

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        String tipus = rs.getString("tipus");
                        double valor = rs.getDouble("valor");

                        if ("%".equals(tipus)) {
                            if (valor <= 0 || valor > 100) {
                                throw new SQLException("Percentatge no vàlid (" + valor + "%) al producte " + linia.getProducteId() + ".");
                            }
                            preu -= preu * valor / 100;
                        } else if ("€".equals(tipus)) {
                            if (valor <= 0 || valor > preu) {
                                throw new SQLException("Import no vàlid (" + valor + " €) al producte " + linia.getProducteId() + ".");
                            }
                            preu -= valor;
                        } else {
                            throw new SQLException("Tipus de descompte desconegut: " + tipus);
                        }
                    }
                }
                total += preu * linia.getQuantitat();
            }
        }
        return arrodonir(total);
    }

    private double arrodonir(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }
}
