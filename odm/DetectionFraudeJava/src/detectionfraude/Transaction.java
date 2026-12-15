package detectionfraude;

public class Transaction {

    private String id;
    private Client client;
    private double montant;
    private String pays;
    private int heure;

    private int scoreRisque = 0;
    private String statut = "PENDING";

    private boolean montantApplique = false;
    private boolean paysApplique = false;
    private boolean nuitApplique = false;

    public Transaction() {
    }

    public Transaction(String id, Client client, double montant,
                       String pays, int heure) {
        this.id = id;
        this.client = client;
        this.montant = montant;
        this.pays = pays;
        this.heure = heure;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Client getClient() {
        return client;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public double getMontant() {
        return montant;
    }

    public void setMontant(double montant) {
        this.montant = montant;
    }

    public String getPays() {
        return pays;
    }

    public void setPays(String pays) {
        this.pays = pays;
    }

    public int getHeure() {
        return heure;
    }

    public void setHeure(int heure) {
        this.heure = heure;
    }

    public int getScoreRisque() {
        return scoreRisque;
    }

    public void setScoreRisque(int scoreRisque) {
        this.scoreRisque = scoreRisque;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public boolean isMontantApplique() {
        return montantApplique;
    }

    public void setMontantApplique(boolean montantApplique) {
        this.montantApplique = montantApplique;
    }

    public boolean isPaysApplique() {
        return paysApplique;
    }

    public void setPaysApplique(boolean paysApplique) {
        this.paysApplique = paysApplique;
    }

    public boolean isNuitApplique() {
        return nuitApplique;
    }

    public void setNuitApplique(boolean nuitApplique) {
        this.nuitApplique = nuitApplique;
    }

    public boolean identifiantAvant(Transaction autre) {
        return this.id.compareTo(autre.getId()) < 0;
    }
}