package com.system.dto.exam;

import lombok.Data;

@Data
public class QuestionDTO {
    private Long subjectId;
    private Integer type;
    private String content;
    private String options; // JSON string
    private String answer;
    private Double score;
    private Integer difficulty;
    private String analysis;
}