# Rule-Based Reasoning with IBM ODM and Java 🧠

A customer orders five laptops. Is the payment suspicious? Can we deliver? Is there enough stock? This project answers with business rules only, and explains every decision.

The project connects the exercises of my Automated Reasoning course into one scenario: an online shop where the rules of each exercise trigger the next ones, inside a single **working memory**.

![Decisions made by the rules](images/decisions.png)

## Academic context

| | |
|---|---|
| **Program** | Master MIAGE IA2 – Applied Artificial Intelligence, Université Côte d'Azur (double degree delivered at EMSI Rabat) |
| **Module** | Raisonnement automatique (Automated Reasoning) |
| **Professor** | Fadi SANDAKLY (IBM) |
| **Period** | 2 – 7 November 2026 |
| **Author** | Malak Bakhouti |

## How the rules are connected

```mermaid
flowchart LR
    O([Order]) --> W[Welcome<br/><i>Greetings</i>]
    W --> P{Payment<br/><i>Fraud detection</i>}
    P -->|REVIEW| H([On hold])
    P -->|APPROVED| R{Delivery route<br/><i>Path in a graph</i>}
    R -->|no path| U([Undeliverable])
    R -->|path found| S{Stock<br/><i>Order management</i>}
    S -->|BLOCKED| X([Out of stock])
    S -->|FULFILLED| OK([Ready])
    T[Warehouse heating<br/><i>Thermostat</i>] -.runs in parallel.- S
```

| Step | Course exercise | Decision |
|---|---|---|
| Welcome | Greetings | Greeting based on gender, age and time of day |
| Payment | Fraud detection | Risk score: high amount +30, unusual country +20, night +15. Review from 50 |
| Delivery route | Path in a graph | Path from the warehouse (node C), found with sub-goals |
| Stock | Order management | Highest priority first, then smallest quantity, no partial delivery |
| Warehouse | Thermostat | Heating on below 19 °C, off above 22 °C |

There is no method that calls the steps one after the other. Small linking rules in [`ShopRules.java`](src/shop/ShopRules.java) insert a new fact when a decision is made, for example `PaymentAccepted` inserts a path goal, and this fact activates the rules of the next exercise.

The route is checked before the stock, so that nothing is reserved for an address we cannot reach.

## How to run

Requires JDK 21 only, no dependency. Run the commands from the root of the repository.

```bash
javac -encoding UTF-8 -d bin $(find src test -name "*.java")
java -cp bin Main
```

Then open http://localhost:8080, click **Load example**, then **Run the rules**. The five example orders show every possible outcome, and the reasoning trace lists each fired rule.

```bash
java -cp bin ExamplesTest
java -cp bin Main all
```

The first command runs the tests. The second one prints the course exercises in the console (`family`, `thermostat`, `orders`, `fraud` and `path` can also be run alone).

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

## Why re-evaluation matters

Same rules, same facts, only the mode changes:

| | `REEVALUATION` | `FASTPATH` |
|---|---|---|
| Thermostat (19 °C, target 20 °C) | infinite loop 21 → 19 → 21 … | 1 rule fired, stops at 21 °C |
| Orders, part 2 | 7 fulfilled, 5 blocked | 3 fulfilled, 1 blocked, 8 never processed |

Re-evaluation causes the thermostat loop, but the orders problem cannot be solved without it.

## Course exercises behind the project

| Exercise | ODM project | Java engine |
|---|---|---|
| Greetings 1: variables and ruleflow | `Greetings` | |
| Greetings 2: `Person` class, BOM and verbalization, time of day | `GreetingsPersonRules` + `GreetingsXOM` | |
| Family deduction (course exercise) | | `family` |
| Thermostat: oscillation, limit of 10 changes, alert, several rooms | `ThermostatLoopRules` + `ThermostatXOM` | `thermostat` |
| Thermostat: hysteresis and external measures | `ThermostatRules` + `ThermostatXOM` | `thermostat` |
| Order management: priority, then stock | `GestionCommandesRules` + `GestionCommandesJava` | `gestioncommandes` |
| Fraud detection: score, decision, riskiest transaction per client | `FraudeRules` + `FraudeXOM` | `fraude` |
| Path in a graph: backward chaining | `GraphPathRules` + `GraphPathXOM` | `graphpath` |

## Opening the ODM projects

In Rule Designer: *File → Import → Existing Projects into Workspace*, then select the `odm/` folder. Import all the projects together, since each rule project needs its Java model in the same workspace. Then create a Run Configuration of type *Decision Operation*.

- `GreetingsPersonRules` needs two input values, for example `new greetings.Person("Sara", "Alami", "F", 22)` and an hour from 0 to 23.
- `GraphPathRules` searches a path from A to H. To test another request, change the two letters in `rules/functions/InsertObjects.fct`.

## Limitations

- The engine is educational: it tests every combination of facts at each cycle. It does not implement the RETE network, which avoids this repeated work.
- Thresholds, customers and prices are fictional. The shop scenario, the links between exercises and the web page are additions to the course exercises.
- The fraud exercise gives no transaction times, so the hours used in the exercise data were chosen to match the expected scores.
- The connected scenario runs with the Java engine. In ODM, each exercise is a separate project.
- `GreetingsPersonRules`, `ThermostatLoopRules`, `FraudeRules` and `GraphPathRules` were prepared outside Rule Designer and still have to be validated in it.

## Repository structure

```text
├── src/
│   ├── engine/       # inference engine
│   ├── shop/         # online shop: facts and linking rules
│   ├── web/          # small HTTP server
│   ├── greetings/  fraude/  graphpath/  gestioncommandes/  thermostat/  family/
│   └── Main.java
├── web/index.html    # web page
├── odm/              # IBM ODM projects of the course
├── test/ExamplesTest.java
├── images/
├── LICENSE
└── README.md
```

## Tech stack

Java 21 · IBM ODM Rule Designer · BAL / IRL · HTML / CSS / JavaScript

## License

MIT, see [LICENSE](LICENSE).
