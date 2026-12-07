package com.elevance_skills.swiggy_backend_clone.model;

import java.math.BigDecimal;

/** Embedded restaurant menu item. Prices are owned by the restaurant, never by the order request. */
public class MenuItem {
    private String id;
    private String name;
    private BigDecimal price;
    private boolean available = true;

    public MenuItem() {}
    public MenuItem(String id, String name, BigDecimal price, boolean available) {
        this.id = id; this.name = name; this.price = price; this.available = available;
    }
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
}
