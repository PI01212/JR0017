package com.system.dto.StudentExam;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * 用户单题答案 DTO
 */
@Data
public class UserAnswerItemDTO {
    private Long questionId;
    @JsonProperty("answer")
    private String userAnswer; // 用户填写的答案
    private Integer timeSpent; // 该题耗时（秒），可选
}
