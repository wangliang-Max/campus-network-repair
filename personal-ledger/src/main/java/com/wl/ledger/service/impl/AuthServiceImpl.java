package com.wl.ledger.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wl.ledger.common.BizException;
import com.wl.ledger.dto.LoginDTO;
import com.wl.ledger.dto.RegisterDTO;
import com.wl.ledger.entity.User;
import com.wl.ledger.mapper.UserMapper;
import com.wl.ledger.security.JwtUtil;
import com.wl.ledger.security.LoginUser;
import com.wl.ledger.security.UserContext;
import com.wl.ledger.service.AuthService;
import com.wl.ledger.vo.LoginVO;
import com.wl.ledger.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Override
    public LoginVO login(LoginDTO dto) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, dto.getUsername()));
        if (user == null || !passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BizException(400, "用户名或密码错误");
        }
        String token = jwtUtil.generate(new LoginUser(user.getId(), user.getUsername()));
        return new LoginVO(token, user.getId(), user.getUsername(), user.getNickname());
    }

    @Override
    public LoginVO register(RegisterDTO dto) {
        Long count = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, dto.getUsername()));
        if (count > 0) {
            throw new BizException(400, "用户名已存在");
        }
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setNickname(dto.getNickname() == null || dto.getNickname().isBlank()
                ? dto.getUsername() : dto.getNickname());
        user.setCreatedAt(LocalDateTime.now());
        userMapper.insert(user);
        String token = jwtUtil.generate(new LoginUser(user.getId(), user.getUsername()));
        return new LoginVO(token, user.getId(), user.getUsername(), user.getNickname());
    }

    @Override
    public UserVO me() {
        User user = userMapper.selectById(UserContext.userId());
        if (user == null) {
            throw new BizException(404, "用户不存在");
        }
        return new UserVO(user.getId(), user.getUsername(), user.getNickname());
    }
}
