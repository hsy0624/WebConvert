package com.converter.service;

import com.converter.entity.User;
import com.converter.repository.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;

/**
 * 自定义用户详情服务
 * <p>
 * 实现 Spring Security 的 UserDetailsService 接口，
 * 从数据库加载用户信息供认证管理器使用。
 * </p>
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    /**
     * 构造注入 UserRepository
     *
     * @param userRepository 用户数据访问层
     */
    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * 根据用户名加载用户详情
     * <p>
     * Spring Security 在认证过程中会调用此方法获取用户信息，
     * 包括用户名、密码和权限列表。
     * </p>
     *
     * @param username 用户名
     * @return UserDetails Spring Security 用户详情对象
     * @throws UsernameNotFoundException 用户不存在时抛出
     */
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 从数据库查询用户
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "用户不存在: " + username));

        // 构建 Spring Security 的 UserDetails 对象
        // 默认赋予 ROLE_USER 权限
        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),       // 用户名
                user.getPassword(),       // 加密后的密码
                user.getEnabled(),        // 账户是否启用
                true,                     // 账户是否未过期
                true,                     // 凭证是否未过期
                true,                     // 账户是否未锁定
                Collections.singletonList(
                        new SimpleGrantedAuthority("ROLE_USER")) // 权限列表
        );
    }
}
