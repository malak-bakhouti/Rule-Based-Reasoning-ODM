package graphpath;

import engine.Engine;
import engine.Mode;
import engine.Rule;

import java.util.List;

public class GraphPathExample {

    public static Engine create(PathGoal request, boolean withCycles, boolean trace) {
        Engine engine = new Engine(Mode.REEVALUATION, trace);

        engine.addRule(new Rule("GoalReached", 20, List.of(PathGoal.class),
                m -> {
                    PathGoal goal = m.get(0, PathGoal.class);
                    return goal.getStatus().equals("OPEN") && goal.getStart().equals(goal.getDestination());
                },
                m -> {
                    PathGoal goal = m.get(0, PathGoal.class);
                    goal.setStatus("SUCCESS");
                    m.print(goal.getStart() + " reached");
                }));

        engine.addRule(new Rule("PropagateSuccess", 20, List.of(PathGoal.class),
                m -> {
                    PathGoal child = m.get(0, PathGoal.class);
                    return child.getStatus().equals("SUCCESS") && child.getParentGoal() != null
                            && child.getParentGoal().getStatus().equals("OPEN");
                },
                m -> {
                    PathGoal child = m.get(0, PathGoal.class);
                    PathGoal parent = child.getParentGoal();
                    String rest = child.getPath().isEmpty() ? child.getStart() : child.getPath();
                    parent.setStatus("SUCCESS");
                    parent.setViaNode(child.getStart());
                    parent.setPath(parent.getStart() + ", " + rest);
                    m.print("path from " + parent.getStart() + " : " + parent.getPath());
                }));

        engine.addRule(new Rule("CreateSubGoal", 10, List.of(PathGoal.class, Edge.class),
                m -> {
                    PathGoal goal = m.get(0, PathGoal.class);
                    Edge edge = m.get(1, Edge.class);
                    return request.getStatus().equals("OPEN")
                            && goal.getStatus().equals("OPEN")
                            && edge.getSource().equals(goal.getStart())
                            && m.all(PathGoal.class).stream().noneMatch(
                                    g -> g.getStart().equals(edge.getTarget()));
                },
                m -> {
                    PathGoal goal = m.get(0, PathGoal.class);
                    Edge edge = m.get(1, Edge.class);
                    m.insert(new PathGoal(edge.getTarget(), goal.getDestination(), "OPEN",
                            goal, null, goal.getDepth() + 1));
                    m.print("sub-goal " + edge.getTarget() + " -> " + goal.getDestination());
                }));

        engine.addRule(new Rule("NoPath", 0, List.of(PathGoal.class),
                m -> {
                    PathGoal goal = m.get(0, PathGoal.class);
                    return goal.getParentGoal() == null && goal.getStatus().equals("OPEN");
                },
                m -> {
                    m.get(0, PathGoal.class).setStatus("FAILURE");
                    m.print("no path");
                }));

        String[][] edges = {{"A", "B"}, {"A", "C"}, {"B", "D"}, {"B", "E"}, {"C", "E"},
                {"D", "F"}, {"E", "G"}, {"G", "F"}, {"F", "H"}};
        for (String[] e : edges) {
            engine.insert(new Edge(e[0], e[1]));
        }
        if (withCycles) {
            engine.insert(new Edge("E", "B"));
            engine.insert(new Edge("G", "C"));
        }
        engine.insert(request);
        return engine;
    }
}
