package com.converter.controller;

import com.converter.dto.ApiResponse;
import com.converter.entity.ConversionRecord;
import com.converter.entity.User;
import com.converter.repository.UserRepository;
import com.converter.service.ConversionRecordService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 转换记录控制器
 * <p>
 * 提供用户转换历史记录的查询接口。
 * 支持分页查询、按类型过滤、统计转换次数。
 * </p>
 *
 * <h3>接口列表：</h3>
 * <ul>
 *   <li>GET /api/records          - 分页查询当前用户的转换记录</li>
 *   <li>GET /api/records/type     - 按类型查询转换记录</li>
 *   <li>GET /api/records/count    - 获取转换总次数</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/records")
public class ConversionRecordController {

    private final ConversionRecordService recordService;
    private final UserRepository userRepository;

    /**
     * 构造注入依赖
     *
     * @param recordService    转换记录服务
     * @param userRepository   用户仓库
     */
    public ConversionRecordController(ConversionRecordService recordService,
                                      UserRepository userRepository) {
        this.recordService = recordService;
        this.userRepository = userRepository;
    }

    /**
     * 分页查询当前用户的所有转换记录
     * <p>
     * 按创建时间倒序排列（最新的在前）。
     * </p>
     *
     * @param page           页码（从0开始，默认0）
     * @param size           每页条数（默认10）
     * @param authentication 当前认证用户
     * @return 分页记录列表
     *
     * <pre>
     * 请求示例：
     * GET /api/records?page=0&size=10
     * Authorization: Bearer {token}
     * </pre>
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Page<ConversionRecord>>> getRecords(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication) {

        Long userId = getUserId(authentication);
        if (userId == null) {
            return ResponseEntity.status(404).body(
                    ApiResponse.error(404, "用户不存在"));
        }

        Page<ConversionRecord> records =
                recordService.getUserRecords(userId, page, size);

        return ResponseEntity.ok(ApiResponse.success(records));
    }

    /**
     * 按转换类型查询记录
     * <p>
     * 可以只查询图片（IMAGE）或音频（AUDIO）的转换记录。
     * </p>
     *
     * @param type           转换类型：IMAGE 或 AUDIO
     * @param page           页码
     * @param size           每页条数
     * @param authentication 当前认证用户
     * @return 分页记录列表
     *
     * <pre>
     * 请求示例：
     * GET /api/records/type?type=IMAGE&page=0&size=10
     * Authorization: Bearer {token}
     * </pre>
     */
    @GetMapping("/type")
    public ResponseEntity<ApiResponse<Page<ConversionRecord>>> getRecordsByType(
            @RequestParam String type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication) {

        Long userId = getUserId(authentication);
        if (userId == null) {
            return ResponseEntity.status(404).body(
                    ApiResponse.error(404, "用户不存在"));
        }

        Page<ConversionRecord> records =
                recordService.getUserRecordsByType(userId, type.toUpperCase(), page, size);

        return ResponseEntity.ok(ApiResponse.success(records));
    }

    /**
     * 获取当前用户的转换总次数
     *
     * @param authentication 当前认证用户
     * @return 转换次数
     *
     * <pre>
     * 请求示例：
     * GET /api/records/count
     * Authorization: Bearer {token}
     * </pre>
     */
    @GetMapping("/count")
    public ResponseEntity<ApiResponse<Map<String, Long>>> getConversionCount(
            Authentication authentication) {

        Long userId = getUserId(authentication);
        if (userId == null) {
            return ResponseEntity.status(404).body(
                    ApiResponse.error(404, "用户不存在"));
        }

        long count = recordService.getConversionCount(userId);
        Map<String, Long> result = new HashMap<>();
        result.put("count", count);

        return ResponseEntity.ok(ApiResponse.success(result));
    }

    /**
     * 从认证信息中获取用户ID
     *
     * @param authentication 认证对象
     * @return 用户ID，用户不存在返回 null
     */
    private Long getUserId(Authentication authentication) {
        String username = authentication.getName();
        return userRepository.findByUsername(username)
                .map(User::getId)
                .orElse(null);
    }
}
