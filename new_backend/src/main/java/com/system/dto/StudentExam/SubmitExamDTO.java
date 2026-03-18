package com.system.dto.StudentExam;

import lombok.Data;

import java.util.List;

/**
 * 提交试卷请求 DTO
 */
@Data
public class SubmitExamDTO {
    private Long recordId; // 考试记录ID
    private List<UserAnswerItemDTO> answers; // 答案列表
}