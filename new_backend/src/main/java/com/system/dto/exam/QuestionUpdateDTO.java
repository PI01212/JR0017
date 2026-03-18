package com.system.dto.exam;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 题目更新 DTO
 */
@Data
public class QuestionUpdateDTO {

    private Long id; // 题目ID，必填

    private String content; // 题目内容，可选更新

    private Integer type; // 题目类型 (Integer)，可选更新

    private String options; // 选项JSON字符串，可选更新

    private BigDecimal score; // 分值 (BigDecimal)，可选更新

    private String answer; // 答案JSON字符串，可选更新

    private Long subjectId; // 科目ID，可选更新

    private Integer difficulty; // 难度，可选更新
}