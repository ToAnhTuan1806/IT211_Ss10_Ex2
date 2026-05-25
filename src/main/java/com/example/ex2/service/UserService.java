package com.example.ex2.service;

import com.example.ex2.dto.CreateUserRequest;
import com.example.ex2.entity.User;
import com.example.ex2.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {
    private final UserRepository userRepository;

    public User createUser(CreateUserRequest request) {
        log.info("Bắt đầu tạo user: username={}, email={}",
                request.getUsername(), request.getEmail());

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .build();

        User savedUser = userRepository.save(user);

        log.info("Tạo user thành công: userId={}", savedUser.getId());

        return savedUser;
    }
}