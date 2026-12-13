package com.cozycravings.repoistory;

import com.cozycravings.model.CustomerOrder;
import com.cozycravings.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<CustomerOrder, Long> {
    List<CustomerOrder> findByCustomerOrderByIdDesc(User customer);
}
