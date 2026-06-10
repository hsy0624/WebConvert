package com.converter.controller;

import com.converter.dto.*;
import com.converter.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器
 * <p>
 * 提供用户注册和登录接口。
 * 这两个接口在 SecurityConfig 中被设为 permitAll（无需认证即可访问）。
 * </p>
 *
 * <h3>接口列表：</h3>
 * <ul>
 *   <li>POST /api/auth/register - 用户注册</li>
 *   <li>POST /api/auth/login    - 用户登录</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    /**
     * 构造注入 AuthService
     *
     * @param authService 认证服务
     */
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * 用户注册接口
     * <p>
     * 接收用户名、密码和可选邮箱，创建新用户并返回 JWT Token。
     * 使用 @Valid 注解触发 RegisterRequest 中的校验规则。
     * </p>
     *
     * @param request 注册请求体（JSON格式）
     * @return 包含 JWT Token 的认证响应
     *
     * <pre>
     * 请求示例：
     * POST /api/auth/register
     * {
     *   "username": "testuser",
     *   "password": "123456",
     *   "email": "test@example.com"
     * }
     * </pre>
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(
            @Valid @RequestBody RegisterRequest request) {
        try {
            AuthResponse authResponse = authService.register(request);
            return ResponseEntity.ok(
                    ApiResponse.success("注册成功", authResponse));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error(400, e.getMessage()));
        }
    }

    /**
     * 用户登录接口
     * <p>
     * 接收用户名和密码，验证成功后返回 JWT Token。
     * 前端在后续请求中需在 Authorization 请求头携带：Bearer {token}
     * </p>
     *
     * @param request 登录请求体（JSON格式）
     * @return 包含 JWT Token 的认证响应
     *
     * <pre>
     * 请求示例：
     * POST /api/auth/login
     * {
     *   "username": "testuser",
     *   "password": "123456"
     * }
     * </pre>
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request) {
        try {
            AuthResponse authResponse = authService.login(request);
            return ResponseEntity.ok(
                    ApiResponse.success("登录成功", authResponse));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error(401, e.getMessage()));
        }
    }
}
