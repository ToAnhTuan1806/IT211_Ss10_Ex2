package com.example.ex2.service;

import com.example.ex2.dto.PaymentRequest;
import com.example.ex2.entity.Order;
import com.example.ex2.entity.UserAccount;
import com.example.ex2.repository.OrderRepository;
import com.example.ex2.repository.UserAccountRepository;
import com.example.ex2.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {
    private final UserRepository userRepository;
    private final UserAccountRepository userAccountRepository;
    private final OrderRepository orderRepository;

    @Transactional
    public Order pay(PaymentRequest request) {
        try {
            log.info("Bắt đầu thanh toán: orderId={}, userId={}, amount={}",
                    request.getOrderId(), request.getUserId(), request.getAmount());

            if (request.getAmount() == 9999) {
                throw new RuntimeException("Đứt kết nối DB");
            }

            if (!userRepository.existsById(request.getUserId())) {
                log.warn("Thanh toán thất bại: không tìm thấy userId={}",
                        request.getUserId());
                throw new RuntimeException("Không tìm thấy người dùng");
            }

            Order order = orderRepository.findById(request.getOrderId())
                    .orElseThrow(() -> {
                        log.warn("Thanh toán thất bại: không tìm thấy orderId={}",
                                request.getOrderId());
                        return new RuntimeException("Không tìm thấy đơn hàng");
                    });

            if (!order.getUser().getId().equals(request.getUserId())) {
                log.warn("Thanh toán thất bại: orderId={} không thuộc userId={}",
                        request.getOrderId(), request.getUserId());
                throw new RuntimeException("Đơn hàng không thuộc về người dùng này");
            }

            if ("PAID".equals(order.getStatus())) {
                log.warn("Thanh toán thất bại: orderId={} đã được thanh toán",
                        request.getOrderId());
                throw new RuntimeException("Đơn hàng đã được thanh toán");
            }

            UserAccount account = userAccountRepository.findByUserId(request.getUserId())
                    .orElseThrow(() -> {
                        log.warn("Thanh toán thất bại: userId={} chưa có tài khoản thanh toán",
                                request.getUserId());
                        return new RuntimeException("Người dùng chưa có tài khoản thanh toán");
                    });

            if (account.getBalance() < request.getAmount()) {
                log.warn("Thanh toán thất bại: userId={} không đủ tiền, balance={}, amount={}",
                        request.getUserId(), account.getBalance(), request.getAmount());
                throw new RuntimeException("Tài khoản không đủ tiền");
            }

            if (!order.getTotalAmount().equals(request.getAmount())) {
                log.warn("Thanh toán thất bại: amount={} không khớp totalAmount={}",
                        request.getAmount(), order.getTotalAmount());
                throw new RuntimeException("Số tiền thanh toán không khớp đơn hàng");
            }

            account.setBalance(account.getBalance() - request.getAmount());
            order.setStatus("PAID");

            userAccountRepository.save(account);
            Order paidOrder = orderRepository.save(order);

            log.info("Thanh toán thành công: orderId={}, userId={}, remainingBalance={}, status={}",
                    paidOrder.getId(), request.getUserId(), account.getBalance(), paidOrder.getStatus());

            return paidOrder;

        } catch (RuntimeException e) {
            if ("Đứt kết nối DB".equals(e.getMessage())) {
                log.error("Lỗi hệ thống trong quá trình thanh toán: orderId={}, userId={}, amount={}",
                        request.getOrderId(), request.getUserId(), request.getAmount(), e);
            } else {
                log.warn("Lỗi nghiệp vụ khi thanh toán: message={}", e.getMessage());
            }

            throw e;
        }
    }
}