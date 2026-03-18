package com.system.dto.exam;

import lombok.Data;

/**
 * 场次更新 DTO
 */
@Data
public class SessionUpdateDTO {
    private Long id;
    private String title;
    private String startTime;
    private String endTime;
    private Integer durationMinutes;
    private Integer isPublic;
    private Integer status;
}
