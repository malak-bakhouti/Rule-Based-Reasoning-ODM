package logic;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static logic.Formula.and;
import static logic.Formula.implies;
import static logic.Formula.not;
import static logic.Formula.var;

public class LogicExample {

    public static final List<String> NAMES = List.of("P", "Q", "R");

    public static Map<String, Formula> schemas() {
        Formula p = var("P");
        Formula q = var("Q");
        Formula r = var("R");
        Map<String, Formula> schemas = new LinkedHashMap<>();
        schemas.put("Modus ponens   : P=>Q, P   so Q", implies(and(implies(p, q), p), q));
        schemas.put("Modus tollens  : P=>Q, !Q  so !P", implies(and(implies(p, q), not(q)), not(p)));
        schemas.put("Syllogism      : P=>Q, Q=>R so P=>R", implies(and(implies(p, q), implies(q, r)), implies(p, r)));
        schemas.put("Common mistake : P=>Q, Q   so P", implies(and(implies(p, q), q), p));
        return schemas;
    }

    public static void show() {
        TruthTable.print("P=>Q", implies(var("P"), var("Q")), List.of("P", "Q"));
        System.out.println();
        schemas().forEach((name, formula) ->
                System.out.println("  " + name + " -> " + (TruthTable.isAlwaysTrue(formula, NAMES) ? "valid" : "not valid")));
    }
}
