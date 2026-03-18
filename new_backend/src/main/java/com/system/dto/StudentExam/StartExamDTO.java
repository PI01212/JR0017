package com.system.dto.StudentExam;

import lombok.Data;

/**
 * 开始考试请求 DTO
 */
@Data
public class StartExamDTO {
    private Long paperId;
    // 可选：会话ID，如果系统有多端登录或特定会话管理
//    private Long sessionId;
}
