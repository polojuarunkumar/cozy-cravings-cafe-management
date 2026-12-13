package com.cozycravings.model;

import jakarta.persistence.*;

@Entity
public class Review {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @Column(unique = true)
    public Long orderId;
    public String customerName;
    public int rating;
    @Column(length = 500)
    public String comment;

    public Review() {}

    public Review(Long orderId, String customerName, int rating, String comment) {
        this.orderId = orderId;
        this.customerName = customerName;
        this.rating = rating;
        this.comment = comment;
    }
}
