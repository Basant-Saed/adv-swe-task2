package com.example.orders;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.converter.DefaultJackson2JavaTypeMapper;
import org.springframework.amqp.support.converter.Jackson2JavaTypeMapper;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * ORDERS SERVICE - owned by the Orders team.
 * Owns the orders data AND a local read-model of menu prices, kept fresh by events.
 * Checkout never calls the Restaurant service, so it can scale 30x on Fridays alone.
 */
@SpringBootApplication
public class OrdersApp {
    public static void main(String[] args) {
        SpringApplication.run(OrdersApp.class, args);
    }

    static final String EXCHANGE = "menu.events";
    static final String QUEUE = "orders.menu-updates";

    @Bean TopicExchange menuExchange() { return new TopicExchange(EXCHANGE, true, false); }
    // Durable queue: events are kept while Orders is down or restarting.
    @Bean Queue menuQueue() { return QueueBuilder.durable(QUEUE).build(); }
    @Bean Binding binding(Queue menuQueue, TopicExchange menuExchange) {
        return BindingBuilder.bind(menuQueue).to(menuExchange).with("menu.price.#");
    }

    // Deserialize into OUR OWN event class (ignore the sender's class name header).
    @Bean MessageConverter jsonConverter() {
        Jackson2JsonMessageConverter c = new Jackson2JsonMessageConverter();
        DefaultJackson2JavaTypeMapper m = new DefaultJackson2JavaTypeMapper();
        m.setTypePrecedence(Jackson2JavaTypeMapper.TypePrecedence.INFERRED);
        c.setJavaTypeMapper(m);
        return c;
    }
}

record MenuPriceChanged(String item, double price, long version) {}

/** Orders-side copy of the menu (event-carried state transfer). */
@org.springframework.stereotype.Component
class MenuReplica {
    private record Entry(double price, long version) {}
    private final Map<String, Entry> prices = new ConcurrentHashMap<>();

    @RabbitListener(queues = OrdersApp.QUEUE)
    void onPriceChanged(MenuPriceChanged e) {
        // Idempotent + ordering-safe: ignore duplicates and stale events.
        prices.merge(e.item(), new Entry(e.price(), e.version()),
                (old, neu) -> neu.version() > old.version() ? neu : old);
    }

    Double priceOf(String item) {
        Entry e = prices.get(item);
        return e == null ? null : e.price();
    }
}

@RestController
class OrderController {
    private final MenuReplica menu;
    private final List<String> orders = new CopyOnWriteArrayList<>(); // Orders team's own DB

    OrderController(MenuReplica menu) { this.menu = menu; }

    @PostMapping("/orders")
    public String order(@RequestParam String customer, @RequestParam String item) {
        Double price = menu.priceOf(item);          // local read, no network call
        if (price == null) return "Error: not on the menu";
        orders.add(customer + ":" + item);
        return "Order for " + item + " costs " + price + " EGP";
    }
}
