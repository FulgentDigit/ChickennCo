package com.fulgentbridge.chickennco;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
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
        if (dish != null) {
            cartItems.add(dish);
        }
    }

    // Return all basket items
    public synchronized List<Dish> getItems() {
        return Collections.unmodifiableList(
                new ArrayList<>(cartItems)
        );
    }

    // Number of items in basket
    public synchronized int getItemCount() {
        return cartItems.size();
    }

    // Calculate basket total
    public synchronized double getTotal() {
        double total = 0.0;

        for (Dish dish : cartItems) {
            total += getDishPrice(dish);
        }

        return total;
    }

    // Remove a dish by its position
    public synchronized void removeAt(int position) {
        if (position >= 0 && position < cartItems.size()) {
            cartItems.remove(position);
        }
    }

    // Remove a specific dish instance
    public synchronized void remove(Dish dish) {
        cartItems.remove(dish);
    }

    // Empty the basket
    public synchronized void clear() {
        cartItems.clear();
    }

    // Read the price from Dish.java without assuming
    // whether the price field or getter is public.
    private double getDishPrice(Dish dish) {

        if (dish == null) {
            return 0.0;
        }

        String[] getterNames = {
                "getPrice",
                "getUnitPrice",
                "price"
        };

        for (String getterName : getterNames) {
            try {
                Method method = dish.getClass().getMethod(getterName);
                Object value = method.invoke(dish);

                if (value instanceof Number) {
                    return ((Number) value).doubleValue();
                }

            } catch (Exception ignored) {
            }
        }

        String[] fieldNames = {
                "price",
                "unitPrice"
        };

        for (String fieldName : fieldNames) {
            try {
                Field field = dish.getClass().getDeclaredField(fieldName);
                field.setAccessible(true);

                Object value = field.get(dish);

                if (value instanceof Number) {
                    return ((Number) value).doubleValue();
                }

            } catch (Exception ignored) {
            }
        }

        return 0.0;
    }
}
