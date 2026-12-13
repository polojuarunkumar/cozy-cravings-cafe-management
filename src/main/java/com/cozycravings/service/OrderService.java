package com.cozycravings.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.cozycravings.model.CustomerOrder;
import com.cozycravings.model.MenuItem;
import com.cozycravings.model.OrderLine;
import com.cozycravings.model.OrderStatus;
import com.cozycravings.model.OrderType;
import com.cozycravings.model.User;
import com.cozycravings.repoistory.MenuItemRepository;
import com.cozycravings.repoistory.OrderRepository;

@Service
public class OrderService {
    private final OrderRepository orders;
    private final MenuItemRepository menu;
    private final BigDecimal taxPercent;

    public OrderService(OrderRepository orders, MenuItemRepository menu,
                        @Value("${app.tax-percent}") BigDecimal taxPercent) {
        this.orders = orders;
        this.menu = menu;
        this.taxPercent = taxPercent;
    }

    @Transactional
    public CustomerOrder place(User customer, Map<Long, Integer> items, OrderType type, Integer tableNumber) {
        if (items == null || items.isEmpty()) {
            throw bad("Your cart is empty");
        }
        if (type == OrderType.DINE_IN && tableNumber == null) {
            throw bad("Enter your table number");
        }
        CustomerOrder order = new CustomerOrder();
        order.customer = customer;
        order.type = type;
        order.tableNumber = type == OrderType.DINE_IN ? tableNumber : null;
        BigDecimal subtotal = BigDecimal.ZERO;
        for (var entry : items.entrySet()) {
            MenuItem item = menu.findById(entry.getKey()).orElseThrow(() -> bad("Item no longer available"));
            Integer quantity = entry.getValue();
            if (quantity == null || quantity < 1) {
                throw bad("Invalid quantity");
            }
            if (quantity > item.stock) {
                throw bad("Not enough stock for " + item.name);
            }
            item.stock -= quantity;
            order.lines.add(new OrderLine(item.name, item.price, quantity));
            subtotal = subtotal.add(item.price.multiply(BigDecimal.valueOf(quantity)));
        }
        order.subtotal = subtotal;
        order.tax = subtotal.multiply(taxPercent).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        order.total = subtotal.add(order.tax);
        return orders.save(order);
    }

    @Transactional
    public CustomerOrder advance(Long id) {
        CustomerOrder order = find(id);
        order.status = switch (order.status) {
            case NEW -> OrderStatus.PREPARING;
            case PREPARING -> OrderStatus.COMPLETED;
            case COMPLETED -> throw bad("Order is already completed");
        };
        return orders.save(order);
    }

    @Transactional
    public CustomerOrder pay(Long id) {
        CustomerOrder order = find(id);
        order.paid = true;
        return orders.save(order);
    }

    private CustomerOrder find(Long id) {
        return orders.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
    }

    private static ResponseStatusException bad(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
