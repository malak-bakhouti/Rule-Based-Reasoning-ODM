package rete;

import engine.Engine;
import engine.Mode;
import engine.Rule;

import java.util.ArrayList;
import java.util.List;

public class ReteExample {

    public static List<Object> data(int persons) {
        List<Object> facts = new ArrayList<>();
        facts.add(new Fish("Red Mullet"));
        facts.add(new Fish("Tuna"));
        for (int i = 0; i < persons; i++) {
            facts.add(new Person("P" + i, i % 3 == 0 ? "Red Mullet" : "Pizza"));
        }
        return facts;
    }

    public static Network network() {
        AlphaNode redMullet = new AlphaNode(Fish.class, f -> ((Fish) f).name().equals("Red Mullet"));
        AlphaNode likes = new AlphaNode(Person.class, p -> ((Person) p).favouriteMeal().equals("Red Mullet"));
        AlphaNode hates = new AlphaNode(Person.class, p -> !((Person) p).favouriteMeal().equals("Red Mullet"));

        Network network = new Network();
        network.addRule(new JoinNode("LikesRedMullet", redMullet, likes, (f, p) -> true));
        network.addRule(new JoinNode("HatesRedMullet", redMullet, hates, (f, p) -> true));
        return network;
    }

    public static Engine simpleEngine(List<Object> facts) {
        Engine engine = new Engine(Mode.REEVALUATION, false);
        engine.addRule(new Rule("LikesRedMullet", 0, List.of(Fish.class, Person.class),
                m -> m.get(0, Fish.class).name().equals("Red Mullet")
                        && m.get(1, Person.class).favouriteMeal().equals("Red Mullet"),
                m -> {
                }));
        engine.addRule(new Rule("HatesRedMullet", 0, List.of(Fish.class, Person.class),
                m -> m.get(0, Fish.class).name().equals("Red Mullet")
                        && !m.get(1, Person.class).favouriteMeal().equals("Red Mullet"),
                m -> {
                }));
        facts.forEach(engine::insert);
        return engine;
    }

    public static void show() {
        System.out.println("  persons | rules fired | tests without RETE | tests with RETE");
        for (int persons : new int[]{10, 50, 100, 200}) {
            List<Object> facts = data(persons);
            Engine engine = simpleEngine(facts);
            int fired = engine.run(100000);
            Network network = network();
            facts.forEach(network::insert);
            System.out.printf("  %7d | %11d | %18d | %15d%n",
                    persons, fired, engine.getTests(), network.getTests());
        }
    }
}
