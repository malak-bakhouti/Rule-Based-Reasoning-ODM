package shop;

import engine.Match;
import engine.Rule;
import fraude.Transaction;
import gestioncommandes.Commande;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Predicate;

public class ShopRules {

    public static final String WAREHOUSE = "C";

    private static Rule link(String name, int priority, String status, Predicate<Order> condition,
                             BiConsumer<Match, Order> action) {
        return new Rule(name, priority, List.of(Order.class),
                m -> {
                    Order o = m.get(0, Order.class);
                    return o.getStatus().equals(status) && condition.test(o);
                },
                m -> {
                    Order o = m.get(0, Order.class);
                    action.accept(m, o);
                    m.print(o.getId() + " -> " + o.getStatus());
                });
    }

    public static List<Rule> rules(int priority) {
        return List.of(
                link("ReceiveOrder", priority, "NEW", o -> true,
                        (m, o) -> {
                            m.insert(o.getGreeting());
                            o.decide("WELCOME", "Order", "RECEIVED",
                                    o.getQuantity() + " x " + o.getProduct().getNom());
                        }),
                link("CustomerGreeted", priority, "WELCOME",
                        o -> o.getGreeting().getMoment() != null && o.getGreeting().getText() != null,
                        (m, o) -> {
                            m.insert(o.getTransaction());
                            o.decide("PAYMENT", "Welcome", "GREETED",
                                    o.getGreeting().getMoment() + "! " + o.getGreeting().getText());
                        }),
                link("PaymentAccepted", priority, "PAYMENT",
                        o -> o.getTransaction().getStatut().equals("APPROVED"),
                        (m, o) -> {
                            m.insert(o.createRoute(WAREHOUSE));
                            o.decide("ROUTE", "Payment", "APPROVED", explain(o.getTransaction()));
                        }),
                link("PaymentSuspect", priority, "PAYMENT",
                        o -> o.getTransaction().getStatut().equals("REVIEW"),
                        (m, o) -> o.decide("ON_HOLD", "Payment", "REVIEW", explain(o.getTransaction()))),
                link("RouteFound", priority, "ROUTE",
                        o -> o.getRoute().getStatus().equals("SUCCESS"),
                        (m, o) -> {
                            m.insert(o.createCommande());
                            String path = o.getRoute().getPath();
                            o.decide("STOCK", "Delivery route", "FOUND",
                                    path.isEmpty() ? "pick-up at the warehouse" : path.replace(", ", " → "));
                        }),
                link("RouteMissing", priority, "ROUTE",
                        o -> o.getRoute().getStatus().equals("FAILURE"),
                        (m, o) -> o.decide("UNDELIVERABLE", "Delivery route", "NO PATH",
                                "no path from " + WAREHOUSE + " to " + o.getDestination())),
                link("StockReserved", priority, "STOCK",
                        o -> o.getCommande().getStatut().equals("FULFILLED"),
                        (m, o) -> o.decide("READY", "Stock", "FULFILLED", stock(o.getCommande()))),
                link("StockRefused", priority, "STOCK",
                        o -> o.getCommande().getStatut().equals("BLOCKED"),
                        (m, o) -> o.decide("OUT_OF_STOCK", "Stock", "BLOCKED",
                                o.getQuantity() + " requested, only "
                                        + o.getProduct().getQuantiteDisponible() + " left")));
    }

    private static String stock(Commande c) {
        return c.getQuantiteDemandee() + " reserved, " + c.getProduit().getQuantiteDisponible() + " left";
    }

    private static String explain(Transaction t) {
        List<String> reasons = new ArrayList<>();
        if (t.aCritere("MontantEleve")) {
            reasons.add("high amount +30");
        }
        if (t.aCritere("PaysInhabituel")) {
            reasons.add("unusual country +20");
        }
        if (t.aCritere("TransactionDeNuit")) {
            reasons.add("night +15");
        }
        String detail = reasons.isEmpty() ? "no risk found" : String.join(", ", reasons);
        return "score " + t.getScore() + " : " + detail;
    }
}
