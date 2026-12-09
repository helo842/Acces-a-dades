package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import model.Producte;
import util.Connexio;

// CRUD de la taula Productes.
public class ProducteDAO {

    public void inserir(Producte p) throws SQLException {
        String sql = "INSERT INTO Productes (nom, preu, estoc) VALUES (?, ?, ?)";
        try (Connection conn = Connexio.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getNom());
            ps.setDouble(2, p.getPreu());
            ps.setInt(3, p.getEstoc());
            ps.executeUpdate();

            // Recuperem l'id que ha generat l'AUTO_INCREMENT.
            try (ResultSet claus = ps.getGeneratedKeys()) {
                if (claus.next()) {
                    p.setId(claus.getInt(1));
                }
            }
        }
    }

    public List<Producte> llistar() throws SQLException {
        String sql = "SELECT id, nom, preu, estoc FROM Productes ORDER BY id";
        List<Producte> productes = new ArrayList<>();
        try (Connection conn = Connexio.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                productes.add(crearProducte(rs));
            }
        }
        return productes;
    }

    // Retorna el producte o null si no existeix.
    public Producte cercarPerId(int id) throws SQLException {
        String sql = "SELECT id, nom, preu, estoc FROM Productes WHERE id = ?";
        try (Connection conn = Connexio.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? crearProducte(rs) : null;
            }
        }
    }

    // Retorna true si s'ha actualitzat alguna fila.
    public boolean actualitzar(Producte p) throws SQLException {
        String sql = "UPDATE Productes SET nom = ?, preu = ?, estoc = ? WHERE id = ?";
        try (Connection conn = Connexio.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNom());
            ps.setDouble(2, p.getPreu());
            ps.setInt(3, p.getEstoc());
            ps.setInt(4, p.getId());
            return ps.executeUpdate() > 0;
        }
    }

    // Retorna true si s'ha eliminat el producte.
    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM Productes WHERE id = ?";
        try (Connection conn = Connexio.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Producte crearProducte(ResultSet rs) throws SQLException {
        return new Producte(rs.getInt("id"), rs.getString("nom"), rs.getDouble("preu"), rs.getInt("estoc"));
    }
}
