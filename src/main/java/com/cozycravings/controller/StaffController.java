package com.cozycravings.controller;

import org.springframework.http.MediaType;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.cozycravings.model.CustomerOrder;
import com.cozycravings.model.MenuItem;
import com.cozycravings.model.Role;
import com.cozycravings.model.User;
import com.cozycravings.repoistory.MenuItemRepository;
import com.cozycravings.repoistory.OrderRepository;
import com.cozycravings.repoistory.UserRepository;
import com.cozycravings.service.AuthService;
import com.cozycravings.service.OrderService;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.qrcode.QRCodeWriter;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@RestController
@RequestMapping("/api/staff")
public class StaffController {
    record ItemForm(@NotBlank String name, @NotBlank String category, String description, @NotNull @Positive BigDecimal price,
                    String image, @Min(0) int stock) {}
    record EmployeeForm(@NotBlank String name, @NotBlank @Email String email, String phone,
                        @NotNull @Size(min = 6) String password, @NotNull Role role) {}
    record Report(int orders, BigDecimal revenue, BigDecimal unpaid, long customers,
                  Map<String, Integer> itemsSold, Map<LocalDate, BigDecimal> dailySales) {}

    private final AuthService auth;
    private final OrderService orderService;
    private final OrderRepository orders;
    private final MenuItemRepository menu;
    private final UserRepository users;
    private final String baseUrl;

    public StaffController(AuthService auth, OrderService orderService, OrderRepository orders,
                           MenuItemRepository menu, UserRepository users,
                           @Value("${app.base-url}") String baseUrl) {
        this.auth = auth;
        this.orderService = orderService;
        this.orders = orders;
        this.menu = menu;
        this.users = users;
        this.baseUrl = baseUrl;
    }

    @GetMapping("/orders")
    List<CustomerOrder> allOrders(HttpSession session) {
        auth.require(session, Role.KITCHEN, Role.CASHIER, Role.ADMIN);
        return orders.findAll();
    }

    @PostMapping("/orders/{id}/advance")
    CustomerOrder advance(@PathVariable Long id, HttpSession session) {
        auth.require(session, Role.KITCHEN, Role.ADMIN);
        return orderService.advance(id);
    }

    @PostMapping("/orders/{id}/pay")
    CustomerOrder pay(@PathVariable Long id, HttpSession session) {
        auth.require(session, Role.CASHIER, Role.ADMIN);
        return orderService.pay(id);
    }

    @PostMapping("/menu")
    MenuItem addItem(@Valid @RequestBody ItemForm f, HttpSession session) {
        auth.require(session, Role.ADMIN);
        return menu.save(new MenuItem(f.name(), f.category(), f.description(), f.price(), f.image(), f.stock()));
    }

    @PutMapping("/menu/{id}")
    MenuItem editItem(@PathVariable Long id, @Valid @RequestBody ItemForm f, HttpSession session) {
        auth.require(session, Role.ADMIN);
        MenuItem item = menu.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not found"));
        item.name = f.name();
        item.category = f.category();
        item.description = f.description();
        item.price = f.price();
        item.image = f.image();
        item.stock = f.stock();
        return menu.save(item);
    }

    @DeleteMapping("/menu/{id}")
    void deleteItem(@PathVariable Long id, HttpSession session) {
        auth.require(session, Role.ADMIN);
        menu.deleteById(id);
    }

    @GetMapping("/employees")
    List<User> employees(HttpSession session) {
        auth.require(session, Role.ADMIN);
        return users.findByRoleNot(Role.CUSTOMER);
    }

    @PostMapping("/employees")
    User addEmployee(@Valid @RequestBody EmployeeForm f, HttpSession session) {
        auth.require(session, Role.ADMIN);
        if (f.role() == Role.CUSTOMER) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pick a staff role");
        }
        return auth.register(f.name(), f.email(), f.phone(), f.password(), f.role());
    }

    @DeleteMapping("/employees/{id}")
    void deleteEmployee(@PathVariable Long id, HttpSession session) {
        User admin = auth.require(session, Role.ADMIN);
        User target = users.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found"));
        if (target.id.equals(admin.id) || target.role == Role.CUSTOMER) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This account can't be removed");
        }
        users.delete(target);
    }

    @GetMapping("/report")
    Report report(HttpSession session) {
        auth.require(session, Role.ADMIN);
        List<CustomerOrder> all = orders.findAll();
        Map<String, Integer> sold = all.stream().flatMap(o -> o.lines.stream())
                .collect(Collectors.groupingBy(l -> l.name, TreeMap::new, Collectors.summingInt(l -> l.quantity)));
        Map<LocalDate, BigDecimal> daily = new LinkedHashMap<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate day = LocalDate.now().minusDays(i);
            daily.put(day, sum(all.stream().filter(o -> o.createdAt.toLocalDate().equals(day)).toList(), true));
        }
        return new Report(all.size(), sum(all, true), sum(all, false), users.countByRole(Role.CUSTOMER), sold, daily);
    }

    @GetMapping(value = "/qr/{table}", produces = MediaType.IMAGE_PNG_VALUE)
    byte[] qr(@PathVariable int table, HttpSession session) throws WriterException, IOException {
        auth.require(session, Role.ADMIN);
        var matrix = new QRCodeWriter().encode(baseUrl + "/menu.html?table=" + table, BarcodeFormat.QR_CODE, 300, 300);
        var out = new ByteArrayOutputStream();
        MatrixToImageWriter.writeToStream(matrix, "PNG", out);
        return out.toByteArray();
    }

    private static BigDecimal sum(List<CustomerOrder> list, boolean paid) {
        return list.stream().filter(o -> o.paid == paid).map(o -> o.total).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
