package com.system.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 考试记录详情 VO
 */
@Data
public class UserExamRecordVO {
    private Long id;
    private Long userId;
    private Long paperId;
    private String paperName; // 试卷名称（关联查询）
    private BigDecimal score;
    private Integer status;
    private Date startTime;
    private Date submitTime;
    private Integer usedSeconds;
    private Integer attemptNumber;
    private Integer isPassed;

    // 包含答题详情
    private List<UserAnswerDetailVO> answerDetails;

    @Data
    public static class UserAnswerDetailVO {
        private Long questionId;
        private String questionContent; // 题目内容
        private String userAnswer;
        private Integer isCorrect;
        private BigDecimal scoreObtained;
        private String correctAnswer; // 仅在某些场景下返回，视需求而定
    }
}