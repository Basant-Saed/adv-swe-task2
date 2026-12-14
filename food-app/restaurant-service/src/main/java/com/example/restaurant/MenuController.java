package com.example.restaurant;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/menu")
public class MenuController {
    private final MenuService menuService;

    public MenuController(MenuService menuService) {
        this.menuService = menuService;
    }

    @GetMapping("/price")
    public Double price(@RequestParam String item) {
        return menuService.getPrice(item);
    }

    @PutMapping("/price")
    public String update(@RequestParam String item, @RequestParam double price) {
        return menuService.updatePrice(item, price);
    }
}
