package org.example.order.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.order.dto.request.OrderRequest;
import org.example.order.dto.response.BaseResponse;
import org.example.order.dto.response.OrderResponse;
import org.example.order.entity.OrderEntity.OrderStatus;
import org.example.order.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<BaseResponse<OrderResponse>> createOrder(@Valid @RequestBody OrderRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BaseResponse.created(orderService.createOrder(request)));
    }

    @GetMapping
    public ResponseEntity<BaseResponse<List<OrderResponse>>> getAllOrders() {
        return ResponseEntity.ok(BaseResponse.ok(orderService.getAllOrders()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BaseResponse<OrderResponse>> getOrderById(@PathVariable UUID id) {
        return ResponseEntity.ok(BaseResponse.ok(orderService.getOrderById(id)));
    }

    @GetMapping("/code/{orderCode}")
    public ResponseEntity<BaseResponse<OrderResponse>> getOrderByCode(@PathVariable String orderCode) {
        return ResponseEntity.ok(BaseResponse.ok(orderService.getOrderByCode(orderCode)));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<BaseResponse<List<OrderResponse>>> getOrdersByStatus(@PathVariable OrderStatus status) {
        return ResponseEntity.ok(BaseResponse.ok(orderService.getOrdersByStatus(status)));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<BaseResponse<OrderResponse>> updateStatus(
            @PathVariable UUID id,
            @RequestParam OrderStatus status) {
        return ResponseEntity.ok(BaseResponse.ok(orderService.updateOrderStatus(id, status)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable UUID id) {
        orderService.deleteOrder(id);
        return ResponseEntity.noContent().build();
    }
}
