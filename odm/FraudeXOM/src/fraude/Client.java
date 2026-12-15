package fraude;

public class Client {

    private String identifiant;
    private String nom;
    private String paysHabituel;

    public Client(String identifiant, String nom, String paysHabituel) {
        this.identifiant = identifiant;
        this.nom = nom;
        this.paysHabituel = paysHabituel;
    }

    public String getIdentifiant() {
        return identifiant;
    }

    public void setIdentifiant(String identifiant) {
        this.identifiant = identifiant;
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
}
