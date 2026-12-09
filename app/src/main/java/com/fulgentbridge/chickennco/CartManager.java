package com.fulgentbridge.chickennco;

import java.util.ArrayList;
import java.util.List;

public class CartManager {

    public static class CartItem {
        private final Dish dish;
        private int quantity;

        CartItem(Dish dish) {
            this.dish = dish;
            this.quantity = 1;
        }

        public Dish getDish() { return dish; }
        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) { this.quantity = quantity; }
    }

    private static final CartManager INSTANCE = new CartManager();
    private final List<CartItem> items = new ArrayList<>();

    private CartManager() {}

    public static CartManager getInstance() {
        return INSTANCE;
    }

    public synchronized void add(Dish dish) {
        for (CartItem item : items) {
            if (item.getDish().getId() == dish.getId()) {
                item.setQuantity(item.getQuantity() + 1);
                return;
            }
        }
        items.add(new CartItem(dish));
    }

    public synchronized void remove(int dishId) {
        items.removeIf(item -> item.getDish().getId() == dishId);
    }

    public synchronized void updateQuantity(int dishId, int quantity) {
        if (quantity <= 0) {
            remove(dishId);
            return;
        }

        for (CartItem item : items) {
            if (item.getDish().getId() == dishId) {
                item.setQuantity(quantity);
                return;
            }
        }
    }

    public synchronized List<CartItem> getItems() {
        return new ArrayList<>(items);
    }

    public synchronized int getItemCount() {
        int count = 0;
        for (CartItem item : items) {
            count += item.getQuantity();
        }
        return count;
    }

    public synchronized double getTotal() {
        double total = 0;
        for (CartItem item : items) {
            total += item.getDish().getPrice() * item.getQuantity();
        }
        return total;
    }

    public synchronized void clear() {
        items.clear();
    }
}
