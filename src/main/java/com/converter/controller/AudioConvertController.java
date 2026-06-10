package com.converter.controller;

import com.converter.dto.ApiResponse;
import com.converter.entity.User;
import com.converter.repository.UserRepository;
import com.converter.service.AudioConvertService;
import com.converter.service.ConversionRecordService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Set;

/**
 * 音频格式转换控制器
 * <p>
 * 提供音频上传和格式转换的 RESTful API。
 * 底层使用 FFmpeg 进行转换，需确保服务器已安装 FFmpeg。
 * </p>
 *
 * <h3>接口列表：</h3>
 * <ul>
 *   <li>POST /api/audio/convert - 上传音频并转换格式</li>
 *   <li>GET  /api/audio/formats - 获取支持的音频格式列表</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/audio")
public class AudioConvertController {

    private static final Logger logger = LoggerFactory.getLogger(AudioConvertController.class);

    private final AudioConvertService audioConvertService;
    private final ConversionRecordService recordService;
    private final UserRepository userRepository;

    /**
     * 构造注入依赖
     *
     * @param audioConvertService 音频转换服务
     * @param recordService       转换记录服务
     * @param userRepository      用户仓库
     */
    public AudioConvertController(AudioConvertService audioConvertService,
                                  ConversionRecordService recordService,
                                  UserRepository userRepository) {
        this.audioConvertService = audioConvertService;
        this.recordService = recordService;
        this.userRepository = userRepository;
    }

    /**
     * 音频格式转换接口
     * <p>
     * 前端通过 multipart/form-data 上传音频文件，并指定目标格式。
     * 转换成功后返回转换后的文件供下载。
     * </p>
     *
     * @param file         上传的音频文件
     * @param targetFormat 目标格式（mp3/wav/flac）
     * @param authentication 当前认证用户（Spring Security 自动注入）
     * @return 转换后的音频文件（二进制流）
     *
     * <pre>
     * 请求示例（FormData）：
     * POST /api/audio/convert?targetFormat=flac
     * Content-Type: multipart/form-data
     * Authorization: Bearer {token}
     * Body: file=（选择音频文件）
     * </pre>
     */
    @PostMapping("/convert")
    public ResponseEntity<?> convertAudio(
            @RequestParam("file") MultipartFile file,
            @RequestParam("targetFormat") String targetFormat,
            Authentication authentication) {

        // 获取当前登录用户信息
        String username = authentication.getName();
        User user = userRepository.findByUsername(username).orElse(null);
        Long userId = user != null ? user.getId() : 0L;

        // 提取源格式
        String sourceFormat = getFileExtension(file.getOriginalFilename());

        try {
            // 执行音频格式转换
            byte[] convertedBytes = audioConvertService.convertAudio(file, targetFormat);

            // 保存成功记录
            recordService.saveSuccessRecord(
                    userId, username, "AUDIO",
                    file.getOriginalFilename(),
                    sourceFormat, targetFormat,
                    file.getSize());

            // 构建下载文件名
            String downloadFilename = "converted_" +
                    removeExtension(file.getOriginalFilename()) + "." + targetFormat.toLowerCase();

            // 设置响应头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDisposition(
                    ContentDisposition.attachment().filename(downloadFilename).build());
            headers.setContentLength(convertedBytes.length);

            return new ResponseEntity<>(convertedBytes, headers, HttpStatus.OK);

        } catch (Exception e) {
            logger.error("音频转换失败: {}", e.getMessage());

            // 保存失败记录
            recordService.saveFailedRecord(
                    userId, username, "AUDIO",
                    file.getOriginalFilename(),
                    sourceFormat, targetFormat,
                    e.getMessage());

            return ResponseEntity.badRequest().body(
                    ApiResponse.serverError("音频转换失败: " + e.getMessage()));
        }
    }

    /**
     * 获取支持的音频格式列表
     *
     * @return 格式列表 JSON
     */
    @GetMapping("/formats")
    public ResponseEntity<ApiResponse<Set<String>>> getFormats() {
        return ResponseEntity.ok(
                ApiResponse.success(audioConvertService.getSupportedFormats()));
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
