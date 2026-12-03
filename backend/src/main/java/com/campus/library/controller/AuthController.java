package com.campus.library.controller;

import com.campus.library.common.R;
import com.campus.library.dto.LoginDTO;
import com.campus.library.dto.LoginVO;
import com.campus.library.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证接口：登录、获取当前用户、退出。
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public R<LoginVO> login(@RequestBody @Valid LoginDTO dto) {
        return R.ok("登录成功", authService.login(dto));
    }

    @GetMapping("/info")
    public R<LoginVO> info() {
        return R.ok(authService.currentUser());
    }

    @PostMapping("/logout")
    public R<Void> logout() {
        // JWT 为无状态令牌，退出由前端清除本地 token 完成
        return R.ok("已退出登录", null);
    }
}
