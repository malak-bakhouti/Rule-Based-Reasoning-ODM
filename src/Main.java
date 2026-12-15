import engine.Engine;
import engine.Mode;
import family.FamilyExample;
import fraude.FraudeExample;
import gestioncommandes.CommandesExample;
import graphpath.GraphPathExample;
import graphpath.PathGoal;
import greetings.Greeting;
import greetings.GreetingsExample;
import greetings.Person;
import logic.LogicExample;
import rete.ReteExample;
import thermostat.Room;
import thermostat.ThermostatExample;
import web.Server;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) throws IOException {
        if (args.length == 0) {
            Server.start(8080);
            return;
        }
        String example = args[0];
        boolean all = example.equals("all");

        if (all || example.equals("family")) {
            family();
        }
        if (all || example.equals("thermostat")) {
            thermostat();
        }
        if (all || example.equals("orders")) {
            orders();
        }
        if (all || example.equals("fraud")) {
            fraud();
        }
        if (all || example.equals("path")) {
            path();
        }
        if (all || example.equals("logic")) {
            title("Propositional logic");
            LogicExample.show();
        }
        if (all || example.equals("modes")) {
            modes();
        }
        if (all || example.equals("rete")) {
            title("RETE");
            ReteExample.show();
        }
    }

    private static void title(String text) {
        System.out.println();
        System.out.println("=== " + text + " ===");
    }

    private static void family() {
        title("Family");
        FamilyExample.create(true).run(100);
    }

    private static void thermostat() {
        title("Thermostat - oscillation (stopped by the engine after 6 cycles)");
        ThermostatExample.oscillation(new Room("Meeting room", 19, 20), Mode.REEVALUATION, 1000, true).run(6);

        title("Thermostat - same rules in Fastpath");
        ThermostatExample.oscillation(new Room("Meeting room", 19, 20), Mode.FASTPATH, 1000, true).run(6);

        title("Thermostat - correction A (10 changes)");
        ThermostatExample.oscillation(new Room("Meeting room", 19, 20), Mode.REEVALUATION, 10, true).run(100);

        title("Thermostat - corrections B and C (measures + hysteresis)");
        Room room = new Room("Meeting room", 20, 20);
        Engine engine = ThermostatExample.hysteresis(room, true);
        double[] measures = {20, 18.5, 19.5, 21, 22.5, 21, 19.5, 18};
        for (double measure : measures) {
            room.setTemperature(measure);
            System.out.println("  measure " + measure);
            engine.run(100);
        }
    }

    private static void orders() {
        title("Orders - part 1");
        CommandesExample.prioritaires(CommandesExample.data(1), new ArrayList<>(), true).run(100);

        title("Orders - part 2");
        CommandesExample.satisfaction(CommandesExample.data(1), Mode.REEVALUATION, true).run(100);

        title("Orders - part 2 in Fastpath");
        CommandesExample.satisfaction(CommandesExample.data(1), Mode.FASTPATH, true).run(100);
    }

    private static void fraud() {
        title("Fraud detection");
        FraudeExample.create(FraudeExample.data(1), true).run(100);
    }

    private static void modes() {
        for (Mode mode : List.of(Mode.FASTPATH, Mode.SEQUENTIAL)) {
            title("Greetings in " + mode);
            Engine engine = new Engine(mode, true);
            engine.addRules(GreetingsExample.rules(0));
            engine.insert(new Greeting(new Person("Alice", "Martin", "F", 34), 9));
            engine.insert(new Greeting(new Person("Clara", "Garcia", "F", 17), 20));
            engine.run(100);
        }
    }

    private static void path() {
        List<String[]> requests = List.of(
                new String[]{"A", "H"}, new String[]{"C", "D"}, new String[]{"B", "G"},
                new String[]{"H", "A"}, new String[]{"A", "A"});
        for (String[] r : requests) {
            title("Path " + r[0] + " -> " + r[1]);
            PathGoal request = new PathGoal(r[0], r[1], "OPEN", null, null, 0);
            GraphPathExample.create(request, false, true).run(100);
            System.out.println("  result " + request.getStatus() + " [" + request.getPath() + "]");
        }
    }
}
