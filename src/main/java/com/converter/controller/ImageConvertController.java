package com.converter.controller;

import com.converter.dto.ApiResponse;
import com.converter.entity.User;
import com.converter.repository.UserRepository;
import com.converter.service.ConversionRecordService;
import com.converter.service.ImageConvertService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;
import java.util.Set;

/**
 * 图片格式转换控制器
 * <p>
 * 提供图片上传和格式转换的 RESTful API。
 * 需要用户登录后携带 JWT Token 访问。
 * </p>
 *
 * <h3>接口列表：</h3>
 * <ul>
 *   <li>POST /api/image/convert     - 上传图片并转换格式</li>
 *   <li>GET  /api/image/formats     - 获取支持的图片格式列表</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/image")
public class ImageConvertController {

    private static final Logger logger = LoggerFactory.getLogger(ImageConvertController.class);

    private final ImageConvertService imageConvertService;
    private final ConversionRecordService recordService;
    private final UserRepository userRepository;

    /**
     * 构造注入依赖
     *
     * @param imageConvertService 图片转换服务
     * @param recordService       转换记录服务
     * @param userRepository      用户仓库
     */
    public ImageConvertController(ImageConvertService imageConvertService,
                                  ConversionRecordService recordService,
                                  UserRepository userRepository) {
        this.imageConvertService = imageConvertService;
        this.recordService = recordService;
        this.userRepository = userRepository;
    }

    /**
     * 图片格式转换接口
     * <p>
     * 前端通过 multipart/form-data 上传图片文件，并指定目标格式。
     * 转换成功后返回转换后的文件（Content-Disposition: attachment 触发浏览器下载）。
     * 同时保存转换记录到数据库。
     * </p>
     *
     * @param file         上传的图片文件（@RequestParam 对应表单字段名）
     * @param targetFormat 目标格式，如 "png"、"jpg"、"webp"
     * @param authentication Spring Security 自动注入的当前认证用户
     * @return 转换后的图片文件（二进制流）
     *
     * <pre>
     * 请求示例（FormData）：
     * POST /api/image/convert?targetFormat=webp
     * Content-Type: multipart/form-data
     * Authorization: Bearer {token}
     * Body: file=（选择图片文件）
     * </pre>
     */
    @PostMapping("/convert")
    public ResponseEntity<?> convertImage(
            @RequestParam("file") MultipartFile file,
            @RequestParam("targetFormat") String targetFormat,
            Authentication authentication) {

        // 获取当前登录用户名和ID
        String username = authentication.getName();
        User user = userRepository.findByUsername(username).orElse(null);
        Long userId = user != null ? user.getId() : 0L;

        // 提取原始文件扩展名作为源格式
        String sourceFormat = getFileExtension(file.getOriginalFilename());

        try {
            // 执行图片格式转换
            byte[] convertedBytes = imageConvertService.convertImage(file, targetFormat);

            // 保存成功记录到数据库
            recordService.saveSuccessRecord(
                    userId, username, "IMAGE",
                    file.getOriginalFilename(),
                    sourceFormat, targetFormat,
                    file.getSize());

            // 构建下载文件名
            String downloadFilename = "converted_" +
                    removeExtension(file.getOriginalFilename()) + "." + targetFormat.toLowerCase();

            // 设置响应头：触发浏览器下载
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDisposition(
                    ContentDisposition.attachment().filename(downloadFilename).build());
            headers.setContentLength(convertedBytes.length);

            return new ResponseEntity<>(convertedBytes, headers, HttpStatus.OK);

        } catch (Exception e) {
            logger.error("图片转换失败: {}", e.getMessage());

            // 保存失败记录
            recordService.saveFailedRecord(
                    userId, username, "IMAGE",
                    file.getOriginalFilename(),
                    sourceFormat, targetFormat,
                    e.getMessage());

            return ResponseEntity.badRequest().body(
                    ApiResponse.serverError("图片转换失败: " + e.getMessage()));
        }
    }

    /**
     * 获取支持的图片格式列表
     *
     * @return 格式列表 JSON
     */
    @GetMapping("/formats")
    public ResponseEntity<ApiResponse<Set<String>>> getFormats() {
        return ResponseEntity.ok(
                ApiResponse.success(imageConvertService.getSupportedFormats()));
    }

    /**
     * 从文件名中提取扩展名
     */
    private String getFileExtension(String filename) {
        if (filename != null && filename.contains(".")) {
            return filename.substring(filename.lastIndexOf('.') + 1).toLowerCase();
        }
        return "unknown";
    }

    /**
     * 去除文件名中的扩展名
     */
    private String removeExtension(String filename) {
        if (filename != null && filename.contains(".")) {
            return filename.substring(0, filename.lastIndexOf('.'));
        }
        return filename;
    }
}
