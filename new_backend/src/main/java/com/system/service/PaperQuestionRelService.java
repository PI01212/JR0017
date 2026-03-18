package com.system.service;

import com.system.entity.PaperQuestionRel;
import com.baomidou.mybatisplus.extension.service.IService;
import com.system.dto.exam.*;
import com.system.entity.ResponseResult;

import java.util.List;

/**
 * <p>
 * 试卷题目关联 服务类
 * </p>
 *
 * @author system
 * @since 2026-03-15
 */
public interface PaperQuestionRelService extends IService<PaperQuestionRel> {

    /**
     * 向试卷中添加题目
     *
     * @param paperId   试卷ID
     * @param questions 要添加的题目列表
     * @return 操作结果
     */
    ResponseResult addQuestionsToPaper(Long paperId, List<PaperAddQuestionDTO> questions);

    /**
     * 从试卷中移除题目
     *
     * @param paperId     试卷ID
     * @param questionIds 要移除的题目ID列表
     * @return 操作结果
     */
    ResponseResult removeQuestionsFromPaper(Long paperId, List<Long> questionIds);

    /**
     * 更新试卷中的题目信息（如分数、序号等）
     *
     * @param dto 更新信息DTO
     * @return 操作结果
     */
    ResponseResult updateQuestionInPaper(PaperUpdateQuestionDTO dto);

    /**
     * 获取试卷中的所有题目详情
     *
     * @param paperId 试卷ID
     * @return 题目详情列表
     */
    ResponseResult getPaperQuestions(Long paperId);
}