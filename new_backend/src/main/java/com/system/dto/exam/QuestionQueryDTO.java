package com.system.dto.exam;

import lombok.Data;

/**
 * 题目查询 DTO
 */
@Data
public class QuestionQueryDTO {

    private Integer pageNum = 1; // 页码
    private Integer pageSize = 10; // 页面大小
    private String keyword; // 内容或选项关键字
    private Integer  type; // 题目类型筛选
    private Long subjectId; // 科目ID筛选
    private Integer difficulty; // 难度筛选
}