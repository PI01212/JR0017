package com.system.dto.material;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class MaterialCreateDTO {
    @NotBlank(message = "标题不能为空")
    private String title;

    private String imageUrl; // 可选

    private String content; // 可选
}