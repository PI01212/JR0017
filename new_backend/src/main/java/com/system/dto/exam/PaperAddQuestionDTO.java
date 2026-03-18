package com.system.dto.exam;

import lombok.Data;

import java.math.BigDecimal;

// 添加题目到试卷的DTO
@Data
public class PaperAddQuestionDTO {
    private Long questionId;
    private BigDecimal score; // 可选：在试卷中为此题设置的分数
}