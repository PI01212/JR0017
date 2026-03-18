package com.system.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.system.dto.exam.*;
import com.system.entity.PaperQuestionRel;
import com.system.entity.Question;
import com.system.entity.ResponseResult;
import com.system.enums.AppHttpCodeEnum;
import com.system.mapper.PaperQuestionRelMapper;
import com.system.service.PaperQuestionRelService;
import com.system.service.QuestionService;
import com.system.vo.exam.PaperQuestionDetailVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PaperQuestionRelServiceImpl extends ServiceImpl<PaperQuestionRelMapper, PaperQuestionRel> implements PaperQuestionRelService {

    @Autowired
    private QuestionService questionService;

    @Override
    @Transactional
    public ResponseResult addQuestionsToPaper(Long paperId, List<PaperAddQuestionDTO> questions) {
        if (paperId == null || questions == null || questions.isEmpty()) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_ERROR, "试卷ID和题目信息不能为空");
        }

        // 1. 验证所有题目ID是否存在
        List<Long> questionIds = questions.stream()
                .map(PaperAddQuestionDTO::getQuestionId)
                .distinct()
                .collect(Collectors.toList());

        long existingQuestionCount = questionService.count(
                new LambdaQueryWrapper<Question>().in(Question::getId, questionIds)
        );

        if (existingQuestionCount != questionIds.size()) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "部分题目不存在");
        }

        // 2. 检查题目是否已在试卷中存在（避免重复添加）
        long duplicateCheckCount = this.count(
                new LambdaQueryWrapper<PaperQuestionRel>()
                        .eq(PaperQuestionRel::getPaperId, paperId)
                        .in(PaperQuestionRel::getQuestionId, questionIds)
        );

        if (duplicateCheckCount > 0) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_ERROR, "部分题目已在试卷中存在，无法重复添加");
        }

        // 3. 获取当前最大序号，用于后续排序
        Integer maxOrderNum = this.getMaxOrderNum(paperId);
        int nextOrderNum = maxOrderNum != null ? maxOrderNum + 1 : 1;

        // 4. 批量插入关联关系
        List<PaperQuestionRel> relations = new ArrayList<>();
        for (PaperAddQuestionDTO questionDto : questions) {
            PaperQuestionRel rel = new PaperQuestionRel();
            rel.setPaperId(paperId);
            rel.setQuestionId(questionDto.getQuestionId());
            rel.setOrderNum(nextOrderNum++);
            // 如果DTO中提供了特定分数，则使用；否则默认使用题目本身的分数
            rel.setScore(questionDto.getScore() != null ? questionDto.getScore() :
                    getQuestionScore(questionDto.getQuestionId()));
            relations.add(rel);
        }

        boolean saved = this.saveBatch(relations);
        if (saved) {
            return ResponseResult.okResult("题目添加成功");
        }
        return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "添加题目失败");
    }

    @Override
    @Transactional
    public ResponseResult removeQuestionsFromPaper(Long paperId, List<Long> questionIds) {
        if (paperId == null || questionIds == null || questionIds.isEmpty()) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_ERROR, "试卷ID和题目ID列表不能为空");
        }

        // 删除关联关系
        boolean removed = this.remove(
                new LambdaQueryWrapper<PaperQuestionRel>()
                        .eq(PaperQuestionRel::getPaperId, paperId)
                        .in(PaperQuestionRel::getQuestionId, questionIds)
        );

        if (removed) {
            // 可选：重新整理剩余题目的序号，使其连续
            reorganizeOrderNumbers(paperId);
            return ResponseResult.okResult("题目删除成功");
        }
        return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "删除题目失败");
    }

    @Override
    @Transactional
    public ResponseResult updateQuestionInPaper(PaperUpdateQuestionDTO dto) {
        if (dto.getId() == null || dto.getPaperId() == null || dto.getQuestionId() == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_ERROR, "关联ID、试卷ID和题目ID不能为空");
        }

        // 检查关联是否存在
        PaperQuestionRel existingRel = this.getOne(
                new LambdaQueryWrapper<PaperQuestionRel>()
                        .eq(PaperQuestionRel::getId, dto.getId())
                        .eq(PaperQuestionRel::getPaperId, dto.getPaperId())
                        .eq(PaperQuestionRel::getQuestionId, dto.getQuestionId())
        );

        if (existingRel == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "试卷题目关联不存在");
        }

        // 构建更新对象
        PaperQuestionRel updateRel = new PaperQuestionRel();
        updateRel.setId(dto.getId());

        // 更新分数（如果提供了新的分数）
        if (dto.getScore() != null) {
            updateRel.setScore(dto.getScore());
        }

        // 更新序号（如果提供了新的序号）
        if (dto.getOrderNum() != null) {
            updateRel.setOrderNum(dto.getOrderNum());
        }

        boolean updated = this.updateById(updateRel);
        if (updated) {
            // 如果修改了序号，重新整理序号
            if (dto.getOrderNum() != null) {
                reorganizeOrderNumbers(dto.getPaperId());
            }
            return ResponseResult.okResult("题目信息更新成功");
        }
        return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "更新题目失败");
    }

    @Override
    public ResponseResult getPaperQuestions(Long paperId) {
        if (paperId == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_ERROR, "试卷ID不能为空");
        }

        // 查询试卷中的所有题目关联
        List<PaperQuestionRel> relations = this.list(
                new LambdaQueryWrapper<PaperQuestionRel>()
                        .eq(PaperQuestionRel::getPaperId, paperId)
                        .orderByAsc(PaperQuestionRel::getOrderNum) // 按序号升序排列
        );

        if (relations.isEmpty()) {
            return ResponseResult.okResult(new ArrayList<>());
        }

        // 提取题目ID
        List<Long> questionIds = relations.stream()
                .map(PaperQuestionRel::getQuestionId)
                .collect(Collectors.toList());

        // 查询题目详细信息
        List<Question> questions = questionService.list(
                new LambdaQueryWrapper<Question>().in(Question::getId, questionIds)
        );

        // 将题目信息与关联信息结合
        Map<Long, Question> questionMap = questions.stream()
                .collect(Collectors.toMap(Question::getId, q -> q));

        List<PaperQuestionDetailVO> detailList = new ArrayList<>();
        for (PaperQuestionRel rel : relations) {
            Question question = questionMap.get(rel.getQuestionId());
            if (question != null) {
                PaperQuestionDetailVO detail = new PaperQuestionDetailVO();
                detail.setRelId(rel.getId());
                detail.setPaperId(rel.getPaperId());
                detail.setQuestionId(question.getId());
                detail.setQuestionContent(question.getContent());
                detail.setQuestionType(question.getType());
                detail.setQuestionScore(question.getScore());
                detail.setAssignedScore(rel.getScore());
                detail.setOrderNum(rel.getOrderNum());
                detail.setOptions(question.getOptions());
                detail.setAnswer(question.getAnswer());
                detail.setAnalysis(question.getAnalysis());
                detail.setCreatedAt(question.getCreatedAt());
                detail.setUpdatedAt(question.getUpdatedAt());
                detailList.add(detail);
            }
        }

        return ResponseResult.okResult(detailList);
    }

    /**
     * 获取试卷中最大的题目序号
     */
    private Integer getMaxOrderNum(Long paperId) {
        PaperQuestionRel maxRel = this.getOne(
                new LambdaQueryWrapper<PaperQuestionRel>()
                        .select(PaperQuestionRel::getOrderNum)
                        .eq(PaperQuestionRel::getPaperId, paperId)
                        .orderByDesc(PaperQuestionRel::getOrderNum)
                        .last("LIMIT 1")
        );
        return maxRel != null ? maxRel.getOrderNum() : null;
    }

    /**
     * 重新整理试卷中题目的序号，使其连续
     */
    private void reorganizeOrderNumbers(Long paperId) {
        List<PaperQuestionRel> relations = this.list(
                new LambdaQueryWrapper<PaperQuestionRel>()
                        .eq(PaperQuestionRel::getPaperId, paperId)
                        .orderByAsc(PaperQuestionRel::getOrderNum)
        );

        for (int i = 0; i < relations.size(); i++) {
            PaperQuestionRel rel = relations.get(i);
            rel.setOrderNum(i + 1);
        }

        if (!relations.isEmpty()) {
            this.updateBatchById(relations);
        }
    }

    /**
     * 获取题目的原始分数
     */
    private BigDecimal getQuestionScore(Long questionId) {
        Question question = questionService.getById(questionId);
        return question != null ? question.getScore() : BigDecimal.ZERO;
    }
}