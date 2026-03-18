package com.system.dto.exam;

import lombok.Data;

@Data
public class PaperUpdateDTO {
    private Long id;
    private String title;
    private Double passScore;
    private Integer durationMinutes;
    private Integer status; // 0-草稿，1-发布，2-归档
    // 注意：组卷关系通常不直接通过更新主表修改，若需修改题目关联，建议单独接口或重新组卷
    // 这里仅支持修改基本信息
}