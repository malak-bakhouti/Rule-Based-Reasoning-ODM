package greetings;

import engine.Rule;

import java.util.List;
import java.util.function.Function;
import java.util.function.IntPredicate;
import java.util.function.Predicate;

public class GreetingsExample {

    private static Rule moment(String name, int priority, String text, IntPredicate condition) {
        return new Rule(name, priority, List.of(Greeting.class),
                m -> {
                    Greeting g = m.get(0, Greeting.class);
                    return g.getMoment() == null && condition.test(g.getHour());
                },
                m -> m.get(0, Greeting.class).setMoment(text));
    }

    private static Rule greet(String name, int priority, Predicate<Person> condition,
                              Function<Person, String> text) {
        return new Rule(name, priority, List.of(Greeting.class),
                m -> {
                    Greeting g = m.get(0, Greeting.class);
                    return g.getText() == null && condition.test(g.getPerson());
                },
                m -> {
                    Greeting g = m.get(0, Greeting.class);
                    g.setText(text.apply(g.getPerson()));
                    m.print(g.getText());
                });
    }

    public static List<Rule> rules(int base) {
        return List.of(
                moment("GoodMorning", base, "Good morning", h -> h < 12),
                moment("GoodAfternoon", base, "Good afternoon", h -> h >= 12 && h < 18),
                moment("GoodEvening", base, "Good evening", h -> h >= 18),
                greet("GreetingMale", base, p -> p.getGender().equals("M") && p.getAge() >= 18,
                        p -> "Hello Mr. " + p.getLastName()),
                greet("GreetingFemale", base, p -> p.getGender().equals("F") && p.getAge() >= 18,
                        p -> "Hello Mrs. " + p.getLastName()),
                greet("GreetingYoung", base, p -> p.getAge() < 18,
                        p -> "Hey " + p.getFirstName()));
    }
}
