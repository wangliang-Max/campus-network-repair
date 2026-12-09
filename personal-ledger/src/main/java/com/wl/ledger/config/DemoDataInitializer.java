package com.wl.ledger.config;

import com.wl.ledger.entity.User;
import com.wl.ledger.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class DemoDataInitializer implements CommandLineRunner {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userMapper.selectCount(null) > 0) {
            return;
        }
        User user = new User();
        user.setUsername("demo");
        user.setPassword(passwordEncoder.encode("123456"));
        user.setNickname("演示用户");
        user.setCreatedAt(LocalDateTime.now());
        userMapper.insert(user);
    }
}
