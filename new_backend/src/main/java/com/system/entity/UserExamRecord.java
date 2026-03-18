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
@TableName("user_exam_record")
public class UserExamRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long sessionId;
    private Long paperId;
    private BigDecimal score;
    private Integer status; // 0-未开始，1-考试中，2-已提交，3-判卷完成
    private Date startTime;
    private Date submitTime;
    private Integer usedSeconds;
    private Integer attemptNumber;
    private Integer isPassed; // 1-是，0-否
    private Date createdAt;
    private Date updatedAt;
}