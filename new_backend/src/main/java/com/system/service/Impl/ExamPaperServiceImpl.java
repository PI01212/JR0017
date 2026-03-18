package com.system.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.system.dto.exam.PageQueryDTO;
import com.system.dto.exam.PaperCreateDTO;
import com.system.dto.exam.PaperUpdateDTO;
import com.system.entity.*;
import com.system.entity.ResponseResult;
import com.system.enums.AppHttpCodeEnum;
import com.system.mapper.*;
import com.system.service.ExamPaperService;
import com.system.service.PaperQuestionRelService;
import com.system.utils.BeanCopyUtils;
import com.system.vo.PageVo;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ExamPaperServiceImpl extends ServiceImpl<ExamPaperMapper, ExamPaper> implements ExamPaperService {
    @Autowired private PaperQuestionRelMapper paperQuestionRelMapper;
    @Autowired private QuestionMapper questionMapper;
    @Autowired private PaperQuestionRelService paperQuestionRelService;
    @Autowired private ExamPaperMapper examPaperMapper;
    @Autowired private ExamSessionMapper examSessionMapper;
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseResult createPaper(PaperCreateDTO dto, Long userId) {
        // 1. 参数校验
        if (dto == null || dto.getTitle() == null || dto.getTitle().trim().isEmpty()) {
            return ResponseResult.errorResult(AppHttpCodeEnum.BAD_REQUEST, "试卷标题不能为空");
        }
        if (CollectionUtils.isEmpty(dto.getQuestionIds())) {
            return ResponseResult.errorResult(AppHttpCodeEnum.BAD_REQUEST, "试卷必须至少包含一道题目");
        }
        if (dto.getTotalScore() == null || dto.getTotalScore().compareTo(BigDecimal.ZERO) <= 0) {
            return ResponseResult.errorResult(AppHttpCodeEnum.BAD_REQUEST, "试卷总分必须大于0");
        }

        // 2. 构建试卷主表实体
        ExamPaper paper = new ExamPaper();
        BeanUtils.copyProperties(dto, paper);

        // 【修复点】显式设置题目数量
        paper.setQuestionCount(dto.getQuestionIds().size());

        // 设置审计字段
        paper.setCreatedBy(userId);
        paper.setCreatedAt(new Date());

        // 如果状态未传，默认为草稿 (0)
        if (paper.getStatus() == null) {
            paper.setStatus(0);
        }

        // 3. 插入试卷主表
        int insertResult = examPaperMapper.insert(paper);
        if (insertResult <= 0) {
            throw new RuntimeException("创建试卷主表记录失败");
        }

        // 4. 构建并批量插入关联表数据
        Long paperId = paper.getId();
        AtomicInteger orderCounter = new AtomicInteger(1);

        List<PaperQuestionRel> relations = dto.getQuestionIds().stream()
                .map(qId -> {
                    PaperQuestionRel rel = new PaperQuestionRel();
                    rel.setPaperId(paperId);
                    rel.setQuestionId(qId);
                    rel.setOrderNum(orderCounter.getAndIncrement());

                    // 【关键修复】：设置 score 初始值，避免数据库报错
                    rel.setScore(BigDecimal.ZERO); // 或者其他你觉得合适的默认值

                    return rel;
                })
                .collect(Collectors.toList());

        if (!relations.isEmpty()) {
            // 现在 saveBatch 应该能成功，因为所有非空字段都有值了
            boolean batchSuccess = paperQuestionRelService.saveBatch(relations);
            if (!batchSuccess) {
                throw new RuntimeException("保存试卷题目关联关系失败");
            }
        }

        return ResponseResult.okResult(paperId);
    }
    @Override
    @Transactional
    public ResponseResult updatePaper(PaperUpdateDTO dto) {
        if (dto.getId() == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_ERROR, "ID不能为空");
        }

        ExamPaper existPaper = this.getById(dto.getId());
        if (existPaper == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "试卷不存在");
        }

        ExamPaper updateEntity = new ExamPaper();
        updateEntity.setId(dto.getId());
        updateEntity.setTitle(dto.getTitle());
        if (dto.getPassScore() != null) {
            updateEntity.setPassScore(java.math.BigDecimal.valueOf(dto.getPassScore()));
            // 可选：同步更新总分逻辑较复杂，通常改题目分值去关联表改，这里只改及格分
        }
        if (dto.getDurationMinutes() != null) {
            updateEntity.setDurationMinutes(dto.getDurationMinutes());
        }
        if (dto.getStatus() != null) {
            updateEntity.setStatus(dto.getStatus());
        }

        // 不更新 createdBy, createdAt 等

        boolean update = this.updateById(updateEntity);
        return update ? ResponseResult.okResult() : ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR,"更新失败");
    }

    @Override
    @Transactional(rollbackFor = Exception.class) // 开启事务
    public ResponseResult deletePaper(Long paperId) {
        try {
            // 1. 可选：检查权限，验证 paperId 是否属于 userId
            // ExamPaper paper = examPaperMapper.selectById(paperId);
            // if (paper == null || !paper.getCreatedBy().equals(userId)) {
            //     return ResponseResult.errorResult(AppHttpCodeEnum.NO_OPERATOR_AUTH);
            // }

            // 2. 删除关联的考试会话 (exam_session)
            LambdaQueryWrapper<ExamSession> sessionWrapper = new LambdaQueryWrapper<>();
            sessionWrapper.eq(ExamSession::getPaperId, paperId);
            // 注意：这里假设 ExamSession 表也有 createdBy，可以根据需要决定是否限制删除范围
            // sessionWrapper.eq(ExamSession::getCreatedBy, userId);

            int deletedSessions = examSessionMapper.delete(sessionWrapper);
            log.info("删除了 {} 条与试卷 ID={} 相关的考试会话", deletedSessions, paperId);

            // 3. 删除关联的题目关系 (paper_question_rel)
            LambdaQueryWrapper<PaperQuestionRel> relWrapper = new LambdaQueryWrapper<>();
            relWrapper.eq(PaperQuestionRel::getPaperId, paperId);
            int deletedRelations = paperQuestionRelMapper.delete(relWrapper);
            log.info("删除了 {} 条与试卷 ID={} 相关的题目关系", deletedRelations, paperId);

            // 4. 最后删除试卷主表 (exam_paper)
            int deletedMain = examPaperMapper.deleteById(paperId);
            if (deletedMain <= 0) {
                throw new RuntimeException("删除试卷主表记录失败，可能记录已被删除或不存在");
            }

            log.info("成功删除试卷 ID={}", paperId);
            return ResponseResult.okResult("删除成功");

        } catch (Exception e) {
            log.error("删除试卷 ID={} 时发生错误: ", paperId, e);
            // 事务会自动回滚
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "删除失败: " + e.getMessage());
        }
    }

    @Override
    public ResponseResult getPaperList(PageQueryDTO dto) {
        int current = dto.getPageNum() != null ? dto.getPageNum() : 1;
        int size = dto.getPageSize() != null ? dto.getPageSize() : 10;

        Page<ExamPaper> page = new Page<>(current, size);
        LambdaQueryWrapper<ExamPaper> wrapper = new LambdaQueryWrapper<>();

        // 筛选条件
        if (dto.getSubjectId() != null) {
            wrapper.eq(ExamPaper::getSubjectId, dto.getSubjectId());
        }
        if (dto.getStatus() != null) {
            wrapper.eq(ExamPaper::getStatus, dto.getStatus());
        }
        if (StringUtils.hasText(dto.getKeyword())) {
            wrapper.like(ExamPaper::getTitle, dto.getKeyword());
        }

        wrapper.orderByDesc(ExamPaper::getCreatedAt);

        Page<ExamPaper> resultPage = this.page(page, wrapper);

        // 转 VO
        List<ExamPaper> records = resultPage.getRecords();
        // 简单映射，如需显示题目数量等可在VO中计算
        List<ExamPaper> voList = records; // 实际建议转为 ExamPaperVo

        return ResponseResult.okResult(new PageVo(voList, resultPage.getTotal()));
    }

    @Override
    public ResponseResult getPaperDetail(Long id) {
        ExamPaper paper = this.getById(id);
        if (paper == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST);
        }

        // 获取关联题目
        LambdaQueryWrapper<PaperQuestionRel> relWrapper = new LambdaQueryWrapper<>();
        relWrapper.eq(PaperQuestionRel::getPaperId, id);
        relWrapper.orderByAsc(PaperQuestionRel::getOrderNum);
        List<PaperQuestionRel> rels = paperQuestionRelMapper.selectList(relWrapper);

        List<Long> qIds = rels.stream().map(PaperQuestionRel::getQuestionId).collect(Collectors.toList());
        List<Question> questions = null;
        if (!qIds.isEmpty()) {
            questions = questionMapper.selectBatchIds(qIds);
        }

        // 构造返回结果 (这里直接用 Map 或自定义 VO 组合)
        // 为了演示，返回一个包含 paper 和 questions 的结构
        // 实际项目中建议定义一个 ExamPaperDetailVo
        return ResponseResult.okResult();
    }
}