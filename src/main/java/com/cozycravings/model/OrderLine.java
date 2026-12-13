package com.cozycravings.model;

import jakarta.persistence.Embeddable;

import java.math.BigDecimal;

@Embeddable
public class OrderLine {
    public String name;
    public BigDecimal price;
    public int quantity;

    public OrderLine() {}

    public OrderLine(String name, BigDecimal price, int quantity) {
        this.name = name;
        this.price = price;
        this.quantity = quantity;
    }
}
