package logic;

import java.util.Map;

public interface Formula {

    boolean eval(Map<String, Boolean> values);

    static Formula var(String name) {
        return values -> values.get(name);
    }

    static Formula not(Formula a) {
        return values -> !a.eval(values);
    }

    static Formula and(Formula a, Formula b) {
        return values -> a.eval(values) && b.eval(values);
    }

    static Formula or(Formula a, Formula b) {
        return values -> a.eval(values) || b.eval(values);
    }

    static Formula implies(Formula a, Formula b) {
        return values -> !a.eval(values) || b.eval(values);
    }
}
