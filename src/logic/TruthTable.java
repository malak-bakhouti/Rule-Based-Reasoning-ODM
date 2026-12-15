package logic;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class TruthTable {

    public static List<Map<String, Boolean>> rows(List<String> names) {
        List<Map<String, Boolean>> rows = new ArrayList<>();
        int size = 1 << names.size();
        for (int i = 0; i < size; i++) {
            Map<String, Boolean> row = new LinkedHashMap<>();
            for (int j = 0; j < names.size(); j++) {
                row.put(names.get(j), (i >> (names.size() - 1 - j) & 1) == 0);
            }
            rows.add(row);
        }
        return rows;
    }

    public static boolean isAlwaysTrue(Formula formula, List<String> names) {
        for (Map<String, Boolean> row : rows(names)) {
            if (!formula.eval(row)) {
                return false;
            }
        }
        return true;
    }

    public static void print(String title, Formula formula, List<String> names) {
        System.out.println("  " + String.join(" | ", names) + " | " + title);
        for (Map<String, Boolean> row : rows(names)) {
            StringBuilder line = new StringBuilder("  ");
            for (boolean value : row.values()) {
                line.append(value ? "T" : "F").append(" | ");
            }
            System.out.println(line.append(formula.eval(row) ? "T" : "F"));
        }
    }
}
