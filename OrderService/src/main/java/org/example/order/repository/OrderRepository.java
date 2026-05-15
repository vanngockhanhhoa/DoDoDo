package org.example.order.repository;

import org.example.order.entity.OrderEntity;
import org.example.order.entity.OrderEntity.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface OrderRepository extends JpaRepository<OrderEntity, UUID> {

    Optional<OrderEntity> findByOrderCode(String orderCode);

    List<OrderEntity> findAllByStatus(OrderStatus status);
}
