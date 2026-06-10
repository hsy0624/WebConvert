package com.converter.repository;

import com.converter.entity.ConversionRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * 转换记录数据访问层
 * <p>
 * 提供转换记录的查询方法，支持按用户ID分页查询。
 * </p>
 */
@Repository
public interface ConversionRecordRepository extends JpaRepository<ConversionRecord, Long> {

    /**
     * 根据用户ID分页查询转换记录（按创建时间倒序）
     *
     * @param userId   用户ID
     * @param pageable 分页参数（页码、每页条数、排序）
     * @return 分页结果
     */
    Page<ConversionRecord> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    /**
     * 根据用户ID和转换类型分页查询
     *
     * @param userId      用户ID
     * @param convertType 转换类型：IMAGE 或 AUDIO
     * @param pageable    分页参数
     * @return 分页结果
     */
    Page<ConversionRecord> findByUserIdAndConvertTypeOrderByCreatedAtDesc(
            Long userId, String convertType, Pageable pageable);

    /**
     * 统计某用户的转换次数
     *
     * @param userId 用户ID
     * @return 转换记录总数
     */
    long countByUserId(Long userId);
}
