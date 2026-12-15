package gestioncommandes;

public class Commande {

    private String identifiant;
    private Produit produit;
    private int quantiteDemandee;
    private int priorite;
    private String statut = "PENDING";

    public Commande() {
    }

    public Commande(String identifiant, Produit produit,
                    int quantiteDemandee, int priorite) {
        this.identifiant = identifiant;
        this.produit = produit;
        this.quantiteDemandee = quantiteDemandee;
        this.priorite = priorite;
    }

    public String getIdentifiant() {
        return identifiant;
    }

    public void setIdentifiant(String identifiant) {
        this.identifiant = identifiant;
    }

    public Produit getProduit() {
        return produit;
    }

    public void setProduit(Produit produit) {
        this.produit = produit;
    }

    public int getQuantiteDemandee() {
        return quantiteDemandee;
    }

    public void setQuantiteDemandee(int quantiteDemandee) {
        this.quantiteDemandee = quantiteDemandee;
    }

    public int getPriorite() {
        return priorite;
    }

    public void setPriorite(int priorite) {
        this.priorite = priorite;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public boolean identifiantAvant(Commande autre) {
        return this.identifiant.compareTo(autre.identifiant) < 0;
    }
}