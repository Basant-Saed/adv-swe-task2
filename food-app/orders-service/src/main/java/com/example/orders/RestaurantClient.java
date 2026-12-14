package com.example.orders;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class RestaurantClient {
    private static final String RESTAURANT_URL = "http://localhost:8081/menu/price?item={item}";
    private final RestTemplate restTemplate;

    public RestaurantClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public Double fetchItemPrice(String item) {
        return restTemplate.getForObject(RESTAURANT_URL, Double.class, item);
    }
}
