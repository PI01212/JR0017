package com.system.vo.exam;

import com.system.entity.Question;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 试卷详情视图对象 (View Object)
 * 包含试卷基础信息和关联的题目列表
 */
@Data
public class ExamPaperVo {

    /**
     * 试卷ID
     */
    private Long id;

    /**
     * 试卷标题
     */
    private String title;

    /**
     * 总分
     */
    private Double totalScore;

    /**
     * 及格分数
     */
    private Double passScore;

    /**
     * 考试时长 (分钟)
     */
    private Integer durationMinutes;

    /**
     * 状态 (0-草稿, 1-发布, 2-归档)
     */
    private Integer status;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;

    /**
     * 关联的题目列表
     */
    private List<Question> questions;

    // 可选：也可以为 Question 创建一个更精简的 VO，例如 QuestionVo
    // private List<QuestionVo> questions;
}