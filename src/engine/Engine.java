package engine;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Engine {

    private List<Rule> rules = new ArrayList<>();
    private List<Object> workingMemory = new ArrayList<>();
    private List<Activation> fired = new ArrayList<>();
    private List<String> firedNames = new ArrayList<>();
    private List<String> log = new ArrayList<>();
    private long tests = 0;
    private Mode mode;
    private boolean trace;

    public Engine(Mode mode, boolean trace) {
        this.mode = mode;
        this.trace = trace;
    }

    public void addRule(Rule rule) {
        rules.add(rule);
    }

    public void addRules(List<Rule> newRules) {
        rules.addAll(newRules);
    }

    public void insert(Object fact) {
        workingMemory.add(fact);
    }

    public <T> List<T> getFacts(Class<T> type) {
        List<T> result = new ArrayList<>();
        for (Object fact : workingMemory) {
            if (type.isInstance(fact)) {
                result.add(type.cast(fact));
            }
        }
        return result;
    }

    public List<String> getFiredNames() {
        return firedNames;
    }

    public long getTests() {
        return tests;
    }

    public List<String> getLog() {
        return log;
    }

    public void print(String message) {
        log.add("    " + message);
        if (trace) {
            System.out.println("      " + message);
        }
    }

    public int run(int maxCycles) {
        if (mode == Mode.FASTPATH) {
            return runFastpath();
        }
        if (mode == Mode.SEQUENTIAL) {
            return runSequential();
        }
        int cycle = 0;
        while (cycle < maxCycles) {
            List<Activation> eligible = match();
            fired.removeIf(old -> !contains(eligible, old));

            List<Activation> agenda = new ArrayList<>();
            for (Activation activation : eligible) {
                if (!contains(fired, activation)) {
                    agenda.add(activation);
                }
            }
            if (agenda.isEmpty()) {
                break;
            }
            sort(agenda);
            cycle++;
            fire(cycle, agenda.get(0), agenda.size());
            fired.add(agenda.get(0));
        }
        return cycle;
    }

    private int runFastpath() {
        List<Activation> agenda = match();
        sort(agenda);
        int cycle = 0;
        for (Activation activation : agenda) {
            cycle++;
            fire(cycle, activation, agenda.size() - cycle + 1);
        }
        return cycle;
    }

    private int runSequential() {
        List<Object> facts = new ArrayList<>(workingMemory);
        int count = 0;
        for (Object fact : facts) {
            Match match = new Match(this, List.of(fact));
            for (Rule rule : rules) {
                if (rule.getTypes().size() != 1) {
                    throw new IllegalStateException("sequential mode needs rules with one fact");
                }
                if (rule.getTypes().get(0).isInstance(fact)) {
                    tests++;
                    if (rule.test(match)) {
                        count++;
                        fire(count, new Activation(rule, match), 0);
                    }
                }
            }
        }
        return count;
    }

    private void fire(int cycle, Activation activation, int agendaSize) {
        String name = activation.getRule().getName();
        log.add("[" + cycle + "] " + name);
        if (trace) {
            String agenda = mode == Mode.SEQUENTIAL ? "" : " agenda=" + agendaSize;
            System.out.println("  [" + cycle + "]" + agenda + " -> " + name);
        }
        firedNames.add(name);
        activation.fire();
    }

    private List<Activation> match() {
        List<Activation> result = new ArrayList<>();
        for (Rule rule : rules) {
            unify(rule, new ArrayList<>(), result);
        }
        return result;
    }

    private void unify(Rule rule, List<Object> tuple, List<Activation> result) {
        if (tuple.size() == rule.getTypes().size()) {
            Match match = new Match(this, new ArrayList<>(tuple));
            tests++;
            if (rule.test(match)) {
                result.add(new Activation(rule, match));
            }
            return;
        }
        Class<?> type = rule.getTypes().get(tuple.size());
        for (Object fact : workingMemory) {
            if (type.isInstance(fact)) {
                tuple.add(fact);
                unify(rule, tuple, result);
                tuple.remove(tuple.size() - 1);
            }
        }
    }

    private void sort(List<Activation> agenda) {
        agenda.sort(Comparator.comparingInt((Activation a) -> a.getRule().getPriority()).reversed());
    }

    private boolean contains(List<Activation> list, Activation activation) {
        for (Activation other : list) {
            if (other.sameAs(activation)) {
                return true;
            }
        }
        return false;
    }
}
