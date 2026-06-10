package com.converter.service;

import com.converter.entity.ConversionRecord;
import com.converter.repository.ConversionRecordRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 转换记录服务
 * <p>
 * 负责保存和查询用户的格式转换历史记录。
 * 每次转换操作（成功或失败）都会记录到数据库。
 * </p>
 */
@Service
public class ConversionRecordService {

    private final ConversionRecordRepository recordRepository;

    /**
     * 构造注入 Repository
     *
     * @param recordRepository 转换记录数据访问层
     */
    public ConversionRecordService(ConversionRecordRepository recordRepository) {
        this.recordRepository = recordRepository;
    }

    /**
     * 保存成功的转换记录
     *
     * @param userId          用户ID
     * @param username        用户名
     * @param convertType     转换类型：IMAGE 或 AUDIO
     * @param originalFilename 原始文件名
     * @param sourceFormat    原始格式
     * @param targetFormat    目标格式
     * @param fileSize        文件大小（字节）
     * @return 保存后的记录实体
     */
    @Transactional
    public ConversionRecord saveSuccessRecord(Long userId, String username,
                                              String convertType,
                                              String originalFilename,
                                              String sourceFormat,
                                              String targetFormat,
                                              Long fileSize) {
        ConversionRecord record = ConversionRecord.builder()
                .userId(userId)
                .username(username)
                .convertType(convertType)
                .originalFilename(originalFilename)
                .sourceFormat(sourceFormat)
                .targetFormat(targetFormat)
                .fileSize(fileSize)
                .status("SUCCESS")
                .build();

        return recordRepository.save(record);
    }

    /**
     * 保存失败的转换记录
     *
     * @param userId          用户ID
     * @param username        用户名
     * @param convertType     转换类型
     * @param originalFilename 原始文件名
     * @param sourceFormat    原始格式
     * @param targetFormat    目标格式
     * @param errorMessage    错误信息
     * @return 保存后的记录实体
     */
    @Transactional
    public ConversionRecord saveFailedRecord(Long userId, String username,
                                             String convertType,
                                             String originalFilename,
                                             String sourceFormat,
                                             String targetFormat,
                                             String errorMessage) {
        ConversionRecord record = ConversionRecord.builder()
                .userId(userId)
                .username(username)
                .convertType(convertType)
                .originalFilename(originalFilename)
                .sourceFormat(sourceFormat)
                .targetFormat(targetFormat)
                .status("FAILED")
                .errorMessage(errorMessage)
                .build();

        return recordRepository.save(record);
    }

    /**
     * 分页查询用户的转换记录
     *
     * @param userId 用户ID
     * @param page   页码（从0开始）
     * @param size   每页条数
     * @return 分页结果
     */
    @Transactional(readOnly = true)
    public Page<ConversionRecord> getUserRecords(Long userId, int page, int size) {
        return recordRepository.findByUserIdOrderByCreatedAtDesc(
                userId, PageRequest.of(page, size));
    }

    /**
     * 按类型分页查询用户的转换记录
     *
     * @param userId      用户ID
     * @param convertType 转换类型：IMAGE 或 AUDIO
     * @param page        页码（从0开始）
     * @param size        每页条数
     * @return 分页结果
     */
    @Transactional(readOnly = true)
    public Page<ConversionRecord> getUserRecordsByType(Long userId, String convertType,
                                                       int page, int size) {
        return recordRepository.findByUserIdAndConvertTypeOrderByCreatedAtDesc(
                userId, convertType, PageRequest.of(page, size));
    }

    /**
     * 统计用户的转换总次数
     *
     * @param userId 用户ID
     * @return 转换次数
     */
    @Transactional(readOnly = true)
    public long getConversionCount(Long userId) {
        return recordRepository.countByUserId(userId);
    }
}
