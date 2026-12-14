package com.example.menu;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

/**
 * Owned by the Restaurant team.
 * The menu data lives here and nowhere else.
 */
@RestController
public class MenuController {

    private final Map<String, Double> menuPrices =
            new ConcurrentHashMap<>(Map.of("pizza", 120.0, "burger", 90.0));

    @GetMapping("/menu/price")
    public Double price(@RequestParam String item) {
        Double price = menuPrices.get(item);
        if (price == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "not on the menu");
        }
        return price;
    }

    // Lets the Restaurant team change prices without touching the Orders service.
    @PutMapping("/menu/price")
    public void setPrice(@RequestParam String item, @RequestParam double price) {
        menuPrices.put(item, price);
    }
}
