package com.system.dto.material;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MaterialUpdateDTO {
    @NotNull(message = "ID不能为空")
    private Long id;

    @NotBlank(message = "标题不能为空")
    private String title;

    private String imageUrl;

    private String content;

    @NotNull(message = "状态不能为空")
    private Integer status;
}
