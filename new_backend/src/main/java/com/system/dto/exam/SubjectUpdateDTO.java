package com.system.dto.exam;
import lombok.Data;

/**
 * 科目更新 DTO (Data Transfer Object)
 * 用于接收更新科目信息的请求参数
 */
@Data
public class SubjectUpdateDTO {

    /**
     * 科目ID (必填，用于定位要更新的记录)
     */
    private Long id;

    /**
     * 科目名称 (必填)
     */
    private String name;

    /**
     * 科目代码 (可选)
     */
    private String code;

    /**
     * 科目描述 (可选)
     */
    private String description;

    /**
     * 激活状态 (可选, 1-激活, 0-停用)
     */
    private Integer isActive;
}