package com.converter.repository;

import com.converter.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 用户数据访问层
 * <p>
 * 继承 JpaRepository，自动拥有基础 CRUD 操作。
 * 自定义方法通过方法命名规则自动生成 SQL 查询。
 * </p>
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * 根据用户名查找用户
     *
     * @param username 用户名
     * @return Optional<User> 可能为空（用户不存在时）
     */
    Optional<User> findByUsername(String username);

    /**
     * 检查用户名是否已存在
     *
     * @param username 用户名
     * @return true=已存在, false=不存在
     */
    boolean existsByUsername(String username);

    /**
     * 检查邮箱是否已被注册
     *
     * @param email 邮箱
     * @return true=已存在, false=不存在
     */
    boolean existsByEmail(String email);
}
