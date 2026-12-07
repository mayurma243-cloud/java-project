package com.javamart.service;

import com.javamart.model.Product;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class Inventory {
    private final Map<String, Product> products = new LinkedHashMap<>();

    public void add(Product p) { products.put(p.getId().toUpperCase(), p); }

    public Optional<Product> find(String id) {
        return Optional.ofNullable(products.get(id.trim().toUpperCase()));
    }

    public Collection<Product> all() { return products.values(); }

    public List<Product> search(String keyword) {
        String k = keyword.toLowerCase();
        List<Product> result = new ArrayList<>();
        for (Product p : products.values()) {
            if (p.getName().toLowerCase().contains(k)
                    || p.getCategory().name().toLowerCase().contains(k)) {
                result.add(p);
            }
        }
        return result;
    }
}
