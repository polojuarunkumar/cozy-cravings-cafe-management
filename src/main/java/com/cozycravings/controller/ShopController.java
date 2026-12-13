package com.cozycravings.controller;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cozycravings.model.CustomerOrder;
import com.cozycravings.model.MenuItem;
import com.cozycravings.model.OrderType;
import com.cozycravings.model.Review;
import com.cozycravings.model.Role;
import com.cozycravings.repoistory.MenuItemRepository;
import com.cozycravings.repoistory.OrderRepository;
import com.cozycravings.repoistory.ReviewRepository;
import com.cozycravings.service.AuthService;
import com.cozycravings.service.OrderService;
import com.cozycravings.service.ReviewService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@RestController
@RequestMapping("/api")
public class ShopController {
    record NewOrder(Map<Long, Integer> items, @NotNull OrderType type, @Min(1) @Max(100) Integer tableNumber) {}
    record NewReview(@NotNull Long orderId, @Min(1) @Max(5) int rating, @Size(max = 500) String comment) {}

    private final AuthService auth;
    private final OrderService orderService;
    private final ReviewService reviewService;
    private final MenuItemRepository menu;
    private final OrderRepository orders;
    private final ReviewRepository reviews;

    public ShopController(AuthService auth, OrderService orderService, ReviewService reviewService,
                          MenuItemRepository menu, OrderRepository orders, ReviewRepository reviews) {
        this.auth = auth;
        this.orderService = orderService;
        this.reviewService = reviewService;
        this.menu = menu;
        this.orders = orders;
        this.reviews = reviews;
    }

    @GetMapping("/menu")
    List<MenuItem> menu() {
        return menu.findAll();
    }

    @GetMapping("/reviews")
    List<Review> reviews() {
        return reviews.findAll();
    }

    @PostMapping("/orders")
    CustomerOrder place(@Valid @RequestBody NewOrder o, HttpSession session) {
        return orderService.place(auth.require(session, Role.CUSTOMER), o.items(), o.type(), o.tableNumber());
    }

    @GetMapping("/orders")
    List<CustomerOrder> myOrders(HttpSession session) {
        return orders.findByCustomerOrderByIdDesc(auth.require(session, Role.CUSTOMER));
    }

    @PostMapping("/reviews")
    Review review(@Valid @RequestBody NewReview r, HttpSession session) {
        return reviewService.add(auth.require(session, Role.CUSTOMER), r.orderId(), r.rating(), r.comment());
    }
}
