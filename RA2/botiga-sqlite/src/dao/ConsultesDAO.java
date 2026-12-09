package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import util.Connexio;

// Consultes amb JOIN per mostrar informes de les comandes.
public class ConsultesDAO {

    // Llista les comandes d'un client amb les seves línies i productes.
    public void comandesDeClient(int clientId) throws SQLException {
        String sql = "SELECT c.id AS comanda, c.data, c.total, cl.nom AS client, "
                + "p.nom AS producte, l.quantitat, l.preuUnitari, "
                + "(l.quantitat * l.preuUnitari) AS subtotal "
                + "FROM Comandes c "
                + "JOIN Clients cl ON cl.id = c.client_id "
                + "JOIN LiniesComanda l ON l.comanda_id = c.id "
                + "JOIN Productes p ON p.id = l.producte_id "
                + "WHERE c.client_id = ? "
                + "ORDER BY c.id, l.id";

        try (Connection conn = Connexio.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, clientId);

            try (ResultSet rs = ps.executeQuery()) {
                int comandaActual = -1;
                boolean hiHaDades = false;

                while (rs.next()) {
                    hiHaDades = true;
                    int comanda = rs.getInt("comanda");

                    // Capçalera cada vegada que canviem de comanda.
                    if (comanda != comandaActual) {
                        comandaActual = comanda;
                        System.out.printf("%nComanda %d - %s - %s - Total final: %.2f €%n",
                                comanda, rs.getString("client"), rs.getString("data"), rs.getDouble("total"));
                    }
                    System.out.printf("   %-15s x%-3d %8.2f € = %8.2f €%n",
                            rs.getString("producte"), rs.getInt("quantitat"),
                            rs.getDouble("preuUnitari"), rs.getDouble("subtotal"));
                }

                if (!hiHaDades) {
                    System.out.println("Aquest client no té cap comanda.");
                }
            }
        }
    }

    // Mostra el total de cada comanda: subtotal de les línies, descompte i total final.
    public void totalsComandes() throws SQLException {
        String sql = "SELECT c.id, cl.nom AS client, c.data, "
                + "SUM(l.quantitat * l.preuUnitari) AS subtotal, c.total "
                + "FROM Comandes c "
                + "JOIN Clients cl ON cl.id = c.client_id "
                + "JOIN LiniesComanda l ON l.comanda_id = c.id "
                + "GROUP BY c.id, cl.nom, c.data, c.total "
                + "ORDER BY c.id";

        try (Connection conn = Connexio.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.printf("%-8s %-12s %-21s %10s %10s %10s%n",
                    "Comanda", "Client", "Data", "Subtotal", "Descompte", "Total");
            boolean hiHaDades = false;

            while (rs.next()) {
                hiHaDades = true;
                double subtotal = rs.getDouble("subtotal");
                double total = rs.getDouble("total");
                System.out.printf("%-8d %-12s %-21s %10.2f %10.2f %10.2f%n",
                        rs.getInt("id"), rs.getString("client"), rs.getString("data"),
                        subtotal, subtotal - total, total);
            }

            if (!hiHaDades) {
                System.out.println("Encara no hi ha cap comanda.");
            }
        }
    }
}
