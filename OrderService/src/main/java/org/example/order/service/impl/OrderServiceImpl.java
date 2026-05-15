package org.example.order.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.order.dto.request.OrderRequest;
import org.example.order.dto.response.OrderResponse;
import org.example.order.entity.OrderEntity;
import org.example.order.entity.OrderEntity.OrderStatus;
import org.example.order.exception.AppException;
import org.example.order.repository.OrderRepository;
import org.example.order.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;

    @Override
    @Transactional
    public OrderResponse createOrder(OrderRequest request) {
        String orderCode = "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        OrderEntity order = OrderEntity.builder()
                .orderCode(orderCode)
                .customerName(request.getCustomerName())
                .customerEmail(request.getCustomerEmail())
                .totalAmount(request.getTotalAmount())
                .status(OrderStatus.PENDING)
                .note(request.getNote())
                .build();

        return toResponse(orderRepository.save(order));
    }

    @Override
    public OrderResponse getOrderById(UUID id) {
        return toResponse(findOrThrow(id));
    }

    @Override
    public OrderResponse getOrderByCode(String orderCode) {
        OrderEntity order = orderRepository.findByOrderCode(orderCode)
                .orElseThrow(() -> new AppException("ORDER_NOT_FOUND", "Order not found: " + orderCode)
                        .status(HttpStatus.NOT_FOUND.value()));
        return toResponse(order);
    }

    @Override
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public List<OrderResponse> getOrdersByStatus(OrderStatus status) {
        return orderRepository.findAllByStatus(status).stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional
    public OrderResponse updateOrderStatus(UUID id, OrderStatus status) {
        OrderEntity order = findOrThrow(id);
        order.setStatus(status);
        return toResponse(orderRepository.save(order));
    }

    @Override
    @Transactional
    public void deleteOrder(UUID id) {
        orderRepository.delete(findOrThrow(id));
    }

    // ── Helpers ────────────────────────────────────────────────────────────────

    private OrderEntity findOrThrow(UUID id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new AppException("ORDER_NOT_FOUND", "Order not found: " + id)
                        .status(HttpStatus.NOT_FOUND.value()));
    }

    private OrderResponse toResponse(OrderEntity order) {
        return OrderResponse.builder()
                .id(order.getId())
                .orderCode(order.getOrderCode())
                .customerName(order.getCustomerName())
                .customerEmail(order.getCustomerEmail())
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus())
                .note(order.getNote())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }
}
