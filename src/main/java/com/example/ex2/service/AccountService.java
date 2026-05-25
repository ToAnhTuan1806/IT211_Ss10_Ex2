package com.example.ex2.service;

import com.example.ex2.dto.CreateAccountRequest;
import com.example.ex2.entity.User;
import com.example.ex2.entity.UserAccount;
import com.example.ex2.repository.UserAccountRepository;
import com.example.ex2.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountService {
    private final UserRepository userRepository;
    private final UserAccountRepository userAccountRepository;
    public UserAccount createAccount(CreateAccountRequest request) {
        log.info("Bắt đầu tạo tài khoản thanh toán: userId={}, balance={}",
                request.getUserId(), request.getBalance());

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> {
                    log.warn("Không tìm thấy user khi tạo account: userId={}", request.getUserId());
                    return new RuntimeException("Không tìm thấy user");
                });

        UserAccount account = UserAccount.builder()
                .user(user)
                .balance(request.getBalance())
                .build();

        UserAccount savedAccount = userAccountRepository.save(account);

        log.info("Tạo tài khoản thanh toán thành công: accountId={}, userId={}",
                savedAccount.getId(), user.getId());

        return savedAccount;
    }
}