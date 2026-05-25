package com.example.ex2.service;

import com.example.ex2.dto.CreateOrderRequest;
import com.example.ex2.entity.Order;
import com.example.ex2.entity.User;
import com.example.ex2.repository.OrderRepository;
import com.example.ex2.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    public Order createOrder(CreateOrderRequest request) {
        log.info("Bắt đầu tạo order: userId={}, totalAmount={}",
                request.getUserId(), request.getTotalAmount());

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> {
                    log.warn("Không tìm thấy user khi tạo order: userId={}", request.getUserId());
                    return new RuntimeException("Không tìm thấy user");
                });

        Order order = Order.builder()
                .user(user)
                .totalAmount(request.getTotalAmount())
                .status("PENDING")
                .build();

        Order savedOrder = orderRepository.save(order);

        log.info("Tạo order thành công: orderId={}, status={}",
                savedOrder.getId(), savedOrder.getStatus());

        return savedOrder;
    }
}