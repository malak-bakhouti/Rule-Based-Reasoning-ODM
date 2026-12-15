package shop;

import engine.Engine;
import engine.Mode;
import fraude.Client;
import fraude.FraudeExample;
import gestioncommandes.CommandesExample;
import gestioncommandes.Produit;
import graphpath.GraphPathExample;
import greetings.GreetingsExample;
import greetings.Person;
import thermostat.Room;
import thermostat.ThermostatExample;

import java.util.ArrayList;
import java.util.List;

public class Shop {

    private List<Customer> customers = List.of(
            new Customer(new Client("C-001", "A. Martin", "FR"), new Person("Alice", "Martin", "F", 34)),
            new Customer(new Client("C-002", "B. Keller", "DE"), new Person("Bruno", "Keller", "M", 45)),
            new Customer(new Client("C-003", "C. Garcia", "ES"), new Person("Clara", "Garcia", "F", 17)));

    private List<Produit> products = List.of(
            new Produit("Laptop", 1200, 8),
            new Produit("Monitor 27", 320, 10),
            new Produit("Headset", 85, 6));

    private Room warehouse = new Room("Warehouse", 20, 20);
    private List<Order> waiting = new ArrayList<>();
    private int nextId = 1;

    public List<Customer> getCustomers() {
        return customers;
    }

    public List<Produit> getProducts() {
        return products;
    }

    public Room getWarehouse() {
        return warehouse;
    }

    public Order addOrder(int customer, int product, int quantity, int priority,
                          String country, int hour, String destination) {
        if (quantity < 1 || quantity > 100 || priority < 1 || priority > 5 || hour < 0 || hour > 23
                || !country.matches("[A-Z]{2}") || !destination.matches("[A-H]")) {
            throw new IllegalArgumentException("invalid order");
        }
        Order order = new Order(String.format("S-%03d", nextId), customers.get(customer),
                products.get(product), quantity, priority, country, hour, destination);
        nextId++;
        waiting.add(order);
        return order;
    }

    public void cancelWaiting() {
        waiting.clear();
    }

    public Engine process(double temperature, boolean trace) {
        warehouse.setTemperature(temperature);

        Engine engine = new Engine(Mode.REEVALUATION, trace);
        engine.addRules(GreetingsExample.rules(100));
        engine.addRules(ShopRules.rules(100));
        engine.addRules(ThermostatExample.rules(100));
        engine.addRules(FraudeExample.rules(70));
        engine.addRules(GraphPathExample.rules(40));
        engine.addRules(CommandesExample.rules(0));

        products.forEach(engine::insert);
        GraphPathExample.edges().forEach(engine::insert);
        engine.insert(warehouse);
        waiting.forEach(engine::insert);
        waiting.clear();

        engine.run(5000);
        return engine;
    }
}
