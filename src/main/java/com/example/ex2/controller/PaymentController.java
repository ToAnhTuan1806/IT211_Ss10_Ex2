package com.example.ex2.controller;

import com.example.ex2.dto.PaymentRequest;
import com.example.ex2.entity.Order;
import com.example.ex2.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
public class PaymentController {
    private final PaymentService paymentService;

    @PostMapping("/pay")
    public Order pay(@Valid @RequestBody PaymentRequest request) {
        return paymentService.pay(request);
    }
}
