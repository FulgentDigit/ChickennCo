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

    // Add an available dish
    public synchronized void add(Dish dish) {
        if (dish != null && dish.isAvailable()) {
            cartItems.add(dish);
        }
    }

    // Get all basket items
    public synchronized List<Dish> getItems() {
        return Collections.unmodifiableList(
                new ArrayList<>(cartItems)
        );
    }

    // Get unique dishes for grouped cart display
    public synchronized List<Dish> getUniqueItems() {
        ArrayList<Dish> uniqueItems = new ArrayList<>();

        for (Dish dish : cartItems) {
            boolean exists = false;

            for (Dish existing : uniqueItems) {
                if (isSameDish(dish, existing)) {
                    exists = true;
                    break;
                }
            }

            if (!exists) {
                uniqueItems.add(dish);
            }
        }

        return Collections.unmodifiableList(uniqueItems);
    }

    // Quantity of a specific dish
    public synchronized int getQuantity(Dish dish) {
        if (dish == null) {
            return 0;
        }

        int quantity = 0;

        for (Dish item : cartItems) {
            if (isSameDish(item, dish)) {
                quantity++;
            }
        }

        return quantity;
    }

    // Increase quantity
    public synchronized void increaseQuantity(Dish dish) {
        add(dish);
    }

    // Decrease quantity by one
    public synchronized void decreaseQuantity(Dish dish) {
        if (dish == null) {
            return;
        }

        for (int i = cartItems.size() - 1; i >= 0; i--) {
            if (isSameDish(cartItems.get(i), dish)) {
                cartItems.remove(i);
                return;
            }
        }
    }

    // Total number of individual items
    public synchronized int getItemCount() {
        return cartItems.size();
    }

    // Calculate subtotal
    public synchronized double getTotal() {
        double total = 0.0;

        for (Dish dish : cartItems) {
            total += dish.getPrice();
        }

        return total;
    }

    // Remove one item at a position
    public synchronized void removeAt(int position) {
        if (position >= 0 && position < cartItems.size()) {
            cartItems.remove(position);
        }
    }

    // Remove all quantities of a specific dish
    public synchronized void remove(Dish dish) {
        if (dish == null) {
            return;
        }

        for (int i = cartItems.size() - 1; i >= 0; i--) {
            if (isSameDish(cartItems.get(i), dish)) {
                cartItems.remove(i);
            }
        }
    }

    // Clear basket
    public synchronized void clear() {
        cartItems.clear();
    }

    // Basket empty check
    public synchronized boolean isEmpty() {
        return cartItems.isEmpty();
    }

    // Compare dishes using name and price
    private boolean isSameDish(Dish first, Dish second) {
        if (first == null || second == null) {
            return false;
        }

        return first.getName().equalsIgnoreCase(second.getName())
                && Double.compare(
                        first.getPrice(),
                        second.getPrice()
                ) == 0;
    }
}
