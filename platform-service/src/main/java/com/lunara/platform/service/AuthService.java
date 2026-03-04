package com.lunara.platform.service;

import com.lunara.auth.dto.UserLoginDTO;
import com.lunara.auth.vo.UserLoginVO;

/**
 * @author love
 * @since 2025/4/28
 */
public interface AuthService {

    UserLoginVO userLogin(UserLoginDTO loginInfoReq);

    void userLogout();
}
