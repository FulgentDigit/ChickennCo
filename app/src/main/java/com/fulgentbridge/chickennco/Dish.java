package com.fulgentbridge.chickennco;

public class Dish {
    private final int id;
    private final String name;
    private final String description;
    private final String category;
    private final String imageUrl;
    private final double price;
    private final boolean available;

    public Dish(int id, String name, String description, String category,
                String imageUrl, double price, boolean available) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
        this.imageUrl = imageUrl;
        this.price = price;
        this.available = available;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getCategory() { return category; }
    public String getImageUrl() { return imageUrl; }
    public double getPrice() { return price; }
    public boolean isAvailable() { return available; }
}
