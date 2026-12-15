package web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import engine.Engine;
import gestioncommandes.Produit;
import shop.Order;
import shop.Shop;
import shop.Step;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Server {

    private static Shop shop = new Shop();

    public static void start(int port) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress("localhost", port), 0);
        server.createContext("/", Server::page);
        server.createContext("/api/process", Server::process);
        server.createContext("/api/reset", Server::reset);
        server.createContext("/api/state", Server::state);
        server.start();
        System.out.println("Server running on http://localhost:" + port);
    }

    private static void page(HttpExchange exchange) throws IOException {
        if (!exchange.getRequestURI().getPath().equals("/")) {
            send(exchange, 404, "text/plain", "Not found");
            return;
        }
        send(exchange, 200, "text/html", Files.readString(Path.of("web/index.html")));
    }

    private static void reset(HttpExchange exchange) throws IOException {
        shop = new Shop();
        state(exchange);
    }

    private static void state(HttpExchange exchange) throws IOException {
        send(exchange, 200, "application/json", "{" + warehouse() + ",\"stock\":" + stock() + "}");
    }

    private static void process(HttpExchange exchange) throws IOException {
        try {
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            String[] lines = body.strip().split("\n");
            double temperature = Double.parseDouble(lines[0]);
            if (lines.length > 11) {
                throw new IllegalArgumentException("10 orders maximum");
            }
            List<String[]> requests = new ArrayList<>();
            for (int i = 1; i < lines.length; i++) {
                requests.add(lines[i].split(","));
            }
            send(exchange, 200, "application/json", run(temperature, requests));
        } catch (RuntimeException e) {
            shop.cancelWaiting();
            send(exchange, 400, "application/json", "{\"error\":" + text("Invalid request") + "}");
        }
    }

    private static String run(double temperature, List<String[]> requests) {
        List<Order> orders = new ArrayList<>();
        for (String[] r : requests) {
            orders.add(shop.addOrder(Integer.parseInt(r[0]), Integer.parseInt(r[1]), Integer.parseInt(r[2]),
                    Integer.parseInt(r[3]), r[4], Integer.parseInt(r[5]), r[6]));
        }
        Engine engine = shop.process(temperature, false);

        List<String> items = new ArrayList<>();
        for (Order order : orders) {
            List<String> steps = new ArrayList<>();
            for (Step s : order.getSteps()) {
                steps.add("{\"name\":" + text(s.name()) + ",\"decision\":" + text(s.decision())
                        + ",\"reason\":" + text(s.reason()) + "}");
            }
            items.add("{\"id\":" + text(order.getId())
                    + ",\"customer\":" + text(order.getCustomer().client().nom())
                    + ",\"product\":" + text(order.getQuantity() + " x " + order.getProduct().getNom())
                    + ",\"status\":" + text(order.getStatus())
                    + ",\"steps\":[" + String.join(",", steps) + "]}");
        }
        List<String> log = engine.getLog().stream().map(Server::text).toList();
        return "{\"orders\":[" + String.join(",", items) + "]"
                + "," + warehouse()
                + ",\"stock\":" + stock()
                + ",\"log\":[" + String.join(",", log) + "]}";
    }

    private static String warehouse() {
        return "\"heating\":" + shop.getWarehouse().isHeatingOn()
                + ",\"temperature\":" + shop.getWarehouse().getTemperature();
    }

    private static String stock() {
        List<String> items = new ArrayList<>();
        for (Produit p : shop.getProducts()) {
            items.add("{\"name\":" + text(p.getNom()) + ",\"quantity\":" + p.getQuantiteDisponible() + "}");
        }
        return "[" + String.join(",", items) + "]";
    }

    private static String text(String value) {
        return "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }

    private static void send(HttpExchange exchange, int code, String type, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", type + "; charset=utf-8");
        exchange.sendResponseHeaders(code, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }
}
