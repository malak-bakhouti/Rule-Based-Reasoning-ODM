import engine.Engine;
import engine.Mode;
import family.FamilyExample;
import family.Fils;
import family.PetitFils;
import fraude.FraudeExample;
import fraude.Transaction;
import gestioncommandes.Commande;
import gestioncommandes.CommandesExample;
import gestioncommandes.Produit;
import graphpath.GraphPathExample;
import graphpath.PathGoal;
import greetings.Greeting;
import greetings.GreetingsExample;
import greetings.Person;
import logic.LogicExample;
import logic.TruthTable;
import rete.Network;
import rete.ReteExample;
import shop.Order;
import shop.Shop;
import thermostat.Room;
import thermostat.ThermostatExample;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

public class ExamplesTest {

    private static int checks = 0;

    public static void main(String[] args) {
        family();
        thermostatOscillates();
        thermostatFastpathFiresOnce();
        thermostatStopsAfterTenChanges();
        thermostatHysteresis();
        ordersPart1();
        ordersPart2();
        fraud();
        shopScenario();
        shopPriority();
        shopLinks();
        logic();
        sequential();
        rete();

        path("A", "H", "SUCCESS", "A, B, D, F, H");
        path("C", "D", "FAILURE", "");
        path("B", "G", "SUCCESS", "B, E, G");
        path("H", "A", "FAILURE", "");
        path("A", "A", "SUCCESS", "");

        pathWithCycles("A", "H", "SUCCESS");
        pathWithCycles("C", "D", "SUCCESS");
        pathWithCycles("B", "G", "SUCCESS");
        pathWithCycles("H", "A", "FAILURE");
        pathWithCycles("A", "A", "SUCCESS");

        System.out.println("All tests passed (" + checks + " checks)");
    }

    private static void check(boolean condition) {
        checks++;
        if (!condition) {
            throw new AssertionError("check " + checks + " failed");
        }
    }

    private static void family() {
        Engine engine = FamilyExample.create(false);
        check(engine.run(100) == 5);
        check(engine.getFacts(Fils.class).containsAll(List.of(
                new Fils("Victor", "Marie"), new Fils("Victor", "Gérard"), new Fils("Laurent", "Gérard"))));
        check(Set.copyOf(engine.getFacts(PetitFils.class))
                .equals(Set.of(new PetitFils("Paul", "Marie"), new PetitFils("Paul", "Gérard"))));
    }

    private static void thermostatOscillates() {
        Room room = new Room("Meeting room", 19, 20);
        Engine engine = ThermostatExample.oscillation(room, Mode.REEVALUATION, Integer.MAX_VALUE, false);
        check(engine.run(1000) == 1000);
        check(engine.getFiredNames().subList(0, 3).equals(List.of("StartHeating", "StopHeating", "StartHeating")));
    }

    private static void thermostatFastpathFiresOnce() {
        Room room = new Room("Meeting room", 19, 20);
        check(ThermostatExample.oscillation(room, Mode.FASTPATH, 1000, false).run(1000) == 1);
        check(room.getTemperature() == 21);
    }

    private static void thermostatStopsAfterTenChanges() {
        Room room = new Room("Meeting room", 19, 20);
        check(ThermostatExample.oscillation(room, Mode.REEVALUATION, 10, false).run(1000) == 10);
        check(room.getNumberOfCycles() == 10);
    }

    private static void thermostatHysteresis() {
        Room room = new Room("Meeting room", 20, 20);
        Engine engine = ThermostatExample.hysteresis(room, false);
        double[] measures = {20, 18.5, 19.5, 21, 22.5, 21, 19.5, 18};
        boolean[] expected = {false, true, true, true, false, false, false, true};
        for (int i = 0; i < measures.length; i++) {
            room.setTemperature(measures[i]);
            check(engine.run(100) <= 1);
            check(expected[i] == room.isHeatingOn());
        }
        check(room.getNumberOfCycles() == 3);
    }

    private static void ordersPart1() {
        for (long seed = 0; seed < 200; seed++) {
            List<String> result = new ArrayList<>();
            CommandesExample.prioritaires(CommandesExample.data(seed), result, false).run(100);
            check(result.size() == 3);
            check(Set.copyOf(result).equals(Set.of("O-101", "O-202", "O-301")));
        }
    }

    private static void ordersPart2() {
        for (long seed = 0; seed < 200; seed++) {
            Engine engine = CommandesExample.satisfaction(CommandesExample.data(seed), Mode.REEVALUATION, false);
            check(engine.run(100) == 12);
            Set<String> fulfilled = new TreeSet<>();
            for (Commande c : engine.getFacts(Commande.class)) {
                check(!c.getStatut().equals("PENDING"));
                if (c.getStatut().equals("FULFILLED")) {
                    fulfilled.add(c.getIdentifiant());
                }
            }
            check(Set.of("O-101", "O-103", "O-202", "O-203", "O-302", "O-303", "O-304").equals(fulfilled));
            check(Map.of("Laptop", 2, "Monitor 27", 0, "Headset", 0).equals(stocks(engine)));
        }
    }

    private static Map<String, Integer> stocks(Engine engine) {
        Map<String, Integer> stocks = new TreeMap<>();
        for (Produit p : engine.getFacts(Produit.class)) {
            stocks.put(p.getNom(), p.getQuantiteDisponible());
        }
        return stocks;
    }

