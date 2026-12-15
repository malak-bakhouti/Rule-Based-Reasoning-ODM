package engine;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

public class Rule {

    private String name;
    private int priority;
    private List<Class<?>> types;
    private Predicate<Match> condition;
    private Consumer<Match> action;

    public Rule(String name, int priority, List<Class<?>> types,
                Predicate<Match> condition, Consumer<Match> action) {
        this.name = name;
        this.priority = priority;
        this.types = types;
        this.condition = condition;
        this.action = action;
    }

    public String getName() {
        return name;
    }

    public int getPriority() {
        return priority;
    }

    public List<Class<?>> getTypes() {
        return types;
    }

    public boolean test(Match match) {
        return condition.test(match);
    }

    public void execute(Match match) {
        action.accept(match);
    }
}
