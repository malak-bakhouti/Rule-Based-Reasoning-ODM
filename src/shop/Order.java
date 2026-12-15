package shop;

import fraude.Transaction;
import gestioncommandes.Commande;
import gestioncommandes.Produit;
import graphpath.PathGoal;
import greetings.Greeting;

import java.util.ArrayList;
import java.util.List;

public class Order {

    private String id;
    private Customer customer;
    private Produit product;
    private int quantity;
    private int priority;
    private String destination;
    private Greeting greeting;
    private Transaction transaction;
    private PathGoal route;
    private Commande commande;
    private String status = "NEW";
    private List<Step> steps = new ArrayList<>();

    public Order(String id, Customer customer, Produit product, int quantity, int priority,
                 String country, int hour, String destination) {
        this.id = id;
        this.customer = customer;
        this.product = product;
        this.quantity = quantity;
        this.priority = priority;
        this.destination = destination;
        this.greeting = new Greeting(customer.person(), hour);
        this.transaction = new Transaction(id, customer.client(),
                product.getPrixUnitaire() * quantity, country, hour);
    }

    public String getId() {
        return id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Produit getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public Greeting getGreeting() {
        return greeting;
    }

    public Transaction getTransaction() {
        return transaction;
    }

    public PathGoal getRoute() {
        return route;
    }

    public PathGoal createRoute(String warehouse) {
        route = new PathGoal(warehouse, destination, "OPEN", null, null, 0);
        return route;
    }

    public Commande getCommande() {
        return commande;
    }

    public Commande createCommande() {
        commande = new Commande(id, product, quantity, priority);
        return commande;
    }

    public String getDestination() {
        return destination;
    }

    public String getStatus() {
        return status;
    }

    public List<Step> getSteps() {
        return steps;
    }

    public void decide(String newStatus, String step, String decision, String reason) {
        status = newStatus;
        steps.add(new Step(step, decision, reason));
    }
}
