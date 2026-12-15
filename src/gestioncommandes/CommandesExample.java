package gestioncommandes;

import engine.Engine;
import engine.Match;
import engine.Mode;
import engine.Rule;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class CommandesExample {

    public static List<Object> data(long seed) {
        Produit laptop = new Produit("Laptop", 1200, 8);
        Produit monitor = new Produit("Monitor 27", 320, 10);
        Produit headset = new Produit("Headset", 85, 6);

        List<Object> facts = new ArrayList<>(List.of(
                laptop, monitor, headset,
                new Commande("O-101", laptop, 4, 5),
                new Commande("O-102", laptop, 6, 4),
                new Commande("O-103", laptop, 2, 4),
                new Commande("O-104", laptop, 3, 3),
                new Commande("O-201", monitor, 7, 5),
                new Commande("O-202", monitor, 4, 5),
                new Commande("O-203", monitor, 6, 4),
                new Commande("O-204", monitor, 2, 3),
                new Commande("O-301", headset, 8, 5),
                new Commande("O-302", headset, 3, 4),
                new Commande("O-303", headset, 2, 4),
                new Commande("O-304", headset, 1, 2)));
        Collections.shuffle(facts, new Random(seed));
        return facts;
    }

    private static boolean passeAvant(Commande a, Commande b) {
        if (a.getPriorite() != b.getPriorite()) {
            return a.getPriorite() > b.getPriorite();
        }
        if (a.getQuantiteDemandee() != b.getQuantiteDemandee()) {
            return a.getQuantiteDemandee() < b.getQuantiteDemandee();
        }
        return a.identifiantAvant(b);
    }

    private static boolean enAttente(Commande c) {
        return c.getStatut().equals("PENDING");
    }

    private static boolean realisable(Commande c) {
        return c.getQuantiteDemandee() <= c.getProduit().getQuantiteDisponible();
    }

    private static boolean aucuneAvant(Match m, Commande c, boolean seulementRealisables) {
        for (Commande autre : m.all(Commande.class)) {
            if (autre != c && enAttente(autre) && autre.getProduit() == c.getProduit()
                    && (!seulementRealisables || realisable(autre)) && passeAvant(autre, c)) {
                return false;
            }
        }
        return true;
    }

    public static Engine prioritaires(List<Object> facts, List<String> resultat, boolean trace) {
        Engine engine = new Engine(Mode.FASTPATH, trace);
        engine.addRule(new Rule("CommandePrioritaire", 0, List.of(Commande.class),
                m -> enAttente(m.get(0, Commande.class)) && aucuneAvant(m, m.get(0, Commande.class), false),
                m -> {
                    Commande c = m.get(0, Commande.class);
                    resultat.add(c.getIdentifiant());
                    m.print(c.getProduit().getNom() + " : " + c.getIdentifiant());
                }));
        facts.forEach(engine::insert);
        return engine;
    }

    public static List<Rule> rules(int base) {
        Rule satisfaire = new Rule("SatisfaireCommande", base, List.of(Commande.class),
                m -> {
                    Commande c = m.get(0, Commande.class);
                    return enAttente(c) && realisable(c) && aucuneAvant(m, c, true);
                },
                m -> {
                    Commande c = m.get(0, Commande.class);
                    Produit p = c.getProduit();
                    p.setQuantiteDisponible(p.getQuantiteDisponible() - c.getQuantiteDemandee());
                    c.setStatut("FULFILLED");
                    m.print(c.getIdentifiant() + " FULFILLED, stock " + p.getNom() + " = " + p.getQuantiteDisponible());
                });

        Rule bloquer = new Rule("BloquerCommande", base, List.of(Commande.class),
                m -> enAttente(m.get(0, Commande.class)) && !realisable(m.get(0, Commande.class)),
                m -> {
                    Commande c = m.get(0, Commande.class);
                    c.setStatut("BLOCKED");
                    m.print(c.getIdentifiant() + " BLOCKED");
                });

        return List.of(satisfaire, bloquer);
    }

    public static Engine satisfaction(List<Object> facts, Mode mode, boolean trace) {
        Engine engine = new Engine(mode, trace);
        engine.addRules(rules(0));
        facts.forEach(engine::insert);
        return engine;
    }
}
