package rete;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public class AlphaNode {

    private Class<?> type;
    private Predicate<Object> condition;
    private List<Object> memory = new ArrayList<>();

    public AlphaNode(Class<?> type, Predicate<Object> condition) {
        this.type = type;
        this.condition = condition;
    }

    public boolean accepts(Object fact) {
        return type.isInstance(fact) && condition.test(fact);
    }

    public List<Object> getMemory() {
        return memory;
    }
}
