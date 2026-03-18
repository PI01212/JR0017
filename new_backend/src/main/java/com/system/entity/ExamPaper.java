package com.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("exam_paper")
public class ExamPaper {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private Long subjectId;
    private BigDecimal totalScore;
    private BigDecimal passScore;
    private Integer durationMinutes;
    private Integer questionCount;
    private Integer status; // 0-草稿，1-发布，2-归档
    private Long createdBy;
    private Date createdAt;
}