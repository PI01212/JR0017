package com.system.vo.exam;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

// 返回试卷题目详情的VO
@Data
public class PaperQuestionDetailVO {
    private Long relId; // 关联表ID
    private Long paperId;
    private Long questionId;
    private String questionContent;
    private Integer questionType;
    private BigDecimal questionScore; // 题目原始分数
    private BigDecimal assignedScore; // 在试卷中分配的分数
    private Integer orderNum; // 在试卷中的序号
    private String options;
    private String answer;
    private String analysis;
    private Date createdAt;
    private Date updatedAt;
}