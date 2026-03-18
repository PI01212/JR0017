package com.system.vo.exam;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ExamRecordVo {
    private Long id;
    private String sessionTitle;
    private BigDecimal score;
    private Integer status;
    private Integer isPassed;
    private String submitTime;
}