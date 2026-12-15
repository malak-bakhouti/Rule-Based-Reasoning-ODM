package gestioncommandes;

public class Produit {

    private String nom;
    private double prixUnitaire;
    private int quantiteDisponible;

    public Produit() {
    }

    public Produit(String nom, double prixUnitaire, int quantiteDisponible) {
        this.nom = nom;
        this.prixUnitaire = prixUnitaire;
        this.quantiteDisponible = quantiteDisponible;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public double getPrixUnitaire() {
        return prixUnitaire;
    }

    public void setPrixUnitaire(double prixUnitaire) {
        this.prixUnitaire = prixUnitaire;
    }

    public int getQuantiteDisponible() {
        return quantiteDisponible;
    }

    public void setQuantiteDisponible(int quantiteDisponible) {
        this.quantiteDisponible = quantiteDisponible;
    }
}