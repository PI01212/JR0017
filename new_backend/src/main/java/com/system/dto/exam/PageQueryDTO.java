package com.system.dto.exam;

import lombok.Data;

/**
 * 通用分页查询 DTO
 */
@Data
public class PageQueryDTO {
    private Integer pageNum = 1;
    private Integer pageSize = 10;

    // 可选筛选条件
    private Long subjectId;
    private Integer status;
    private String keyword; // 标题关键词
}