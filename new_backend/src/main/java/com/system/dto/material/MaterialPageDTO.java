package com.system.dto.material;

import lombok.Data;

@Data
public class MaterialPageDTO {
    private Integer pageNum = 1;
    private Integer pageSize = 10;
    private String title; // 模糊搜索
    private Integer status; // 精确搜索
}