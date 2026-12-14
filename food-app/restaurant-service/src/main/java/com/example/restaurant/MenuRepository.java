package com.example.restaurant;

import org.springframework.stereotype.Repository;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class MenuRepository {
    private final Map<String, Double> menuPrices =
            new ConcurrentHashMap<>(Map.of("pizza", 120.0, "burger", 90.0));

    public Double findPriceByItem(String item) {
        return menuPrices.get(item);
    }

    public void savePrice(String item, double price) {
        menuPrices.put(item, price);
    }
}
