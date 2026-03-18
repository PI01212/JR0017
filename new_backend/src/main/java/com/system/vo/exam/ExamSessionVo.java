package com.system.vo.exam;

import lombok.Data;

import java.util.Date;

@Data
public class ExamSessionVo {
    private Long id;
    private String title;
    private Date startTime;
    private Date endTime;
    private Integer durationMinutes;
    private String paperTitle;
    // 新增字段
    private Integer status;      // 0:未开始，1:进行中，2:已结束
    private String statusDesc;   // "未开始", "进行中", "已结束"

}