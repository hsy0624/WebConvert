package com.converter.config;

import com.converter.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

/**
 * Spring Security 安全配置
 * <p>
 * 核心配置类，定义：
 * 1. 哪些接口无需认证（注册、登录、静态资源）
 * 2. JWT 过滤器的挂载位置
 * 3. 跨域（CORS）策略
 * 4. 密码编码器（BCrypt）
 * </p>
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    /**
     * 构造注入 JWT 过滤器
     *
     * @param jwtAuthenticationFilter JWT 认证过滤器
     */
    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    /**
     * 配置安全过滤链
     * <p>
     * - 禁用 CSRF（JWT 无需 CSRF 保护）
     * - 无状态会话（不创建 HttpSession）
     * - 放行注册/登录/H2控制台等接口
     * - 其余接口需要认证
     * - 在 UsernamePasswordAuthenticationFilter 前插入 JWT 过滤器
     * </p>
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // 禁用 CSRF（使用 JWT 不需要）
            .csrf(csrf -> csrf.disable())

            // 配置 CORS 跨域
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))

            // 会话管理：无状态（JWT 不依赖 Session）
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            // 请求授权规则
            .authorizeHttpRequests(auth -> auth
                // 放行认证相关接口（注册、登录）
                .requestMatchers("/api/auth/**").permitAll()
                // 放行 H2 数据库控制台
                .requestMatchers("/h2-console/**").permitAll()
                // 放行前端静态资源
                .requestMatchers("/", "/index.html", "/static/**", "/css/**", "/js/**").permitAll()
                // 其余所有请求需要认证
                .anyRequest().authenticated()
            )

            // H2 控制台需要 frame 支持
            .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))

            // 在 UsernamePasswordAuthenticationFilter 之前添加 JWT 过滤器
            .addFilterBefore(jwtAuthenticationFilter,
                    UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * 认证管理器 Bean
     * <p>用于手动执行认证（登录接口中使用）。</p>
     */
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    /**
     * 密码编码器 Bean
     * <p>
     * 使用 BCrypt 算法加密密码，强度为默认值10。
     * 每次加密结果不同（自动加盐），安全性高。
     * </p>
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * CORS 跨域配置
     * <p>
     * 允许前端开发服务器（localhost:3000 等）访问后端 API。
     * 生产环境应限制为具体域名。
     * </p>
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        // 允许的前端域名
        configuration.setAllowedOrigins(List.of(
                "http://localhost:3000",
                "http://localhost:8080",
                "http://127.0.0.1:5500"
        ));
        // 允许的 HTTP 方法
        configuration.setAllowedMethods(Arrays.asList(
                "GET", "POST", "PUT", "DELETE", "OPTIONS"));
        // 允许的请求头
        configuration.setAllowedHeaders(List.of("*"));
        // 允许携带凭证（Cookie / Authorization）
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
