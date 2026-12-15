package thermostat;

import engine.Engine;
import engine.Mode;
import engine.Rule;

import java.util.List;

public class ThermostatExample {

    public static Engine oscillation(Room room, Mode mode, int maxChanges, boolean trace) {
        Engine engine = new Engine(mode, trace);

        engine.addRule(new Rule("StartHeating", 0, List.of(Room.class),
                m -> {
                    Room r = m.get(0, Room.class);
                    return r.getTemperature() < r.getTargetTemperature() && r.getNumberOfCycles() < maxChanges;
                },
                m -> {
                    Room r = m.get(0, Room.class);
                    r.setHeatingOn(true);
                    r.setTemperature(r.getTargetTemperature() + 1);
                    r.setNumberOfCycles(r.getNumberOfCycles() + 1);
                    m.print("Heating " + r.getName() + " -> " + r.getTemperature());
                }));

        engine.addRule(new Rule("StopHeating", 0, List.of(Room.class),
                m -> {
                    Room r = m.get(0, Room.class);
                    return r.getTemperature() > r.getTargetTemperature() && r.getNumberOfCycles() < maxChanges;
                },
                m -> {
                    Room r = m.get(0, Room.class);
                    r.setHeatingOn(false);
                    r.setTemperature(r.getTargetTemperature() - 1);
                    r.setNumberOfCycles(r.getNumberOfCycles() + 1);
                    m.print("Stopping heating in " + r.getName() + " -> " + r.getTemperature());
                }));

        engine.insert(room);
        return engine;
    }

    public static List<Rule> rules(int base) {
        Rule start = new Rule("StartHeating", base, List.of(Room.class),
                m -> m.get(0, Room.class).getTemperature() < 19 && !m.get(0, Room.class).isHeatingOn(),
                m -> {
                    Room r = m.get(0, Room.class);
                    r.setHeatingOn(true);
                    r.setNumberOfCycles(r.getNumberOfCycles() + 1);
                    m.print("Heating " + r.getName());
                });

        Rule stop = new Rule("StopHeating", base, List.of(Room.class),
                m -> m.get(0, Room.class).getTemperature() > 22 && m.get(0, Room.class).isHeatingOn(),
                m -> {
                    Room r = m.get(0, Room.class);
                    r.setHeatingOn(false);
                    r.setNumberOfCycles(r.getNumberOfCycles() + 1);
                    m.print("Stopping heating in " + r.getName());
                });

        return List.of(start, stop);
    }

    public static Engine hysteresis(Room room, boolean trace) {
        Engine engine = new Engine(Mode.REEVALUATION, trace);
        engine.addRules(rules(0));
        engine.insert(room);
        return engine;
    }
}
