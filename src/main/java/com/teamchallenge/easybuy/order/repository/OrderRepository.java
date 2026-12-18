package com.teamchallenge.easybuy.order.repository;


import com.teamchallenge.easybuy.openapi.dto.OrderStatus;
import com.teamchallenge.easybuy.order.entity.Order;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface OrderRepository extends JpaRepository<Order, UUID> {

    Optional<Order> findByUserIdAndSessionId(UUID userId, String sessionId);

    @EntityGraph(attributePaths = {"items", "deliveryAddress"})
    List<Order> findAllByUserId(UUID userId);

    @EntityGraph(attributePaths = {"items", "deliveryAddress"})
    List<Order> findAllByUserIdAndStatusIn(UUID userId, List<OrderStatus> statuses);
}
