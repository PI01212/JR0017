package com.system.dto.Notice;

import lombok.Data;

@Data
public class NoticePageDTO {
    private Integer pageNum = 1;
    private Integer pageSize = 10;
    private String title; // 模糊查询标题
    private Integer priority; // 精确查询优先级
    private Integer status; // 精确查询状态
}