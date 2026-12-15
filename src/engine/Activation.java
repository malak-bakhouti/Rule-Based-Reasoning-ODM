package engine;

import java.util.List;

public class Activation {

    private Rule rule;
    private Match match;

    public Activation(Rule rule, Match match) {
        this.rule = rule;
        this.match = match;
    }

    public Rule getRule() {
        return rule;
    }

    public void fire() {
        rule.execute(match);
    }

    public boolean sameAs(Activation other) {
        if (rule != other.rule) {
            return false;
        }
        List<Object> a = match.getFacts();
        List<Object> b = other.match.getFacts();
        for (int i = 0; i < a.size(); i++) {
            if (a.get(i) != b.get(i)) {
                return false;
            }
        }
        return true;
    }
}
