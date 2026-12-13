package com.cozycravings;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import com.cozycravings.model.CustomerOrder;
import com.cozycravings.model.MenuItem;
import com.cozycravings.model.OrderStatus;
import com.cozycravings.model.OrderType;
import com.cozycravings.model.User;
import com.cozycravings.repoistory.MenuItemRepository;
import com.cozycravings.repoistory.OrderRepository;
import com.cozycravings.service.OrderService;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {
    @Mock OrderRepository orders;
    @Mock MenuItemRepository menu;
    OrderService service;
    MenuItem coffee = new MenuItem("Coffee", "Drinks", "", new BigDecimal("100"), "", 5);

    @BeforeEach
    void setUp() {
        service = new OrderService(orders, menu, new BigDecimal("5"));
    }

    @Test
    void placingAnOrderBillsTaxAndReducesStock() {
        when(menu.findById(1L)).thenReturn(Optional.of(coffee));
        when(orders.save(any())).thenAnswer(i -> i.getArgument(0));

        CustomerOrder order = service.place(new User(), Map.of(1L, 2), OrderType.DINE_IN, 4);

        assertEquals(0, order.total.compareTo(new BigDecimal("210")));
        assertEquals(3, coffee.stock);
        assertEquals(4, order.tableNumber);
    }

    @Test
    void rejectsMoreThanStock() {
        when(menu.findById(1L)).thenReturn(Optional.of(coffee));

        assertThrows(ResponseStatusException.class, () -> service.place(new User(), Map.of(1L, 6), OrderType.TAKEAWAY, null));
        verify(orders, never()).save(any());
    }

    @Test
    void dineInNeedsATableNumber() {
        assertThrows(ResponseStatusException.class,
                () -> service.place(new User(), Map.of(1L, 1), OrderType.DINE_IN, null));
    }

    @Test
    void completedOrderCannotAdvance() {
        CustomerOrder order = new CustomerOrder();
        order.status = OrderStatus.COMPLETED;
        when(orders.findById(1L)).thenReturn(Optional.of(order));

        assertThrows(ResponseStatusException.class, () -> service.advance(1L));
    }
}
