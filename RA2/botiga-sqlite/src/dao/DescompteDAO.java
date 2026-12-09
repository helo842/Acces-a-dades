package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import model.Descompte;
import util.Connexio;

// CRUD de la taula Descomptes.
public class DescompteDAO {

    public void inserir(Descompte d) throws SQLException {
        String sql = "INSERT INTO Descomptes (producte_id, tipus, valor) VALUES (?, ?, ?)";
        try (Connection conn = Connexio.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, d.getProducteId());
            ps.setString(2, d.getTipus());
            ps.setDouble(3, d.getValor());
            ps.executeUpdate();

            try (ResultSet claus = ps.getGeneratedKeys()) {
                if (claus.next()) {
                    d.setId(claus.getInt(1));
                }
            }
        }
    }

    public List<Descompte> llistar() throws SQLException {
        String sql = "SELECT id, producte_id, tipus, valor FROM Descomptes ORDER BY id";
        List<Descompte> descomptes = new ArrayList<>();
        try (Connection conn = Connexio.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                descomptes.add(crearDescompte(rs));
            }
        }
        return descomptes;
    }

    public Descompte cercarPerId(int id) throws SQLException {
        String sql = "SELECT id, producte_id, tipus, valor FROM Descomptes WHERE id = ?";
        try (Connection conn = Connexio.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? crearDescompte(rs) : null;
            }
        }
    }

    public boolean actualitzar(Descompte d) throws SQLException {
        String sql = "UPDATE Descomptes SET producte_id = ?, tipus = ?, valor = ? WHERE id = ?";
        try (Connection conn = Connexio.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, d.getProducteId());
            ps.setString(2, d.getTipus());
            ps.setDouble(3, d.getValor());
            ps.setInt(4, d.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM Descomptes WHERE id = ?";
        try (Connection conn = Connexio.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Descompte crearDescompte(ResultSet rs) throws SQLException {
        return new Descompte(rs.getInt("id"), rs.getInt("producte_id"), rs.getString("tipus"), rs.getDouble("valor"));
    }
}
