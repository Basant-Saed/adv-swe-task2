package com.example.orders;

import org.springframework.stereotype.Service;

@Service
public class OrderService {
    private final RestaurantClient restaurantClient;
    private final OrderRepository orderRepository;

    public OrderService(RestaurantClient restaurantClient, OrderRepository orderRepository) {
        this.restaurantClient = restaurantClient;
        this.orderRepository = orderRepository;
    }

    public String placeOrder(String customer, String item) {
        Double price = restaurantClient.fetchItemPrice(item);
        if (price == null) {
            return "Error: not on the menu";
        }
        orderRepository.save(customer, item);
        return "Order for " + item + " costs " + price + " EGP";
    }
}
