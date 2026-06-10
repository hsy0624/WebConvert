package com.converter.service;

import com.converter.dto.*;
import com.converter.entity.User;
import com.converter.repository.UserRepository;
import com.converter.security.JwtTokenProvider;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 认证服务
 * <p>
 * 处理用户注册和登录逻辑。
 * - 注册：校验用户名唯一 → BCrypt加密密码 → 保存到数据库 → 自动生成Token
 * - 登录：使用 AuthenticationManager 验证凭证 → 生成JWT Token
 * </p>
 */
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;

    /**
     * 构造注入所有依赖
     *
     * @param userRepository       用户仓库
     * @param passwordEncoder      密码编码器（BCrypt）
     * @param authenticationManager 认证管理器
     * @param tokenProvider        JWT 工具类
     */
    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtTokenProvider tokenProvider) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.tokenProvider = tokenProvider;
    }

    /**
     * 用户注册
     * <p>
     * 流程：
     * 1. 检查用户名是否已被占用
     * 2. 检查邮箱是否已被注册（如果提供了邮箱）
     * 3. 使用 BCrypt 加密密码
     * 4. 保存到数据库
     * 5. 自动登录并返回 Token
     * </p>
     *
     * @param request 注册请求（用户名、密码、邮箱）
     * @return 认证响应（包含 JWT Token）
     * @throws RuntimeException 用户名或邮箱已存在时抛出
     */
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // 检查用户名唯一性
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("用户名已存在: " + request.getUsername());
        }
        // 检查邮箱唯一性
        if (request.getEmail() != null &&
                userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("邮箱已被注册: " + request.getEmail());
        }

        // 构建用户实体，密码使用 BCrypt 加密
        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .email(request.getEmail())
                .enabled(true)
                .build();

        // 保存到数据库
        userRepository.save(user);

        // 注册成功后自动生成 Token（免登录）
        String token = tokenProvider.generateTokenFromUsername(user.getUsername());

        return new AuthResponse(token, user.getUsername());
    }

    /**
     * 用户登录
     * <p>
     * 流程：
     * 1. 使用 AuthenticationManager 验证用户名和密码
     * 2. 认证成功后将认证信息存入 SecurityContext
     * 3. 生成 JWT Token 并返回
     * </p>
     *
     * @param request 登录请求（用户名、密码）
     * @return 认证响应（包含 JWT Token）
     * @throws RuntimeException 认证失败时抛出
     */
    public AuthResponse login(LoginRequest request) {
        try {
            // 创建认证令牌（未认证状态）
            UsernamePasswordAuthenticationToken authToken =
                    new UsernamePasswordAuthenticationToken(
                            request.getUsername(), request.getPassword());

            // 由 AuthenticationManager 执行认证（会调用 CustomUserDetailsService）
            Authentication authentication =
                    authenticationManager.authenticate(authToken);

            // 将认证信息设置到 SecurityContext
            SecurityContextHolder.getContext().setAuthentication(authentication);

            // 生成 JWT Token
            String token = tokenProvider.generateToken(authentication);

            return new AuthResponse(token, request.getUsername());
        } catch (Exception e) {
            throw new RuntimeException("登录失败：用户名或密码错误");
        }
    }
}
