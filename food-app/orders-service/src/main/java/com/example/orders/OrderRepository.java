package com.example.orders;

import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Repository
public class OrderRepository {
    private final List<String> orders = new CopyOnWriteArrayList<>();

    public void save(String customer, String item) {
        orders.add(customer + ":" + item);
    }
}
