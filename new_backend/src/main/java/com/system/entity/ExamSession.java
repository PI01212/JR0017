package com.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("exam_session")
public class ExamSession {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long paperId;
    private String title;
    private Date startTime;
    private Date endTime;
    private Integer durationMinutes;
    private Integer maxAttempts;
    private Integer isPublic; // 1-公开，0-私有
    private Integer status; // 0-未开始，1-进行中，2-已结束，3-已取消
    private Date createdAt;
}
