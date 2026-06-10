package com.converter.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * 格式转换记录实体类
 * <p>
 * 映射到 conversion_record 表，记录每次格式转换的详细信息。
 * </p>
 */
@Entity
@Table(name = "conversion_record")
public class ConversionRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "username", length = 50)
    private String username;

    @Column(name = "convert_type", nullable = false, length = 20)
    private String convertType;

    @Column(name = "original_filename", nullable = false, length = 255)
    private String originalFilename;

    @Column(name = "source_format", nullable = false, length = 20)
    private String sourceFormat;

    @Column(name = "target_format", nullable = false, length = 20)
    private String targetFormat;

    @Column(name = "file_size")
    private Long fileSize;

    @Column(name = "status", nullable = false, length = 20)
    private String status;

    @Column(name = "error_message", length = 500)
    private String errorMessage;

    @Column(name = "output_path", length = 500)
    private String outputPath;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    public ConversionRecord() {}

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    // ===== Getter / Setter =====

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getConvertType() { return convertType; }
    public void setConvertType(String convertType) { this.convertType = convertType; }

    public String getOriginalFilename() { return originalFilename; }
    public void setOriginalFilename(String originalFilename) { this.originalFilename = originalFilename; }

    public String getSourceFormat() { return sourceFormat; }
    public void setSourceFormat(String sourceFormat) { this.sourceFormat = sourceFormat; }

    public String getTargetFormat() { return targetFormat; }
    public void setTargetFormat(String targetFormat) { this.targetFormat = targetFormat; }

    public Long getFileSize() { return fileSize; }
    public void setFileSize(Long fileSize) { this.fileSize = fileSize; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }

    public String getOutputPath() { return outputPath; }
    public void setOutputPath(String outputPath) { this.outputPath = outputPath; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    // ===== Builder 模式 =====

    public static ConversionRecordBuilder builder() { return new ConversionRecordBuilder(); }

    public static class ConversionRecordBuilder {
        private final ConversionRecord r = new ConversionRecord();
        public ConversionRecordBuilder id(Long id) { r.id = id; return this; }
        public ConversionRecordBuilder userId(Long userId) { r.userId = userId; return this; }
        public ConversionRecordBuilder username(String username) { r.username = username; return this; }
        public ConversionRecordBuilder convertType(String convertType) { r.convertType = convertType; return this; }
        public ConversionRecordBuilder originalFilename(String originalFilename) { r.originalFilename = originalFilename; return this; }
        public ConversionRecordBuilder sourceFormat(String sourceFormat) { r.sourceFormat = sourceFormat; return this; }
        public ConversionRecordBuilder targetFormat(String targetFormat) { r.targetFormat = targetFormat; return this; }
        public ConversionRecordBuilder fileSize(Long fileSize) { r.fileSize = fileSize; return this; }
        public ConversionRecordBuilder status(String status) { r.status = status; return this; }
        public ConversionRecordBuilder errorMessage(String errorMessage) { r.errorMessage = errorMessage; return this; }
        public ConversionRecordBuilder outputPath(String outputPath) { r.outputPath = outputPath; return this; }
        public ConversionRecord build() { return r; }
    }
}
