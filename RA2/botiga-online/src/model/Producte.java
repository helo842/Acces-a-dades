package model;

// Classe POJO que representa un producte de la botiga.
public class Producte {

    private int id;
    private String nom;
    private double preu;
    private int estoc;

    public Producte() {}

    public Producte(int id, String nom, double preu, int estoc) {
        this.id = id;
        this.nom = nom;
        this.preu = preu;
        this.estoc = estoc;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public double getPreu() { return preu; }
    public void setPreu(double preu) { this.preu = preu; }

    public int getEstoc() { return estoc; }
    public void setEstoc(int estoc) { this.estoc = estoc; }

    @Override
    public String toString() {
        return String.format("%d - %s (%.2f €) Estoc: %d", id, nom, preu, estoc);
    }
}
