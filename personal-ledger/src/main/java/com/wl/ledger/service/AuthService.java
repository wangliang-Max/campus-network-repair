package com.wl.ledger.service;

import com.wl.ledger.dto.LoginDTO;
import com.wl.ledger.dto.RegisterDTO;
import com.wl.ledger.vo.LoginVO;
import com.wl.ledger.vo.UserVO;

public interface AuthService {

    LoginVO login(LoginDTO dto);

    LoginVO register(RegisterDTO dto);

    UserVO me();
}
