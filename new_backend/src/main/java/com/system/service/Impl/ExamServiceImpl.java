package com.system.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.system.dto.exam.*;
import com.system.entity.*;
import com.system.entity.ResponseResult;
import com.system.enums.AppHttpCodeEnum;
import com.system.mapper.*;
import com.system.service.ExamService;
import com.system.service.PaperQuestionRelService;
import com.system.utils.BeanCopyUtils;

import com.system.vo.exam.ExamRecordVo;
import com.system.vo.exam.ExamSessionVo;
import com.system.vo.exam.QuestionVo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Service
public class ExamServiceImpl extends ServiceImpl<ExamSessionMapper, ExamSession> implements ExamService {

    @Autowired private ExamPaperMapper examPaperMapper;
    @Autowired private PaperQuestionRelMapper paperQuestionRelMapper;
    @Autowired private QuestionMapper questionMapper;
    @Autowired private UserExamRecordMapper userExamRecordMapper;
    @Autowired private UserAnswerDetailMapper userAnswerDetailMapper;
    @Autowired private PaperQuestionRelService paperQuestionRelService;
    private static final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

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

        // 设置审计字段
        paper.setCreatedBy(userId);
        paper.setCreatedAt(new Date());

        // 如果状态未传，默认为草稿 (0)
        if (paper.getStatus() == null) {
            paper.setStatus(0);
        }

