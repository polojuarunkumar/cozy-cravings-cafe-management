package com.cozycravings.model;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
public class MenuItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    public String name;
    public String category;
    public String description;
    public BigDecimal price;
    public String image;
    public int stock;
    @Version
    public Long version;

    public MenuItem() {}

    public MenuItem(String name, String category, String description, BigDecimal price, String image, int stock) {
        this.name = name;
        this.category = category;
        this.description = description;
        this.price = price;
        this.image = image;
        this.stock = stock;
    }
}
