package com.fulgentbridge.chickennco;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CartManager {

    private static CartManager instance;

    private final ArrayList<Dish> cartItems = new ArrayList<>();

    private CartManager() {
    }

    public static synchronized CartManager getInstance() {
        if (instance == null) {
            instance = new CartManager();
        }
        return instance;
    }

    // Add a dish to the basket
    public synchronized void add(Dish dish) {
        if (dish != null && dish.isAvailable()) {
            cartItems.add(dish);
        }
    }

    // Get basket items
    public synchronized List<Dish> getItems() {
        return Collections.unmodifiableList(
                new ArrayList<>(cartItems)
        );
    }

    // Get total number of items
    public synchronized int getItemCount() {
        return cartItems.size();
    }

    // Calculate basket total
    public synchronized double getTotal() {
        double total = 0;

        for (Dish dish : cartItems) {
            total += dish.getPrice();
        }

        return total;
    }

    // Remove item by position
    public synchronized void removeAt(int position) {
        if (position >= 0 && position < cartItems.size()) {
            cartItems.remove(position);
        }
    }

    // Remove a specific dish
    public synchronized void remove(Dish dish) {
        cartItems.remove(dish);
    }

    // Clear the basket
    public synchronized void clear() {
        cartItems.clear();
    }

    // Check if basket is empty
    public synchronized boolean isEmpty() {
        return cartItems.isEmpty();
    }
}
