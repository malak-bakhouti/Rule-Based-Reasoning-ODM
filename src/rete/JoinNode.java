package rete;

import java.util.function.BiPredicate;

public class JoinNode {

    private String ruleName;
    private AlphaNode left;
    private AlphaNode right;
    private BiPredicate<Object, Object> condition;

    public JoinNode(String ruleName, AlphaNode left, AlphaNode right, BiPredicate<Object, Object> condition) {
        this.ruleName = ruleName;
        this.left = left;
        this.right = right;
        this.condition = condition;
    }

    public String getRuleName() {
        return ruleName;
    }

    public AlphaNode getLeft() {
        return left;
    }

    public AlphaNode getRight() {
        return right;
    }

    public boolean test(Object a, Object b) {
        return condition.test(a, b);
    }
}
