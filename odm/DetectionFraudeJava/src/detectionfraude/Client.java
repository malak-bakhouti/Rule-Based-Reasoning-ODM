package detectionfraude;

public class Client {
    private String id;
    private String nom;
    private String paysHabituel;
    private Transaction transactionPlusRisquee;

    public Client() {
    }

    public Client(String id, String nom, String paysHabituel) {
        this.id = id;
        this.nom = nom;
        this.paysHabituel = paysHabituel;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPaysHabituel() {
        return paysHabituel;
    }

    public void setPaysHabituel(String paysHabituel) {
        this.paysHabituel = paysHabituel;
    }

    public Transaction getTransactionPlusRisquee() {
        return transactionPlusRisquee;
    }

    public void setTransactionPlusRisquee(Transaction transactionPlusRisquee) {
        this.transactionPlusRisquee = transactionPlusRisquee;
    }
}