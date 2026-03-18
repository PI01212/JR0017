package com.system.dto.exam;

import lombok.Data;

import java.math.BigDecimal;

// 更新试卷中题目的DTO
@Data
public class PaperUpdateQuestionDTO {
    private Long id; // 关联表ID
    private Long paperId;
    private Long questionId;
    private BigDecimal score; // 可选：新分数
    private Integer orderNum; // 可选：新序号
}