        // 3. 插入试卷主表
        // MyBatis-Plus insert 成功后，paper.getId() 会自动回填数据库生成的ID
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
                    rel.setPaperId(paperId);      // 设置试卷ID
                    rel.setQuestionId(qId);       // 设置题目ID
                    rel.setOrderNum(orderCounter.getAndIncrement()); // 设置题目顺序 (1, 2, 3...)
                    rel.setScore(null);           // 单题分值暂设为null，建议后续单独编辑或从题目表获取默认值
                    return rel;
                })
                .collect(Collectors.toList());

        if (!relations.isEmpty()) {
            // 调用 Service 层的 saveBatch 进行批量插入
            boolean batchSuccess = paperQuestionRelService.saveBatch(relations);
            if (!batchSuccess) {
                throw new RuntimeException("保存试卷题目关联关系失败");
            }
        }

        // 5. 返回结果
        return ResponseResult.okResult(paperId);
    }
    @Override
    @Transactional
    public ResponseResult createSession(SessionCreateDTO dto) throws ParseException {
        ExamSession session = new ExamSession();
        session.setPaperId(dto.getPaperId());
        session.setTitle(dto.getTitle());
        session.setStartTime(sdf.parse(dto.getStartTime()));
        session.setEndTime(sdf.parse(dto.getEndTime()));
        session.setDurationMinutes(dto.getDurationMinutes());
        session.setIsPublic(dto.getIsPublic());
        session.setMaxAttempts(1);
        session.setStatus(0); // 0-未开始 (实际状态可由时间动态判断，此处仅做标记)
        session.setCreatedAt(new Date());

        this.save(session);
        return ResponseResult.okResult(session.getId());
    }

    // ================= 学生功能实现 =================
    @Override
    public ResponseResult getAvailableSessions(Long userId) {
        // 1. 定义当前时间 (显式指定时区，防止服务器时区不一致)
        // 假设你的业务时区是上海时间，如果是 UTC 请改为 ZoneId.of("UTC")
        LocalDateTime now = LocalDateTime.now(ZoneId.of("Asia/Shanghai"));

        // 2. 查询所有公开考试
        LambdaQueryWrapper<ExamSession> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExamSession::getIsPublic, 1)
                .orderByDesc(ExamSession::getStartTime);

        List<ExamSession> sessions = this.list(wrapper);

        if (sessions == null || sessions.isEmpty()) {
            return ResponseResult.okResult(new ArrayList<>());
        }

        // 3. 【性能优化】批量查询试卷信息
        List<Long> paperIds = sessions.stream()
                .map(ExamSession::getPaperId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());

        final Map<Long, String> paperTitleMap;
        if (paperIds.isEmpty()) {
            paperTitleMap = new HashMap<>();
        } else {
            List<ExamPaper> papers = examPaperMapper.selectBatchIds(paperIds);
            if (papers != null) {
                paperTitleMap = papers.stream()
                        .collect(Collectors.toMap(ExamPaper::getId, ExamPaper::getTitle, (k1, k2) -> k1));
            } else {
                paperTitleMap = new HashMap<>();
            }
        }

        List<ExamSessionVo> voList = sessions.stream().map(s -> {
            // 1. 拷贝基础属性 (此时 vo.getStatus() 可能等于数据库里的旧值，比如 2)
            ExamSessionVo vo = BeanCopyUtils.copyBean(s, ExamSessionVo.class);

            // 填充试卷标题
            vo.setPaperTitle(paperTitleMap.get(s.getPaperId()));

            // --- 核心逻辑：重新计算并强制覆盖状态 ---

            Date startDate = s.getStartTime();
            Date endDate = s.getEndTime();

            int calculatedStatus;
            String statusDesc;

            if (startDate == null || endDate == null) {
                // 数据库时间为空，视为异常或已结束
                calculatedStatus = -1;
                statusDesc = "时间信息缺失";
                // 【调试】打印日志确认
                System.out.println("检测到空时间：ID=" + s.getId() + ", DB_Status=" + s.getStatus());
            } else {
                LocalDateTime startLdt = startDate.toInstant().atZone(ZoneId.of("Asia/Shanghai")).toLocalDateTime();
                LocalDateTime endLdt = endDate.toInstant().atZone(ZoneId.of("Asia/Shanghai")).toLocalDateTime();
                LocalDateTime nows = LocalDateTime.now(ZoneId.of("Asia/Shanghai"));

                if (nows.isBefore(startLdt)) {
                    calculatedStatus = 0;
                    statusDesc = "未开始";
                } else if (nows.isAfter(endLdt)) {
                    calculatedStatus = 2;
                    statusDesc = "已结束";
                } else {
                    calculatedStatus = 1;
                    statusDesc = "进行中";
                }
            }

            // ⚠️ 关键步骤：强制将计算结果写入 VO，覆盖掉 copyBean 拷贝过来的旧值
            vo.setStatus(calculatedStatus);
            vo.setStatusDesc(statusDesc);

            return vo;
        }).collect(Collectors.toList());
        return ResponseResult.okResult(voList);
    }

    @Override
    @Transactional
    public ResponseResult startExam(Long sessionId, Long userId) {
        // 1. 检查是否有进行中的记录 (支持断点续传)
        LambdaQueryWrapper<UserExamRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserExamRecord::getSessionId, sessionId);
        wrapper.eq(UserExamRecord::getUserId, userId);
        wrapper.in(UserExamRecord::getStatus, 0, 1); // 0-未开始，1-考试中

        UserExamRecord existRecord = userExamRecordMapper.selectOne(wrapper);
        if (existRecord != null) {
            return ResponseResult.okResult(existRecord.getId()); // 返回已有记录ID，前端继续作答
        }

        // 2. 创建新记录
        ExamSession session = this.getById(sessionId);
        if (session == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_ERROR, "考试不存在");
        }

        UserExamRecord record = new UserExamRecord();
        record.setUserId(userId);
        record.setSessionId(sessionId);
        record.setPaperId(session.getPaperId());
        record.setStatus(1); // 1-考试中
        record.setStartTime(new Date());
        record.setAttemptNumber(1);
        record.setScore(java.math.BigDecimal.ZERO);
        record.setUsedSeconds(0);
        record.setCreatedAt(new Date());
        record.setUpdatedAt(new Date());
        record.setIsPassed(0);

        userExamRecordMapper.insert(record);
        return ResponseResult.okResult(record.getId());
    }

    @Override
    public ResponseResult getPaperQuestions(Long recordId) {
        UserExamRecord record = userExamRecordMapper.selectById(recordId);
        if (record == null || record.getStatus() != 1) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_ERROR, "考试未开始或已结束，无法查看题目");
        }

        // 获取试卷题目关联
        LambdaQueryWrapper<PaperQuestionRel> relWrapper = new LambdaQueryWrapper<>();
        relWrapper.eq(PaperQuestionRel::getPaperId, record.getPaperId());
        relWrapper.orderByAsc(PaperQuestionRel::getOrderNum);
        List<PaperQuestionRel> rels = paperQuestionRelMapper.selectList(relWrapper);

        if (rels.isEmpty()) {
            return ResponseResult.okResult(new ArrayList<>());
        }

        List<Long> qIds = rels.stream().map(PaperQuestionRel::getQuestionId).collect(Collectors.toList());

        // 获取题目详情
        LambdaQueryWrapper<Question> qWrapper = new LambdaQueryWrapper<>();
        qWrapper.in(Question::getId, qIds);
        List<Question> questions = questionMapper.selectList(qWrapper);

        // 转换为VO，关键：不返回 answer 字段
        List<QuestionVo> voList = questions.stream().map(q -> {
            QuestionVo vo = new QuestionVo();
            vo.setId(q.getId());
            vo.setType(q.getType());
            vo.setContent(q.getContent());
            vo.setOptions(q.getOptions());
            // 故意不设置 vo.setAnswer(...)
            return vo;
        }).collect(Collectors.toList());

        return ResponseResult.okResult(voList);
    }

    @Override
    @Transactional
    public ResponseResult saveAnswers(Long recordId, List<AnswerSubmitDTO.AnswerItem> items) {
        // 校验记录是否存在且属于进行中状态 (可选，为了性能可省略，由submit时统一校验)

        for (AnswerSubmitDTO.AnswerItem item : items) {
            LambdaQueryWrapper<UserAnswerDetail> detailWrapper = new LambdaQueryWrapper<>();
            detailWrapper.eq(UserAnswerDetail::getRecordId, recordId);
            detailWrapper.eq(UserAnswerDetail::getQuestionId, item.getQuestionId());

            UserAnswerDetail detail = userAnswerDetailMapper.selectOne(detailWrapper);

            if (detail == null) {
                // 新增
                detail = new UserAnswerDetail();
                detail.setRecordId(recordId);
                detail.setQuestionId(item.getQuestionId());
                detail.setUserAnswer(item.getAnswer());
                detail.setTimeSpent(item.getTimeSpent());
                detail.setIsCorrect(null); // 暂不判分
                detail.setScoreObtained(java.math.BigDecimal.ZERO);
                userAnswerDetailMapper.insert(detail);
            } else {
                // 更新 (支持反复修改答案)
                detail.setUserAnswer(item.getAnswer());
                detail.setTimeSpent(item.getTimeSpent());
                // 提交前不更新 isCorrect 和 scoreObtained
                userAnswerDetailMapper.updateById(detail);
            }
        }
        return ResponseResult.okResult();
    }

    @Override
    @Transactional
    public ResponseResult submitExam(Long recordId, Long userId) {
        UserExamRecord record = userExamRecordMapper.selectById(recordId);
        if (record == null || !record.getUserId().equals(userId)) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_ERROR, "无权操作此记录");
        }
        if (record.getStatus() == 2 || record.getStatus() == 3) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_ERROR, "考试已提交或已判卷");
        }

        // 1. 获取用户所有答案
        LambdaQueryWrapper<UserAnswerDetail> detailWrapper = new LambdaQueryWrapper<>();
        detailWrapper.eq(UserAnswerDetail::getRecordId, recordId);
        List<UserAnswerDetail> details = userAnswerDetailMapper.selectList(detailWrapper);

        // 2. 遍历判分
        double totalScore = 0;
        for (UserAnswerDetail detail : details) {
            Question q = questionMapper.selectById(detail.getQuestionId());
            if (q == null) continue;

            boolean isCorrect = false;
            double obtained = 0;

            String userAns = detail.getUserAnswer() == null ? "" : detail.getUserAnswer().trim();
            String correctAns = q.getAnswer() == null ? "" : q.getAnswer().trim();

            // 简单判分逻辑：完全匹配
            if (userAns.equals(correctAns)) {
                isCorrect = true;
                obtained = q.getScore().doubleValue();
            } else if (q.getType() == 2) {
                // 多选题特殊逻辑 (示例：少选给50%分，需确保没有错选)
                // 这里仅作简单演示：如果用户答案包含正确答案的第一个字符且长度较短，假设少选
                if (!userAns.isEmpty() && correctAns.startsWith(userAns.substring(0, 1))) {
                    obtained = q.getScore().doubleValue() * 0.5;
                    isCorrect = false;
                }
            }

            detail.setIsCorrect(isCorrect ? 1 : 0);
            detail.setScoreObtained(java.math.BigDecimal.valueOf(obtained));
            userAnswerDetailMapper.updateById(detail);
            totalScore += obtained;
        }

        // 3. 更新考试记录
        record.setStatus(3); // 3-系统判卷完成
        record.setSubmitTime(new Date());
        record.setScore(java.math.BigDecimal.valueOf(totalScore));

        long usedMs = System.currentTimeMillis() - record.getStartTime().getTime();
        record.setUsedSeconds((int)(usedMs / 1000));

        ExamPaper paper = examPaperMapper.selectById(record.getPaperId());
        if (paper != null && totalScore >= paper.getPassScore().doubleValue()) {
            record.setIsPassed(1);
        } else {
            record.setIsPassed(0);
        }

        record.setUpdatedAt(new Date());
        userExamRecordMapper.updateById(record);

        return ResponseResult.okResult(totalScore);
    }


    @Override
    public ResponseResult getMyRecords(Long userId,PageQueryDTO dto) {
        LambdaQueryWrapper<UserExamRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserExamRecord::getUserId, userId);
        wrapper.orderByDesc(UserExamRecord::getCreatedAt);
        List<UserExamRecord> records = userExamRecordMapper.selectList(wrapper);

        List<ExamRecordVo> voList = records.stream().map(r -> {
            ExamRecordVo vo = BeanCopyUtils.copyBean(r, ExamRecordVo.class);
            ExamSession session = this.getById(r.getSessionId());
            if (session != null) vo.setSessionTitle(session.getTitle());
            // 格式化时间等操作可在VO中处理或此处处理
            if (r.getSubmitTime() != null) {
                vo.setSubmitTime(sdf.format(r.getSubmitTime()));
            }
            return vo;
        }).collect(Collectors.toList());

        return ResponseResult.okResult(voList);
    }
}