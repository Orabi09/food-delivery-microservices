package com.example.orders;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

/**
 * Owned by the Orders team.
 * Orders data lives here. Prices are fetched from the Menu service over HTTP.
 */
@RestController
public class OrderController {

    private final List<Order> orders = new CopyOnWriteArrayList<>();
    private final RestClient menuClient;

    public OrderController(@Value("${menu.url}") String menuUrl) {
        this.menuClient = RestClient.builder().baseUrl(menuUrl).build();
    }

    @PostMapping("/orders")
    public String order(@RequestParam String customer, @RequestParam String item) {
        double price = fetchPrice(item);
        orders.add(new Order(customer, item, price));
        return "Order for " + item + " costs " + price + " EGP";
    }

    @GetMapping("/orders")
    public List<Order> list() {
        return orders;
    }

    private double fetchPrice(String item) {
        try {
            Double price = menuClient.get()
                    .uri("/menu/price?item={item}", item)
                    .retrieve()
                    .body(Double.class);
            if (price == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "not on the menu");
            }
            return price;
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "not on the menu");
        } catch (ResourceAccessException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "menu service unavailable");
        }
    }
}
