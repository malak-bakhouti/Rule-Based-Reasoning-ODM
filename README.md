# Rule-Based Reasoning with IBM ODM 🧠

A customer orders five laptops. Is the payment suspicious? Can we deliver? Is there enough stock? This project answers with **business rules written in IBM Operational Decision Manager (ODM)**, and a small Java engine shows how such rules are executed step by step.

![Decisions made by the rules](images/decisions.png)

## Academic context

| | |
|---|---|
| **Program** | Master MIAGE IA2 – Applied Artificial Intelligence, Université Côte d'Azur (double degree delivered at EMSI Rabat) |
| **Module** | Raisonnement automatique (Automated Reasoning) |
| **Professor** | Fadi SANDAKLY (IBM) |
| **Period** | 2 – 7 November 2026 |
| **Author** | Malak Bakhouti |

## The decision service: `BoutiqueRules`

The main ODM project connects the exercises of the course into one online shop.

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

| Ruleflow task | Artifact | Execution mode |
|---|---|---|
| `welcome` | Action rules | Sequential |
| `risk` | Action rules: high amount +30, unusual country +20, night +15 | Fastpath |
| `payment` | **Decision table**: score → risk level and status | Fastpath |
| `route` | Action rules and **technical rules (IRL)** | RetePlus |
| `noroute` | Action rule | Fastpath |
| `stock` | Action rules: priority, then smallest quantity | RetePlus |
| `warehouse` | Action rules: hysteresis 19 °C / 22 °C | RetePlus |

### Demo in Rule Designer

| Ruleflow | Decision table |
|---|---|
| <img src="images/odm-ruleflow.png" alt="Ruleflow of the shop" width="360"> | <img src="images/odm-decision-table.png" alt="Payment decision table" width="520"> |

Result of the five example orders, one line per order: greeting, risk score, route and final status.

![Console output in Rule Designer](images/odm-console.png)

### Decision model

The dependencies between decisions, in the spirit of DMN:

```mermaid
flowchart BT
    A[/Payment: amount, country, hour/] --> R[Risk score]
    R --> P[Payment decision]
    G[/Road graph/] --> D[Delivery route]
    P --> D
    S[/Stock, priority, quantity/] --> K[Stock allocation]
    D --> K
    K --> F[Order status]
```

## Course notions and where to find them

| Notion | ODM | Java |
|---|---|---|
| Action rules, BOM, vocabulary | every project in [`odm/`](odm) | |
| Ruleflow, Decision Operation, Run Configuration | `main.rfl`, `deployment/`, `*.launch` | |
| Variable set | `Greetings`, `GraphPathRules`, `DetectionFraudeRules` | |
| Decision table | `BoutiqueRules/rules/payment` | |
| Technical rules (IRL) | `GraphPathRules`, `BoutiqueRules/rules/route` | |
| Forward chaining, working memory, agenda | execution of the rules | `src/engine` |
| Backward chaining with a forward engine | `GraphPathRules` | `src/graphpath` |
| RetePlus, Fastpath, Sequential | `BoutiqueRules` ruleflow | `src/engine/Mode.java` |
| RETE network | | `src/rete` |
| Deduction on facts (family exercise) | | `src/family` |
| Truth tables, modus ponens, modus tollens, syllogism | | `src/logic` |

## ODM projects

| Project | Exercise |
|---|---|
| `Greetings` | Greetings 1: variables and ruleflow |
| `GreetingsRules` + `GreetingsJava` | Greetings 2: `Person` class and BOM |
| `ThermostatRules` + `ThermostatXOM` | Thermostat with hysteresis |
| `ThermostatLoopRules` | Thermostat loop, limit of 10 changes and alert |
| `GestionCommandesRules` + `GestionCommandesJava` | Orders: priority and stock |
| `DetectionFraudeRules` + `DetectionFraudeJava` | Fraud: score, status, riskiest transaction per client |
| `GraphPathRules` + `GraphPathXOM` | Path in a graph, with 5 run configurations |
| `BoutiqueRules` + `BoutiqueXOM` | All the exercises connected |

To run them in Rule Designer:

1. *File → Import → Existing Projects into Workspace*, select the `odm/` folder and import all the projects.
2. *Run → Run Configurations → Decision Operation*, choose a configuration and click *Run*.

## The Java version

The same scenario runs without ODM. It requires JDK 21 only.

```bash
javac -encoding UTF-8 -d bin $(find src test -name "*.java")
java -cp bin Main
```

Then open http://localhost:8080, click **Load example**, then **Run the rules**.

```bash
java -cp bin ExamplesTest
java -cp bin Main rete
```

The first command runs the tests. The second one runs a single example: `family`, `thermostat`, `orders`, `fraud`, `path`, `logic`, `modes` or `rete` (`all` for everything).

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

Three execution modes are available:

- `REEVALUATION`: the agenda is recomputed after each rule, the behaviour RETE Plus gives in ODM.
- `FASTPATH`: the agenda is built once at the start and never re-evaluated.
- `SEQUENTIAL`: no agenda, every rule is tested on each fact in turn.

## Why re-evaluation matters

Same rules, same facts, only the mode changes:

| | `REEVALUATION` | `FASTPATH` |
|---|---|---|
| Thermostat (19 °C, target 20 °C) | infinite loop 21 → 19 → 21 … | 1 rule fired, stops at 21 °C |
| Orders, part 2 | 7 fulfilled, 5 blocked | 3 fulfilled, 1 blocked, 8 never processed |

Re-evaluation causes the thermostat loop, but the orders problem cannot be solved without it.

## Why RETE matters

With the "Red Mullet" rules of the course, number of condition tests for the same activations:

| Persons | Without RETE | With RETE |
|---|---|---|
| 10 | 440 | 46 |
| 50 | 10,200 | 206 |
| 100 | 40,400 | 406 |
| 200 | 160,800 | 806 |

The simple engine tests every combination again at each cycle. The RETE network keeps partial results in memory and only tests the new fact.

## Limitations

- The shop orders are fixed in `BoutiqueRules/rules/functions/InsertObjects.fct`. The web page uses the Java engine, not ODM.
- The Java engine is educational. The `rete` package handles rules with two facts and is separate from the main engine.
- Thresholds, customers and prices are fictional. The shop scenario and the web page are additions to the course exercises.
- The fraud exercise gives no transaction times, so the hours were chosen to match the expected scores.

## Repository structure

```text
├── odm/        # IBM ODM projects
├── src/        # Java engine, shop and course notions
├── web/        # web page
├── test/       # tests
├── images/
├── LICENSE
└── README.md
```

## Tech stack

IBM ODM Rule Designer · BAL / IRL · Java 21 · HTML / CSS / JavaScript

## License

MIT, see [LICENSE](LICENSE).
