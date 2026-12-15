package engine;

import java.util.List;

public class Match {

    private Engine engine;
    private List<Object> facts;

    public Match(Engine engine, List<Object> facts) {
        this.engine = engine;
        this.facts = facts;
    }

    public <T> T get(int index, Class<T> type) {
        return type.cast(facts.get(index));
    }

    public <T> List<T> all(Class<T> type) {
        return engine.getFacts(type);
    }

    public void insert(Object fact) {
        engine.insert(fact);
    }

    public void print(String message) {
        engine.print(message);
    }

    public List<Object> getFacts() {
        return facts;
    }
}
