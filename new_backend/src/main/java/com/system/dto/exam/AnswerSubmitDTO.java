package com.system.dto.exam;

import lombok.Data;

import java.util.List;

@Data
public class AnswerSubmitDTO {
    private Long sessionId;
    private List<AnswerItem> answers;

    @Data
    public static class AnswerItem {
        private Long questionId;
        private String answer;
        private Integer timeSpent; // 秒
    }
}
