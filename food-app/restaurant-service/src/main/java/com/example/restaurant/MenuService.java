package com.example.restaurant;

import org.springframework.stereotype.Service;

@Service
public class MenuService {
    private final MenuRepository menuRepository;

    public MenuService(MenuRepository menuRepository) {
        this.menuRepository = menuRepository;
    }

    public Double getPrice(String item) {
        return menuRepository.findPriceByItem(item);
    }

    public String updatePrice(String item, double price) {
        menuRepository.savePrice(item, price);
        return "Updated " + item + " to " + price + " EGP";
    }
}
