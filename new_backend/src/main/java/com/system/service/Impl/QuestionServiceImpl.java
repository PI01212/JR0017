package com.system.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.system.dto.exam.QuestionDTO;
import com.system.dto.exam.QuestionQueryDTO;
import com.system.dto.exam.QuestionUpdateDTO;
import com.system.entity.PaperQuestionRel;
import com.system.entity.ResponseResult;
import com.system.entity.Question;
import com.system.enums.AppHttpCodeEnum;
import com.system.mapper.PaperQuestionRelMapper;
import com.system.mapper.QuestionMapper;
import com.system.service.QuestionService;
import com.system.vo.PageVo;
import lombok.extern.slf4j.Slf4j;
import org.checkerframework.checker.units.qual.A;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.Date;

@Service
@Slf4j
public class QuestionServiceImpl extends ServiceImpl<QuestionMapper, Question> implements QuestionService {
    @Autowired private PaperQuestionRelMapper paperQuestionRelMapper;
    @Autowired private QuestionMapper questionMapper;
    @Override
    @Transactional
    public ResponseResult createQuestion(QuestionDTO dto) {
        // 1. 参数校验
        if (!isValidQuestionDTO(dto)) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_ERROR, "题目信息不完整或格式错误");
        }

        // 2. 创建 Question 实体
        Question q = new Question();
        q.setSubjectId(dto.getSubjectId());
        q.setType(dto.getType());
        q.setContent(dto.getContent());
        q.setOptions(dto.getOptions());
        q.setAnswer(dto.getAnswer());
        // 将 Double 转换为 BigDecimal
        q.setScore(BigDecimal.valueOf(dto.getScore()));
        q.setDifficulty(dto.getDifficulty());
        q.setAnalysis(dto.getAnalysis());
        q.setCreatedAt(new Date());
        q.setUpdatedAt(new Date());

        // 3. 保存到数据库
        boolean save = this.save(q);
        if (save) {
            return ResponseResult.okResult(q.getId());
        }
        return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "创建失败");
    }

    @Override
    @Transactional
    public ResponseResult updateQuestion(QuestionUpdateDTO dto) {
        // 1. 参数校验
        if (dto.getId() == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_ERROR, "题目ID不能为空");
        }

        // 2. 检查题目是否存在
        Question existingQuestion = this.getById(dto.getId());
        if (existingQuestion == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "题目不存在");
        }

        // 3. 检查更新字段的有效性
        if (dto.getSubjectId() != null) {
            // 检查科目是否存在 (可选)
            // SubjectService.checkExists(dto.getSubjectId())
        }
        // 修正：校验 Integer 类型的 type
        if (dto.getType() != null && !isValidQuestionType(dto.getType())) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_ERROR, "无效的题目类型");
        }
        if (dto.getDifficulty() != null && (dto.getDifficulty() < 1 || dto.getDifficulty() > 3)) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_ERROR, "难度值应在1-3之间");
        }

        // 4. 构建更新对象
        Question questionToUpdate = new Question();
        questionToUpdate.setId(dto.getId());

        // 只更新非空字段
        if (StringUtils.hasText(dto.getContent())) {
            questionToUpdate.setContent(dto.getContent());
        }
        // 修正：更新 Integer 类型的 type
        if (dto.getType() != null) {
            questionToUpdate.setType(dto.getType());
        }
        if (StringUtils.hasText(dto.getOptions())) {
            questionToUpdate.setOptions(dto.getOptions());
        }
        // 修正：更新 BigDecimal 类型的 score
        if (dto.getScore() != null) {
            questionToUpdate.setScore(dto.getScore());
        }
        if (StringUtils.hasText(dto.getAnswer())) {
            questionToUpdate.setAnswer(dto.getAnswer());
        }
        if (dto.getSubjectId() != null) {
            questionToUpdate.setSubjectId(dto.getSubjectId());
        }
        if (dto.getDifficulty() != null) {
            questionToUpdate.setDifficulty(dto.getDifficulty());
        }
        questionToUpdate.setUpdatedAt(new Date());

        // 5. 执行更新
        boolean updated = this.updateById(questionToUpdate);
        if (updated) {
            return ResponseResult.okResult();
        }
        return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "更新题目失败");
    }
    @Override
    @Transactional(rollbackFor = Exception.class) // 开启事务
    public ResponseResult deleteQuestion(Long questionId) {
        try {
            // 1. 可选：检查权限，验证 questionId 是否属于 userId (如果题目有 createdBy 字段)
            // Question question = questionMapper.selectById(questionId);
            // if (question == null || !question.getCreatedBy().equals(userId)) {
            //     return ResponseResult.errorResult(AppHttpCodeEnum.NO_OPERATOR_AUTH);
            // }

            // 2. 删除关联的试卷-题目关系 (paper_question_rel)
            LambdaQueryWrapper<PaperQuestionRel> relWrapper = new LambdaQueryWrapper<>();
            relWrapper.eq(PaperQuestionRel::getQuestionId, questionId);
            // 注意：这里假设 PaperQuestionRel 表也有 createdBy，可以根据需要决定是否限制删除范围
            // relWrapper.eq(PaperQuestionRel::getCreatedBy, userId);

            int deletedRelations = paperQuestionRelMapper.delete(relWrapper);
            log.info("删除了 {} 条与题目 ID={} 相关的试卷关联关系", deletedRelations, questionId);

            // 3. 最后删除题目主表 (question)
            int deletedMain = questionMapper.deleteById(questionId);
            if (deletedMain <= 0) {
                throw new RuntimeException("删除题目主表记录失败，可能记录已被删除或不存在");
            }

            log.info("成功删除题目 ID={}", questionId);
            return ResponseResult.okResult("删除成功");

        } catch (Exception e) {
            log.error("删除题目 ID={} 时发生错误: ", questionId, e);
            // 事务会自动回滚，确保数据一致性
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "删除失败: " + e.getMessage());
        }
    }

    @Override
    public ResponseResult getQuestionList(QuestionQueryDTO dto) {
        // 1. 设置分页参数
        int current = dto.getPageNum() != null ? dto.getPageNum() : 1;
        int size = dto.getPageSize() != null ? dto.getPageSize() : 10;
        Page<Question> page = new Page<>(current, size);

        // 2. 构建查询条件
        LambdaQueryWrapper<Question> queryWrapper = new LambdaQueryWrapper<>();
        if (dto.getType() != null) {
            queryWrapper.eq(Question::getType, dto.getType());
        }
        // 按科目筛选
        if (dto.getSubjectId() != null) {
            queryWrapper.eq(Question::getSubjectId, dto.getSubjectId());
        }
        // 按难度筛选
        if (dto.getDifficulty() != null) {
            queryWrapper.eq(Question::getDifficulty, dto.getDifficulty());
        }
        // 按内容或选项关键词筛选
        if (StringUtils.hasText(dto.getKeyword())) {
            queryWrapper.and(wrapper -> wrapper.like(Question::getContent, dto.getKeyword())
                    .or()
                    .like(Question::getOptions, dto.getKeyword()));
        }

        // 3. 执行分页查询
        Page<Question> resultPage = this.page(page, queryWrapper);

        // 4. 封装返回结果 - 使用接受分页信息的构造函数
        // 使用 Long 类型 total 的构造函数
        PageVo<Question> pageVo = new PageVo<>(
                resultPage.getRecords(),
                resultPage.getTotal(),
                (int) resultPage.getCurrent(),
                (int) resultPage.getSize()
        );
        return ResponseResult.okResult(pageVo);
    }

    @Override
    public ResponseResult getQuestionDetail(Long id) {
        // 1. 参数校验
        if (id == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_ERROR, "题目ID不能为空");
        }

        // 2. 查询详情
        Question question = this.getById(id);
        if (question == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "题目不存在");
        }

        // 3. 返回详情
        return ResponseResult.okResult(question);
    }

    // --- 辅助方法 ---

    /**
     * 校验 QuestionDTO 的基本有效性
     */
    private boolean isValidQuestionDTO(QuestionDTO dto) {
        if (dto == null) return false;
        // 修正：校验 Integer 类型的 type, 并将 Double 类型的 score 转换为 BigDecimal 进行比较
        if (!StringUtils.hasText(dto.getContent()) ||
                dto.getType() == null || // type 不能为空
                dto.getScore() == null || BigDecimal.valueOf(dto.getScore()).compareTo(BigDecimal.ZERO) <= 0 || // score 必须大于0
                !StringUtils.hasText(dto.getAnswer()) ||
                dto.getSubjectId() == null) {
            return false;
        }
        return isValidQuestionType(dto.getType());
    }

    /**
     * 校验题目类型是否有效 (Integer 版本)
     * 假设 1=single_choice, 2=multiple_choice, 3=fill_blank, 4=short_answer
     */
    private boolean isValidQuestionType(Integer type) {
        // 请根据 Question 实体类中 type 字段的实际枚举值或约定进行判断
        // 这里假设 1, 2, 3, 4 分别代表单选、多选、填空、简答
        return type != null && (type == 1 || type == 2 || type == 3 || type == 4);
    }
}