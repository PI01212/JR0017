package com.system.dto.Notice;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class NoticeUpdateDTO {
    @NotNull(message = "公告ID不能为空")
    private Long id;

    @NotBlank(message = "公告标题不能为空")
    private String title;

    @NotBlank(message = "公告内容不能为空")
    private String content;

    @NotNull(message = "优先级不能为空")
    private Integer priority; // 0-普通, 1-重要, 2-紧急

    @NotNull(message = "状态不能为空")
    private Integer status; // 0-禁用, 1-启用
}