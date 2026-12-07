package com.javamart.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Product {
    private final String id;
    private final String name;
    private final Category category;
    private final BigDecimal price;
    private int stock;

    public Product(String id, String name, Category category, String price, int stock) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = new BigDecimal(price).setScale(2, RoundingMode.HALF_UP);
        this.stock = stock;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public Category getCategory() { return category; }
    public BigDecimal getPrice() { return price; }
    public int getStock() { return stock; }

    public void reduceStock(int qty) {
        if (qty > stock) throw new IllegalStateException("Insufficient stock for " + name);
        stock -= qty;
    }
}
