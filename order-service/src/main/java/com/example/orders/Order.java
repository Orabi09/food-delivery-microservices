package com.example.orders;

// The price is stored with the order, so later menu changes don't rewrite history.
public record Order(String customer, String item, double price) {
}
