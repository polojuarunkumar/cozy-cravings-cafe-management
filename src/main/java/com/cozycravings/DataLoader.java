package com.cozycravings;

import java.math.BigDecimal;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.cozycravings.model.MenuItem;
import com.cozycravings.model.Role;
import com.cozycravings.model.User;
import com.cozycravings.repoistory.MenuItemRepository;
import com.cozycravings.repoistory.UserRepository;

@Component
public class DataLoader implements CommandLineRunner {
    private final UserRepository users;
    private final MenuItemRepository menu;

    public DataLoader(UserRepository users, MenuItemRepository menu) {
        this.users = users;
        this.menu = menu;
    }

    @Override
    public void run(String... args) {
        if (users.count() == 0) {
            users.save(new User("Admin", "admin@cozy.local", "9000000001", "admin123", Role.ADMIN));
            users.save(new User("Chef", "kitchen@cozy.local", "9000000002", "kitchen123", Role.KITCHEN));
            users.save(new User("Cashier", "cashier@cozy.local", "9000000003", "cashier123", Role.CASHIER));
        }
        if (menu.count() == 0) {
            add("Classic Burger", "Burgers", "Juicy patty with cheese and fresh vegetables", 180, "burger");
            add("Margherita Pizza", "Pizza", "Tomato, mozzarella and basil", 280, "pizza");
            add("French Fries", "Snacks", "Crispy and lightly salted", 110, "fries");
            add("Cold Coffee", "Drinks", "Chilled and creamy", 150, "cold-coffee");
            add("Brownie", "Desserts", "Warm and fudgy", 120, "brownie");
        }
    }

    private void add(String name, String category, String description, int price, String image) {
        menu.save(new MenuItem(name, category, description, BigDecimal.valueOf(price), "img/" + image + ".jpg", 50));
    }
}
