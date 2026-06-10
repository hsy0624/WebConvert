package com.converter.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * 用户实体类
 * <p>
 * 映射到 sys_user 表，存储用户基本信息。
 * 密码使用 BCrypt 加密存储，保证安全性。
 * </p>
 */
@Entity
@Table(name = "sys_user")
public class User {

    /** 主键，自增ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 用户名，唯一，不可为空，最长50字符 */
    @Column(nullable = false, unique = true, length = 50)
    private String username;

    /** 密码（BCrypt 加密后的密文），不可为空 */
    @Column(nullable = false)
    private String password;

    /** 邮箱，唯一，可为空 */
    @Column(unique = true, length = 100)
    private String email;

    /** 账户创建时间 */
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    /** 账户状态：true=启用, false=禁用 */
    @Column(nullable = false)
    private Boolean enabled = true;

    public User() {}

    /** 实体持久化前自动设置创建时间 */
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    // ===== Getter / Setter =====

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public Boolean getEnabled() { return enabled; }
    public void setEnabled(Boolean enabled) { this.enabled = enabled; }

    // ===== Builder 模式 =====

    public static UserBuilder builder() { return new UserBuilder(); }

    public static class UserBuilder {
        private final User user = new User();
        public UserBuilder id(Long id) { user.id = id; return this; }
        public UserBuilder username(String username) { user.username = username; return this; }
        public UserBuilder password(String password) { user.password = password; return this; }
        public UserBuilder email(String email) { user.email = email; return this; }
        public UserBuilder enabled(Boolean enabled) { user.enabled = enabled; return this; }
        public User build() { return user; }
    }
}
