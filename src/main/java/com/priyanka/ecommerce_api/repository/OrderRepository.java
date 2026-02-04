package com.priyanka.ecommerce_api.repository;

import com.priyanka.ecommerce_api.model.Order;
import com.priyanka.ecommerce_api.model.dto.response.OrderResponse;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findUserById(Long id);

}
