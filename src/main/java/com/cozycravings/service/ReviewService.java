package com.cozycravings.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.cozycravings.model.CustomerOrder;
import com.cozycravings.model.OrderStatus;
import com.cozycravings.model.Review;
import com.cozycravings.model.User;
import com.cozycravings.repoistory.OrderRepository;
import com.cozycravings.repoistory.ReviewRepository;

@Service
public class ReviewService {
    private final ReviewRepository reviews;
    private final OrderRepository orders;

    public ReviewService(ReviewRepository reviews, OrderRepository orders) {
        this.reviews = reviews;
        this.orders = orders;
    }

    public Review add(User customer, Long orderId, int rating, String comment) {
        CustomerOrder order = orders.findById(orderId)
                .filter(o -> o.customer.id.equals(customer.id))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
        if (order.status != OrderStatus.COMPLETED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "You can review after the order is completed");
        }
        if (reviews.existsByOrderId(orderId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Already reviewed");
        }
        return reviews.save(new Review(orderId, customer.name, rating, comment));
    }
}
