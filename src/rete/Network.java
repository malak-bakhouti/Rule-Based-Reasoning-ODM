package rete;

import java.util.ArrayList;
import java.util.List;

public class Network {

    private List<AlphaNode> alphaNodes = new ArrayList<>();
    private List<JoinNode> joinNodes = new ArrayList<>();
    private List<Activation> agenda = new ArrayList<>();
    private long tests = 0;

    public void addRule(JoinNode join) {
        joinNodes.add(join);
        addAlpha(join.getLeft());
        addAlpha(join.getRight());
    }

    private void addAlpha(AlphaNode node) {
        if (!alphaNodes.contains(node)) {
            alphaNodes.add(node);
        }
    }

    public void insert(Object fact) {
        for (AlphaNode alpha : alphaNodes) {
            tests++;
            if (alpha.accepts(fact)) {
                alpha.getMemory().add(fact);
                for (JoinNode join : joinNodes) {
                    propagate(join, alpha, fact);
                }
            }
        }
    }

    private void propagate(JoinNode join, AlphaNode alpha, Object fact) {
        if (join.getLeft() == alpha) {
            for (Object other : join.getRight().getMemory()) {
                check(join, fact, other);
            }
        }
        if (join.getRight() == alpha) {
            for (Object other : join.getLeft().getMemory()) {
                check(join, other, fact);
            }
        }
    }

    private void check(JoinNode join, Object left, Object right) {
        tests++;
        if (join.test(left, right)) {
            agenda.add(new Activation(join.getRuleName(), left, right));
        }
    }

    public void retract(Object fact) {
        for (AlphaNode alpha : alphaNodes) {
            alpha.getMemory().removeIf(f -> f == fact);
        }
        agenda.removeIf(a -> a.left() == fact || a.right() == fact);
    }

    public List<Activation> getAgenda() {
        return agenda;
    }

    public int countAlphaNodes() {
        return alphaNodes.size();
    }

    public long getTests() {
        return tests;
    }
}
