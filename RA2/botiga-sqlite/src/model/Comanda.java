package model;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

// Classe POJO que representa una comanda amb les seves línies.
public class Comanda {

    private int id;
    private int clientId;
    private Timestamp data;
    private double total;
    private List<LiniaComanda> linies = new ArrayList<>();

    public Comanda() {}

    public Comanda(int id, int clientId, Timestamp data, double total) {
        this.id = id;
        this.clientId = clientId;
        this.data = data;
        this.total = total;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getClientId() { return clientId; }
    public void setClientId(int clientId) { this.clientId = clientId; }

    public Timestamp getData() { return data; }
    public void setData(Timestamp data) { this.data = data; }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }

    public List<LiniaComanda> getLinies() { return linies; }
    public void setLinies(List<LiniaComanda> linies) { this.linies = linies; }

    public void afegirLinia(LiniaComanda linia) { linies.add(linia); }

    @Override
    public String toString() {
        return String.format("Comanda %d - Client %d - %s - Total: %.2f €", id, clientId, data, total);
    }
}
