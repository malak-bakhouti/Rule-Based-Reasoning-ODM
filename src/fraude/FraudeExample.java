package fraude;

import engine.Engine;
import engine.Mode;
import engine.Rule;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.function.Predicate;

public class FraudeExample {

    public static List<Transaction> data(long seed) {
        Client c1 = new Client("C-001", "A. Martin", "FR");
        Client c2 = new Client("C-002", "B. Keller", "DE");
        Client c3 = new Client("C-003", "C. Garcia", "ES");

        List<Transaction> transactions = new ArrayList<>(List.of(
                new Transaction("T-101", c1, 6500, "FR", 14),
                new Transaction("T-102", c1, 800, "US", 23),
                new Transaction("T-103", c1, 7000, "US", 2),
                new Transaction("T-201", c2, 1000, "DE", 10),
                new Transaction("T-202", c2, 5200, "FR", 16),
                new Transaction("T-203", c2, 400, "FR", 22),
                new Transaction("T-301", c3, 4800, "ES", 5),
                new Transaction("T-302", c3, 6000, "ES", 11),
                new Transaction("T-303", c3, 3500, "IT", 0)));
        Collections.shuffle(transactions, new Random(seed));
        return transactions;
    }

    private static Rule critere(String nom, int priorite, int points, Predicate<Transaction> condition) {
        return new Rule(nom, priorite, List.of(Transaction.class),
                m -> {
                    Transaction t = m.get(0, Transaction.class);
                    return !t.aCritere(nom) && condition.test(t);
                },
                m -> {
                    Transaction t = m.get(0, Transaction.class);
                    t.ajouterCritere(nom, points);
                    m.print(t.getIdentifiant() + " +" + points + " = " + t.getScore());
                });
    }

    private static Rule statut(String nom, int priorite, String statut, Predicate<Transaction> condition) {
        return new Rule(nom, priorite, List.of(Transaction.class),
                m -> {
                    Transaction t = m.get(0, Transaction.class);
                    return t.getStatut().equals("PENDING") && condition.test(t);
                },
                m -> {
                    Transaction t = m.get(0, Transaction.class);
                    t.setStatut(statut);
                    m.print(t.getIdentifiant() + " " + statut);
                });
    }

    private static boolean plusRisquee(Transaction a, Transaction b) {
        if (a.getScore() != b.getScore()) {
            return a.getScore() > b.getScore();
        }
        if (a.getMontant() != b.getMontant()) {
            return a.getMontant() > b.getMontant();
        }
        return a.getIdentifiant().compareTo(b.getIdentifiant()) < 0;
    }

    public static List<Rule> rules(int base) {
        return List.of(
                critere("MontantEleve", base + 20, 30, t -> t.getMontant() >= 5000),
                critere("PaysInhabituel", base + 20, 20, t -> !t.getPays().equals(t.getClient().paysHabituel())),
                critere("TransactionDeNuit", base + 20, 15, t -> t.getHeure() >= 22 || t.getHeure() < 6),
                statut("Approuver", base + 10, "APPROVED", t -> t.getScore() < 50),
                statut("Verifier", base + 10, "REVIEW", t -> t.getScore() >= 50));
    }

    public static Engine create(List<Transaction> transactions, boolean trace) {
        Engine engine = new Engine(Mode.REEVALUATION, trace);
        engine.addRules(rules(0));

        engine.addRule(new Rule("PlusRisqueeParClient", 0, List.of(Transaction.class),
                m -> {
                    Transaction t = m.get(0, Transaction.class);
                    return !t.isPlusRisquee() && m.all(Transaction.class).stream().noneMatch(
                            autre -> autre.getClient() == t.getClient() && plusRisquee(autre, t));
                },
                m -> {
                    Transaction t = m.get(0, Transaction.class);
                    t.setPlusRisquee(true);
                    m.print(t.getClient().identifiant() + " : " + t.getIdentifiant() + " (" + t.getScore() + ")");
                }));

        transactions.forEach(engine::insert);
        return engine;
    }
}
