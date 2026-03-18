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
@TableName("question")
public class Question {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long subjectId;
    private Integer type; // 1-单选，2-多选，3-判断，4-填空，5-简答
    private String content;
    private String options; // JSON字符串
    private String answer;
    private BigDecimal score;
    private Integer difficulty;
    private String analysis;
    private Date createdAt;
    private Date updatedAt;
}