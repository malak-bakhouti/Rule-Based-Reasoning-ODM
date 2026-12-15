package family;

import engine.Engine;
import engine.Mode;
import engine.Rule;

import java.util.List;

public class FamilyExample {

    public static Engine create(boolean trace) {
        Engine engine = new Engine(Mode.REEVALUATION, trace);

        engine.addRule(new Rule("R1-PetitFils", 0, List.of(Fils.class, Fils.class),
                m -> {
                    Fils xy = m.get(0, Fils.class);
                    Fils yz = m.get(1, Fils.class);
                    return xy.parent().equals(yz.enfant())
                            && !m.all(PetitFils.class).contains(new PetitFils(xy.enfant(), yz.parent()));
                },
                m -> {
                    PetitFils fait = new PetitFils(m.get(0, Fils.class).enfant(), m.get(1, Fils.class).parent());
                    m.insert(fait);
                    m.print("+ " + fait);
                }));

        engine.addRule(new Rule("R2-FilsParFrere", 0, List.of(Frere.class, Fils.class),
                m -> {
                    Frere xy = m.get(0, Frere.class);
                    Fils yz = m.get(1, Fils.class);
                    return xy.b().equals(yz.enfant())
                            && !m.all(Fils.class).contains(new Fils(xy.a(), yz.parent()));
                },
                m -> {
                    Fils fait = new Fils(m.get(0, Frere.class).a(), m.get(1, Fils.class).parent());
                    m.insert(fait);
                    m.print("+ " + fait);
                }));

        engine.addRule(new Rule("R3-FilsParEpouse", 0, List.of(Fils.class, Epouse.class),
                m -> {
                    Fils xy = m.get(0, Fils.class);
                    Epouse yz = m.get(1, Epouse.class);
                    return xy.parent().equals(yz.femme())
                            && !m.all(Fils.class).contains(new Fils(xy.enfant(), yz.mari()));
                },
                m -> {
                    Fils fait = new Fils(m.get(0, Fils.class).enfant(), m.get(1, Epouse.class).mari());
                    m.insert(fait);
                    m.print("+ " + fait);
                }));

        engine.insert(new Fils("Paul", "Victor"));
        engine.insert(new Frere("Victor", "Laurent"));
        engine.insert(new Fils("Laurent", "Marie"));
        engine.insert(new Epouse("Marie", "Gérard"));
        return engine;
    }
}
