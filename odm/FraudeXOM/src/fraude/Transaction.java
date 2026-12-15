package fraude;

public class Transaction {

    private String identifiant;
    private Client client;
    private double montant;
    private String pays;
    private int heure;
    private int score;
    private String statut = "PENDING";
    private boolean montantCompte;
    private boolean paysCompte;
    private boolean heureComptee;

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

    public void setIdentifiant(String identifiant) {
        this.identifiant = identifiant;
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

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public boolean isMontantCompte() {
        return montantCompte;
    }

    public void setMontantCompte(boolean montantCompte) {
        this.montantCompte = montantCompte;
    }

    public boolean isPaysCompte() {
        return paysCompte;
    }

    public void setPaysCompte(boolean paysCompte) {
        this.paysCompte = paysCompte;
    }

    public boolean isHeureComptee() {
        return heureComptee;
    }

    public void setHeureComptee(boolean heureComptee) {
        this.heureComptee = heureComptee;
    }

    public boolean identifiantAvant(Transaction autre) {
        return this.identifiant.compareTo(autre.identifiant) < 0;
    }
}
