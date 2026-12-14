package com.example.restaurant;

import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Bean;
import org.springframework.context.event.EventListener;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * RESTAURANT SERVICE - owned by the Restaurant team.
 * Owns the menu data (in-memory map here; use its own database in production).
 * Publishes a MenuPriceChanged event whenever a price changes.
 */
@SpringBootApplication
public class RestaurantApp {
    public static void main(String[] args) {
        SpringApplication.run(RestaurantApp.class, args);
    }

    public static final String EXCHANGE = "menu.events";

    @Bean TopicExchange menuExchange() { return new TopicExchange(EXCHANGE, true, false); }
    @Bean MessageConverter jsonConverter() { return new Jackson2JsonMessageConverter(); }
}

/** Event contract (copied, not shared as a library, so teams stay decoupled). */
record MenuPriceChanged(String item, double price, long version) {}

@RestController
class MenuController {
    private final Map<String, Double> menuPrices = new ConcurrentHashMap<>(Map.of("pizza", 120.0, "burger", 90.0));
    private final AtomicLong version = new AtomicLong();
    private final RabbitTemplate rabbit;

    MenuController(RabbitTemplate rabbit) { this.rabbit = rabbit; }

    @GetMapping("/menu/price")
    public Double price(@RequestParam String item) {
        return menuPrices.get(item);
    }

    /** Restaurant team edits a price -> state saved, then event published. */
    @PutMapping("/menu/price")
    public String update(@RequestParam String item, @RequestParam double price) {
        menuPrices.put(item, price);
        publish(item, price);
        return "Updated " + item + " to " + price + " EGP";
    }

    /** On startup, announce the whole menu so a new/empty Orders service can catch up. */
    @EventListener(ApplicationReadyEvent.class)
    void publishSnapshot() {
        menuPrices.forEach(this::publish);
    }

    private void publish(String item, double price) {
        rabbit.convertAndSend(RestaurantApp.EXCHANGE, "menu.price.changed",
                new MenuPriceChanged(item, price, version.incrementAndGet()));
    }
}