    private static void fraud() {
        Map<String, Integer> scores = Map.of("T-101", 30, "T-102", 35, "T-103", 65, "T-201", 0,
                "T-202", 50, "T-203", 35, "T-301", 15, "T-302", 30, "T-303", 35);
        for (long seed = 0; seed < 200; seed++) {
            Engine engine = FraudeExample.create(FraudeExample.data(seed), false);
            engine.run(100);
            Set<String> riskiest = new TreeSet<>();
            for (Transaction t : engine.getFacts(Transaction.class)) {
                check(scores.get(t.getIdentifiant()) == t.getScore());
                check(t.getStatut().equals(t.getScore() >= 50 ? "REVIEW" : "APPROVED"));
                if (t.isPlusRisquee()) {
                    riskiest.add(t.getIdentifiant());
                }
            }
            check(Set.of("T-103", "T-202", "T-303").equals(riskiest));
        }
    }

    private static void path(String start, String destination, String status, String path) {
        PathGoal request = new PathGoal(start, destination, "OPEN", null, null, 0);
        GraphPathExample.create(request, false, false).run(1000);
        check(request.getStatus().equals(status));
        check(request.getPath().equals(path));
    }

    private static void pathWithCycles(String start, String destination, String status) {
        PathGoal request = new PathGoal(start, destination, "OPEN", null, null, 0);
        check(GraphPathExample.create(request, true, false).run(1000) < 1000);
        check(request.getStatus().equals(status));
    }

    private static void shopScenario() {
        Shop shop = new Shop();
        Order ready = shop.addOrder(0, 0, 5, 4, "FR", 14, "H");
        Order suspect = shop.addOrder(0, 0, 6, 5, "US", 2, "H");
        Order noRoute = shop.addOrder(2, 2, 2, 4, "ES", 10, "D");
        Order noStock = shop.addOrder(1, 0, 4, 3, "DE", 20, "G");
        Order young = shop.addOrder(2, 1, 2, 3, "ES", 16, "F");
        shop.process(18, false);

        check(ready.getStatus().equals("READY"));
        check(ready.getRoute().getPath().equals("C, E, G, F, H"));
        check(suspect.getStatus().equals("ON_HOLD"));
        check(suspect.getTransaction().getScore() == 65);
        check(noRoute.getStatus().equals("UNDELIVERABLE"));
        check(noStock.getStatus().equals("OUT_OF_STOCK"));
        check(young.getStatus().equals("READY"));
        check(young.getGreeting().getText().equals("Hey Clara"));
        check(shop.getProducts().get(0).getQuantiteDisponible() == 3);
        check(shop.getProducts().get(1).getQuantiteDisponible() == 8);
        check(shop.getProducts().get(2).getQuantiteDisponible() == 6);
        check(shop.getWarehouse().isHeatingOn());
        shop.process(21, false);
        check(shop.getWarehouse().isHeatingOn());
        shop.process(23, false);
        check(!shop.getWarehouse().isHeatingOn());
    }

    private static void shopPriority() {
        Shop shop = new Shop();
        Order low = shop.addOrder(0, 2, 4, 1, "FR", 14, "H");
        Order high = shop.addOrder(1, 2, 4, 5, "DE", 14, "G");
        shop.process(20, false);
        check(high.getStatus().equals("READY"));
        check(low.getStatus().equals("OUT_OF_STOCK"));
    }

    private static void shopLinks() {
        Shop shop = new Shop();
        Order suspect = shop.addOrder(0, 0, 6, 5, "US", 2, "H");
        Order pickUp = shop.addOrder(1, 2, 1, 5, "DE", 14, "C");
        shop.process(20, false);
        check(suspect.getRoute() == null);
        check(suspect.getCommande() == null);
        check(pickUp.getStatus().equals("READY"));
        check(pickUp.getRoute().getPath().isEmpty());
    }

    private static void logic() {
        List<Boolean> valid = LogicExample.schemas().values().stream()
                .map(f -> TruthTable.isAlwaysTrue(f, LogicExample.NAMES)).toList();
        check(valid.equals(List.of(true, true, true, false)));
    }

    private static void sequential() {
        Engine engine = new Engine(Mode.SEQUENTIAL, false);
        engine.addRules(GreetingsExample.rules(0));
        Greeting adult = new Greeting(new Person("Alice", "Martin", "F", 34), 9);
        Greeting young = new Greeting(new Person("Clara", "Garcia", "F", 17), 20);
        engine.insert(adult);
        engine.insert(young);
        check(engine.run(100) == 4);
        check(engine.getFiredNames().equals(
                List.of("GoodMorning", "GreetingFemale", "GoodEvening", "GreetingYoung")));
        check(adult.getText().equals("Hello Mrs. Martin"));
        check(young.getText().equals("Hey Clara"));
    }

    private static void rete() {
        List<Object> facts = ReteExample.data(30);
        Engine engine = ReteExample.simpleEngine(facts);
        Network network = ReteExample.network();
        facts.forEach(network::insert);
        check(network.countAlphaNodes() == 3);
        check(network.getAgenda().size() == engine.run(1000));
        check(network.getTests() < engine.getTests());
        network.retract(facts.get(0));
        check(network.getAgenda().isEmpty());
        network.insert(facts.get(0));
        check(network.getAgenda().size() == 30);
    }
}
