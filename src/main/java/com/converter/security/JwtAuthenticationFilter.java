package com.converter.security;

import com.converter.service.CustomUserDetailsService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JWT 认证过滤器
 * <p>
 * 在每次请求中拦截，从 Authorization 请求头提取 JWT Token，
 * 验证有效后将用户认证信息放入 Spring Security 上下文。
 * 继承 OncePerRequestFilter 保证每个请求只执行一次。
 * </p>
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private final JwtTokenProvider tokenProvider;
    private final CustomUserDetailsService userDetailsService;

    /**
     * 构造注入依赖
     *
     * @param tokenProvider      JWT 工具类
     * @param userDetailsService 用户详情服务
     */
    public JwtAuthenticationFilter(JwtTokenProvider tokenProvider,
                                   CustomUserDetailsService userDetailsService) {
        this.tokenProvider = tokenProvider;
        this.userDetailsService = userDetailsService;
    }

    /**
     * 核心过滤逻辑：提取 Token → 验证 → 设置认证信息
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {
        try {
            // 步骤1：从请求头提取 JWT
            String jwt = getJwtFromRequest(request);

            // 步骤2：验证 Token 有效性
            if (StringUtils.hasText(jwt) && tokenProvider.validateToken(jwt)) {
                // 步骤3：从 Token 获取用户名
                String username = tokenProvider.getUsernameFromToken(jwt);

                // 步骤4：加载用户详情（包含权限信息）
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                // 步骤5：创建认证令牌并设置到 SecurityContext
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                userDetails, null, userDetails.getAuthorities());
                authentication.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request));

                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        } catch (Exception ex) {
            logger.error("无法设置用户认证信息: {}", ex.getMessage());
        }

        // 继续执行下一个过滤器
        filterChain.doFilter(request, response);
    }

    /**
     * 从 HTTP 请求头中提取 JWT Token
     * <p>
     * 期望的格式：Authorization: Bearer xxxxx
     * </p>
     *
     * @param request HTTP 请求
     * @return JWT 字符串，如不存在返回 null
     */
    private String getJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        // 检查是否以 "Bearer " 开头
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7); // 截取 "Bearer " 之后的部分
        }
        return null;
    }
}
