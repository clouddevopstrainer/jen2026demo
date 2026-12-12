package com.cloudrise;
import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.io.IOException;
import java.util.Objects;
public class BankApp {
    public static void main(String[] args) throws IOException {
        var bank = new BankService();
        long balance = bank.withdraw(bank.deposit(100000, 25000), 5000);
        String page;
        try (var in = Objects.requireNonNull(BankApp.class.getResourceAsStream("/index.html"))) {
            page = new String(in.readAllBytes(), StandardCharsets.UTF_8).replace("BALANCE_VALUE", String.format("%,d", balance));
        }
        var server = HttpServer.create(new InetSocketAddress("0.0.0.0",8081), 0);
        server.createContext("/", exchange -> {
            byte[] data = page.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
            exchange.sendResponseHeaders(200, data.length);
            try (var out = exchange.getResponseBody()) { out.write(data); }
        });
        server.start();
    }
}
