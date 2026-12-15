# Rule-Based Reasoning: IBM ODM & a Mini Inference Engine 🧠

How does a rule engine *think*? This project approaches the question from both sides: business rules written in **IBM Operational Decision Manager (ODM)**, and a small **forward-chaining inference engine written from scratch in Java** that makes every reasoning cycle visible in the console.

## Academic context

| | |
|---|---|
| **Program** | Master MIAGE IA2 – Applied Artificial Intelligence, Université Côte d'Azur (double degree delivered at EMSI Rabat) |
| **Module** | Raisonnement automatique (Automated Reasoning) |
| **Professor** | Fadi SANDAKLY (IBM) |
| **Period** | 2 – 7 November 2026 |
| **Author** | Malak Bakhouti |

## What is inside

| Part | Content | Needs ODM? |
|---|---|---|
| [`odm/`](odm) | Three decision services built in Rule Designer: greetings, thermostat, order management | Yes |
| [`src/`](src) | Mini inference engine + five problems from the module solved with it | No, only a JDK |
| [`test/`](test) | Checks against the results expected in the exercises | No |

## The inference cycle

The engine follows the cycle studied in class:

```mermaid
flowchart LR
    WM[(Working Memory<br/>facts)] --> U[Unify variables<br/>with facts]
    U --> E[Evaluate<br/>conditions]
    E --> A[Fill and sort<br/>the agenda]
    A --> F[Fire the<br/>first rule]
    F -->|facts changed| WM
    A -->|agenda empty| S([Stop])
```

Two execution modes are available:

- `REEVALUATION`: the agenda is recomputed after each rule, the behaviour RETE Plus gives in ODM.
- `FASTPATH`: the agenda is built once at the start and never re-evaluated.

## Problems solved

| Problem | Reasoning idea | Result |
|---|---|---|
| **Family** | Deduce new facts from 3 rules and 4 facts | 5 facts deduced |
| **Thermostat** | Two correct rules that loop forever together | Loop reproduced, then fixed in 3 ways |
| **Orders** | Priority and stock, with no sorting in Java | 7 orders fulfilled, 5 blocked |
| **Fraud detection** | Progressive risk score, then decision | 2 transactions sent to review |
| **Path in a graph** | Backward chaining simulated with a forward engine | 5 requests out of 5, cycles supported |

### Why re-evaluation matters

Same rules, same facts, only the mode changes:

| | `REEVALUATION` | `FASTPATH` |
|---|---|---|
| Thermostat (19 °C, target 20 °C) | infinite loop 21 → 19 → 21 … | 1 rule fired, stops at 21 °C |
| Orders, part 2 | 7 fulfilled, 5 blocked | 3 fulfilled, 1 blocked, 8 never processed |

Re-evaluation causes the thermostat loop, but the orders problem cannot be solved without it.

### Backward chaining with a forward engine

To find a path from A to H, the rules create sub-goals (`B -> H`, `C -> H`, …) until one is reached, then success goes back up to the initial request:

```text
  [7] agenda=2 -> CreateSubGoal
      sub-goal H -> H
  [8] agenda=2 -> GoalReached
      H reached
  [9] agenda=2 -> PropagateSuccess
      path from F : F, H
  ...
  [12] agenda=2 -> PropagateSuccess
      path from A : A, B, D, F, H
  result SUCCESS [A, B, D, F, H]
```

A node never gets two sub-goals, so the execution also ends when the graph contains cycles.

## An ODM rule and its Java version

Rule written in ODM (BAL, thermostat project):

```text
definitions
    set 'the room' to a room;
if
    the temperature of 'the room' is less than 19
    and it is not true that 'the room' is heating on
then
    print "Heating " + the name of 'the room';
    make it true that 'the room' is heating on;
    set the number of cycles of 'the room' to the number of cycles of 'the room' + 1;
```

Same rule in the mini engine:

```java
engine.addRule(new Rule("StartHeating", 0, List.of(Room.class),
        m -> m.get(0, Room.class).getTemperature() < 19 && !m.get(0, Room.class).isHeatingOn(),
        m -> {
            Room r = m.get(0, Room.class);
            r.setHeatingOn(true);
            r.setNumberOfCycles(r.getNumberOfCycles() + 1);
            m.print("Heating " + r.getName());
        }));
```

## How to run

Requires JDK 21 only, no dependency.

```bash
javac -encoding UTF-8 -d bin $(find src test -name "*.java")

java -cp bin Main
java -cp bin Main path
java -cp bin ExamplesTest
```

Available examples: `family`, `thermostat`, `orders`, `fraud`, `path` (all of them by default).

The tests replay the orders and fraud problems with 200 different insertion orders, since the result must not depend on it.

### Opening the ODM projects

In Rule Designer: *File → Import → Existing Projects into Workspace*, then select the `odm/` folder. Each rule project needs its Java model (`ThermostatXOM`, `GestionCommandesJava`) in the same workspace.

## Limitations

- The mini engine is educational: it tests every combination of facts at each cycle. It does not implement the RETE network, which avoids this repeated work.
- The fraud and graph problems are solved with the Java engine only, not in ODM.
- The fraud exercise gives no transaction times. The hours in the data were chosen to match the expected scores.
- The ODM thermostat project contains the final version of the rules (hysteresis). The original loop is reproduced in the Java engine.

## Repository structure

```text
├── odm/
│   ├── Greetings/               # rule project with variables
│   ├── ThermostatXOM/           # Java model
│   ├── ThermostatRules/         # rules, BOM, ruleflow
│   ├── GestionCommandesJava/    # Java model
│   └── GestionCommandesRules/   # rules, BOM, ruleflow
├── src/
│   ├── engine/                  # the inference engine
│   ├── family/  thermostat/  gestioncommandes/  fraude/  graphpath/
│   └── Main.java
├── test/ExamplesTest.java
├── LICENSE
└── README.md
```

## Tech stack

Java 21 · IBM ODM Rule Designer · BAL / IRL · Forward chaining

## License

MIT, see [LICENSE](LICENSE).
