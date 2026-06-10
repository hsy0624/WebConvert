package com.converter.service;

import net.coobird.thumbnailator.Thumbnails;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

/**
 * 图片格式转换服务
 * <p>
 * 支持 PNG、JPG（JPEG）、WebP 三种格式互相转换。
 * 使用 Thumbnailator 库进行格式转换，WebP 格式依赖 webp-imageio 插件。
 * </p>
 */
@Service
public class ImageConvertService {

    private static final Logger logger = LoggerFactory.getLogger(ImageConvertService.class);

    /** 支持的图片格式列表 */
    private static final Set<String> SUPPORTED_FORMATS = Set.of("png", "jpg", "jpeg", "webp");

    /** 输出文件目录（从配置文件读取） */
    @Value("${app.output.dir}")
    private String outputDir;

    /**
     * 转换图片格式
     * <p>
     * 处理流程：
     * 1. 验证目标格式是否支持
     * 2. 读取上传的图片为 BufferedImage
     * 3. 使用 Thumbnailator 将图片写出为目标格式
     * 4. 返回转换后的文件字节数组
     * </p>
     *
     * @param file         上传的图片文件
     * @param targetFormat 目标格式（png/jpg/webp）
     * @return 转换后的文件字节数组
     * @throws RuntimeException 不支持的格式或转换失败时抛出
     */
    public byte[] convertImage(MultipartFile file, String targetFormat) {
        // 统一转为小写
        String format = targetFormat.toLowerCase().trim();

        // 验证目标格式
        if (!SUPPORTED_FORMATS.contains(format)) {
            throw new RuntimeException("不支持的图片格式: " + format +
                    "，支持: " + SUPPORTED_FORMATS);
        }

        try {
            // 确保输出目录存在
            Path outputPath = Paths.get(outputDir);
            if (!Files.exists(outputPath)) {
                Files.createDirectories(outputPath);
            }

            // 读取上传的图片到 BufferedImage
            BufferedImage image = ImageIO.read(file.getInputStream());
            if (image == null) {
                throw new RuntimeException("无法读取图片文件，请确认文件格式正确");
            }

            // JPG 不支持 Alpha 通道，如果有透明通道需要转为白色背景
            if ("jpg".equals(format) || "jpeg".equals(format)) {
                image = removeAlphaChannel(image);
            }

            // 生成输出文件名
            String outputFilename = UUID.randomUUID() + "." + format;
            Path outputFile = outputPath.resolve(outputFilename);

            // 使用 Thumbnailator 进行格式转换
            // outputFormat 指定输出格式，scale(1.0) 保持原始大小
            Thumbnails.of(image)
                    .scale(1.0)                          // 保持原始尺寸
                    .outputFormat(format)                // 设置目标格式
                    .toFile(outputFile.toFile());        // 输出到文件

            logger.info("图片转换成功: {} -> {}", file.getOriginalFilename(), outputFilename);

            // 读取转换后的文件为字节数组
            byte[] result = Files.readAllBytes(outputFile);

            // 清理临时文件
            Files.deleteIfExists(outputFile);

            return result;

        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            logger.error("图片转换失败: {}", e.getMessage(), e);
            throw new RuntimeException("图片转换失败: " + e.getMessage());
        }
    }

    /**
     * 获取支持的图片格式列表
     *
     * @return 支持的格式集合
     */
    public Set<String> getSupportedFormats() {
        return SUPPORTED_FORMATS;
    }

    /**
     * 去除图片的 Alpha 透明通道（JPG 不支持透明）
     * <p>
     * 将透明区域填充为白色背景，防止转 JPG 后出现黑色区域。
     * </p>
     *
     * @param source 原始 BufferedImage（可能含 Alpha 通道）
     * @return 不含 Alpha 通道的 BufferedImage
     */
    private BufferedImage removeAlphaChannel(BufferedImage source) {
        // 如果原图没有 Alpha 通道，直接返回
        if (source.getType() != BufferedImage.TYPE_INT_ARGB &&
                source.getType() != BufferedImage.TYPE_INT_ARGB_PRE) {
            return source;
        }

        // 创建白色背景的 RGB 图片
        BufferedImage target = new BufferedImage(
                source.getWidth(), source.getHeight(), BufferedImage.TYPE_INT_RGB);
        target.createGraphics().drawImage(source, 0, 0, java.awt.Color.WHITE, null);

        return target;
    }
}
