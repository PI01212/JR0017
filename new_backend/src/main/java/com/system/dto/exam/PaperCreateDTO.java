package com.system.dto.exam;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;


@Data
public class PaperCreateDTO {
    private String title;
    private Long subjectId;
    private BigDecimal totalScore;
    private BigDecimal passScore;
    private Integer durationMinutes;
    private Integer status; // 0-草稿，1-发布，2-归档

    // 核心：组卷时需要传入的题目ID列表
    private List<Long> questionIds;
}