package com.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.system.dto.exam.*;
import com.system.entity.ResponseResult;
import com.system.entity.ExamPaper;
import com.system.entity.ExamSession;

import java.text.ParseException;
import java.util.List;

public interface ExamService {

    // === 老师功能 ===

    /**
     * 创建试卷并组卷
     * @param dto 试卷信息及题目列表
     * @param currentUserId 创建者ID
     */
    ResponseResult createPaper(PaperCreateDTO dto, Long currentUserId);

    /**
     * 创建考试场次
     */
    ResponseResult createSession(SessionCreateDTO dto) throws ParseException;

    // === 学生功能 ===

    /**
     * 获取正在进行的考试列表
     */
    ResponseResult getAvailableSessions(Long userId);

    /**
     * 开始考试 (创建记录或恢复现场)
     */
    ResponseResult startExam(Long sessionId, Long userId);

    /**
     * 获取试卷题目 (隐藏答案)
     */
    ResponseResult getPaperQuestions(Long recordId);

    /**
     * 保存/更新答案 (支持断电恢复)
     */
    ResponseResult saveAnswers(Long recordId, List<AnswerSubmitDTO.AnswerItem> items);

    /**
     * 提交考试 (自动判分)
     */
    ResponseResult submitExam(Long recordId, Long userId);

    /**
     * 获取我的考试记录
     */
    ResponseResult getMyRecords(Long userId,PageQueryDTO dto);
}