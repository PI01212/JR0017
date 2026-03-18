package com.system.dto.exam;

import lombok.Data;

@Data
public class SessionCreateDTO {
    private Long paperId;
    private String title;
    private String startTime; // 前端传字符串，后端转换
    private String endTime;
    private Integer durationMinutes;
    private Integer isPublic;
}