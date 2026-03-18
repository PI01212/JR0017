package com.system.dto.exam;

import lombok.Data;

/**
 * 科目查询 DTO (Data Transfer Object)
 * 用于接收查询科目列表的请求参数
 */
@Data
public class SubjectQueryDTO {

    /**
     * 页码 (默认为 1)
     */
    private Integer pageNum = 1;

    /**
     * 页面大小 (默认为 10)
     */
    private Integer pageSize = 10;

    /**
     * 激活状态筛选 (可选, 1-激活, 0-停用)
     */
    private Integer isActive;

    /**
     * 名称或代码关键字筛选 (可选)
     */
    private String keyword;
}