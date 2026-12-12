package com.cmjd.food_ordering.repository;

import com.cmjd.food_ordering.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
}
