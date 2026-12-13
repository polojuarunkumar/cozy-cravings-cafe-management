package com.cozycravings.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
public class CustomerOrder {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @ManyToOne
    public User customer;
    @Enumerated(EnumType.STRING)
    public OrderType type;
    public Integer tableNumber;
    @Enumerated(EnumType.STRING)
    public OrderStatus status = OrderStatus.NEW;
    public LocalDateTime createdAt = LocalDateTime.now();
    @ElementCollection(fetch = FetchType.EAGER)
    public List<OrderLine> lines = new ArrayList<>();
    public BigDecimal subtotal;
    public BigDecimal tax;
    public BigDecimal total;
    public boolean paid;
}
