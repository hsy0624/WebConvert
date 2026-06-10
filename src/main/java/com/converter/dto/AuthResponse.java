package com.converter.dto;

/**
 * 认证响应 DTO - 登录成功后返回 JWT Token 和用户信息
 */
public class AuthResponse {

    private String token;
    private String type = "Bearer";
    private String username;

    public AuthResponse() {}

    public AuthResponse(String token, String username) {
        this.token = token;
        this.type = "Bearer";
        this.username = username;
    }

    public AuthResponse(String token, String type, String username) {
        this.token = token;
        this.type = type;
        this.username = username;
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
}
