package com.converter.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 音频格式转换服务
 * <p>
 * 支持 MP3、WAV、FLAC 三种格式互相转换。
 * 底层调用 FFmpeg 命令行工具执行转换，因此服务器需要安装 FFmpeg。
 * </p>
 *
 * <h3>FFmpeg 安装说明：</h3>
 * <ul>
 *   <li>Windows：下载 FFmpeg 并将 bin 目录加入 PATH，或在配置文件中指定完整路径</li>
 *   <li>Linux：sudo apt install ffmpeg</li>
 *   <li>macOS：brew install ffmpeg</li>
 * </ul>
 */
@Service
public class AudioConvertService {

    private static final Logger logger = LoggerFactory.getLogger(AudioConvertService.class);

    /** 支持的音频格式列表 */
    private static final Set<String> SUPPORTED_FORMATS = Set.of("mp3", "wav", "flac");

    /** FFmpeg 可执行文件路径 */
    @Value("${app.ffmpeg.path}")
    private String ffmpegPath;

    /** 输出文件目录 */
    @Value("${app.output.dir}")
    private String outputDir;

    /** 上传文件临时目录 */
    @Value("${app.upload.dir}")
    private String uploadDir;

    /** FFmpeg 转换超时时间（秒） */
    private static final int TIMEOUT_SECONDS = 120;

    /**
     * 转换音频格式
     * <p>
     * 处理流程：
     * 1. 验证目标格式是否支持
     * 2. 将上传文件保存到临时目录
     * 3. 构建 FFmpeg 命令并执行
     * 4. 读取转换后的文件为字节数组
     * 5. 清理临时文件
     * </p>
     *
     * @param file         上传的音频文件
     * @param targetFormat 目标格式（mp3/wav/flac）
     * @return 转换后的文件字节数组
     * @throws RuntimeException 不支持的格式或转换失败时抛出
     */
    public byte[] convertAudio(MultipartFile file, String targetFormat) {
        // 统一转为小写
        String format = targetFormat.toLowerCase().trim();

        // 验证目标格式
        if (!SUPPORTED_FORMATS.contains(format)) {
            throw new RuntimeException("不支持的音频格式: " + format +
                    "，支持: " + SUPPORTED_FORMATS);
        }

        Path inputFile = null;
        Path outputFile = null;

        try {
            // 确保目录存在
            Path uploadPath = Paths.get(uploadDir);
            Path outputPath = Paths.get(outputDir);
            Files.createDirectories(uploadPath);
            Files.createDirectories(outputPath);

            // 步骤1：保存上传文件到临时目录
            String originalExt = getFileExtension(file.getOriginalFilename());
            inputFile = uploadPath.resolve(UUID.randomUUID() + "." + originalExt);
            file.transferTo(inputFile.toFile());
            logger.info("临时文件已保存: {}", inputFile);

            // 步骤2：构建输出文件路径
            String outputFilename = UUID.randomUUID() + "." + format;
            outputFile = outputPath.resolve(outputFilename);

            // 步骤3：构建并执行 FFmpeg 命令
            // 命令格式: ffmpeg -i input.mp3 -y output.wav
            // -y 表示覆盖已有文件
            ProcessBuilder processBuilder = new ProcessBuilder(
                    ffmpegPath,
                    "-i", inputFile.toAbsolutePath().toString(),  // 输入文件
                    "-y",                                          // 覆盖输出文件
                    outputFile.toAbsolutePath().toString()         // 输出文件
            );

            // 合并错误流到标准输出（便于日志记录）
            processBuilder.redirectErrorStream(true);
            Process process = processBuilder.start();

            // 读取 FFmpeg 输出（防止缓冲区满导致阻塞）
            String ffmpegOutput = readProcessOutput(process);

            // 等待 FFmpeg 执行完成
            boolean completed = process.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS);

            if (!completed) {
                process.destroyForcibly();
                throw new RuntimeException("FFmpeg 转换超时（超过" + TIMEOUT_SECONDS + "秒）");
            }

            int exitCode = process.exitValue();
            if (exitCode != 0) {
                logger.error("FFmpeg 输出: {}", ffmpegOutput);
                throw new RuntimeException("FFmpeg 转换失败，退出码: " + exitCode);
            }

            logger.info("音频转换成功: {} -> {}", file.getOriginalFilename(), outputFilename);

            // 步骤4：读取转换结果
            byte[] result = Files.readAllBytes(outputFile);

            return result;

        } catch (RuntimeException e) {
            throw e;
        } catch (IOException e) {
            throw new RuntimeException("文件操作失败，请确认 FFmpeg 已安装: " + e.getMessage());
        } catch (Exception e) {
            logger.error("音频转换失败: {}", e.getMessage(), e);
            throw new RuntimeException("音频转换失败: " + e.getMessage());
        } finally {
            // 步骤5：清理临时文件
            cleanupFile(inputFile);
            cleanupFile(outputFile);
        }
    }

    /**
     * 获取支持的音频格式列表
     *
     * @return 支持的格式集合
     */
    public Set<String> getSupportedFormats() {
        return SUPPORTED_FORMATS;
    }

    /**
     * 读取 FFmpeg 进程的标准输出
     *
     * @param process FFmpeg 进程
     * @return 输出内容字符串
     * @throws IOException 读取异常
     */
    private String readProcessOutput(Process process) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
        }
        return sb.toString();
    }

    /**
     * 从文件名中提取扩展名
     *
     * @param filename 文件名
     * @return 扩展名（不含点），如果无扩展名返回 "unknown"
     */
    private String getFileExtension(String filename) {
        if (filename != null && filename.contains(".")) {
            return filename.substring(filename.lastIndexOf('.') + 1).toLowerCase();
        }
        return "unknown";
    }

    /**
     * 安全删除临时文件
     *
     * @param path 文件路径
     */
    private void cleanupFile(Path path) {
        if (path != null) {
            try {
                Files.deleteIfExists(path);
            } catch (IOException e) {
                logger.warn("清理临时文件失败: {}", path);
            }
        }
    }
}
