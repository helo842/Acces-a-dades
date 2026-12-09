package model;

// Classe POJO que representa un descompte associat a un producte.
// El tipus pot ser "%" (percentatge) o "€" (import fix per unitat).
public class Descompte {

    private int id;
    private int producteId;
    private String tipus;
    private double valor;

    public Descompte() {}

    public Descompte(int id, int producteId, String tipus, double valor) {
        this.id = id;
        this.producteId = producteId;
        this.tipus = tipus;
        this.valor = valor;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getProducteId() { return producteId; }
    public void setProducteId(int producteId) { this.producteId = producteId; }

    public String getTipus() { return tipus; }
    public void setTipus(String tipus) { this.tipus = tipus; }

    public double getValor() { return valor; }
    public void setValor(double valor) { this.valor = valor; }

    @Override
    public String toString() {
        return String.format("%d - Producte %d: %.2f %s", id, producteId, valor, tipus);
    }
}
