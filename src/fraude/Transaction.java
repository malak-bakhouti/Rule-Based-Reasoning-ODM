package fraude;

import java.util.HashSet;
import java.util.Set;

public class Transaction {

    private String identifiant;
    private Client client;
    private double montant;
    private String pays;
    private int heure;
    private int score;
    private String statut = "PENDING";
    private boolean plusRisquee;
    private Set<String> criteres = new HashSet<>();

    public Transaction(String identifiant, Client client, double montant, String pays, int heure) {
        this.identifiant = identifiant;
        this.client = client;
        this.montant = montant;
        this.pays = pays;
        this.heure = heure;
    }

    public String getIdentifiant() {
        return identifiant;
    }

    public Client getClient() {
        return client;
    }

    public double getMontant() {
        return montant;
    }

    public String getPays() {
        return pays;
    }

    public int getHeure() {
        return heure;
    }

    public int getScore() {
        return score;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public boolean isPlusRisquee() {
        return plusRisquee;
    }

    public void setPlusRisquee(boolean plusRisquee) {
        this.plusRisquee = plusRisquee;
    }

    public boolean aCritere(String critere) {
        return criteres.contains(critere);
    }

    public void ajouterCritere(String critere, int points) {
        criteres.add(critere);
        score += points;
    }
}
