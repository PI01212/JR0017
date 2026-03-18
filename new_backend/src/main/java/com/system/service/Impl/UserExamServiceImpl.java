package com.system.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.system.dto.StudentExam.StartExamDTO;
import com.system.dto.StudentExam.SubmitExamDTO;
import com.system.dto.StudentExam.UserAnswerItemDTO;
import com.system.entity.*;
import com.system.enums.AppHttpCodeEnum;
import com.system.mapper.UserAnswerDetailMapper;
import com.system.mapper.UserExamRecordMapper;
import com.system.service.ExamPaperService;
import com.system.service.PaperQuestionRelService;
import com.system.service.QuestionService;
import com.system.service.UserExamService;
import com.system.vo.UserExamRecordVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class UserExamServiceImpl extends ServiceImpl<UserExamRecordMapper, UserExamRecord> implements UserExamService {

    @Autowired
    private PaperQuestionRelService paperQuestionRelService;

    @Autowired
    private QuestionService questionService;

    @Autowired
    private UserAnswerDetailMapper userAnswerDetailMapper;

    @Autowired
    private ExamPaperService examPaperService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseResult startExam(Long userId, StartExamDTO dto) {
        if (dto.getPaperId() == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_ERROR, "试卷ID不能为空");
        }

        // 1. 查询该用户对该试卷的最大尝试次数
        Integer maxAttempt = null;
        UserExamRecord lastRecord = this.getOne(
                new LambdaQueryWrapper<UserExamRecord>()
                        .eq(UserExamRecord::getUserId, userId)
                        .eq(UserExamRecord::getPaperId, dto.getPaperId())
                        .orderByDesc(UserExamRecord::getAttemptNumber)
                        .last("LIMIT 1")
        );

        if (lastRecord != null && lastRecord.getAttemptNumber() != null) {
            maxAttempt = lastRecord.getAttemptNumber();
        }

        // 2. 计算新的尝试次数
        int newAttempt = (maxAttempt == null ? 0 : maxAttempt) + 1;

        // 3. 创建考试记录
        UserExamRecord record = new UserExamRecord();
        record.setUserId(userId);
        record.setPaperId(dto.getPaperId());
        record.setStatus(1); // 1-考试中
        record.setStartTime(new Date());
        record.setAttemptNumber(newAttempt);
        record.setScore(BigDecimal.ZERO);
        record.setIsPassed(0);
        record.setCreatedAt(new Date());
        record.setUpdatedAt(new Date());

        // 4. 保存记录
        boolean saveSuccess = this.save(record);

        if (!saveSuccess) {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "创建考试记录失败");
        }

        // 5. 返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("recordId", record.getId());
        result.put("attemptNumber", newAttempt);
        result.put("startTime", record.getStartTime());

        return ResponseResult.okResult(result);
    }

    @Override
    @Transactional
    public ResponseResult submitExam(Long userId, SubmitExamDTO dto) {
        Long recordId = dto.getRecordId();
        if (recordId == null || dto.getAnswers() == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_ERROR, "参数错误");
        }

        // 1. 获取考试记录并校验
        UserExamRecord record = this.getById(recordId);
        if (record == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "考试记录不存在");
        }
        if (!record.getUserId().equals(userId)) {
            return ResponseResult.errorResult(AppHttpCodeEnum.NO_OPERATOR_AUTH, "无权操作此记录");
        }
        if (record.getStatus() != 1) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_ERROR, "考试状态不正确（可能已提交）");
        }

        // 2. 获取试卷中的题目配置 (含标准答案和该题在试卷中的分值)
        List<PaperQuestionRel> rels = paperQuestionRelService.list(
                new LambdaQueryWrapper<PaperQuestionRel>().eq(PaperQuestionRel::getPaperId, record.getPaperId())
        );
        if (rels.isEmpty()) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "试卷中没有题目");
        }

        List<Long> questionIds = rels.stream().map(PaperQuestionRel::getQuestionId).collect(Collectors.toList());
        List<Question> questions = questionService.list(
                new LambdaQueryWrapper<Question>().in(Question::getId, questionIds)
        );

        // 构建 Map 方便快速查找
        Map<Long, Question> questionMap = questions.stream().collect(Collectors.toMap(Question::getId, q -> q));
        Map<Long, PaperQuestionRel> relMap = rels.stream().collect(Collectors.toMap(PaperQuestionRel::getQuestionId, r -> r));

        // 3. 判卷逻辑
        BigDecimal totalScore = BigDecimal.ZERO;
        List<UserAnswerDetail> answerDetails = new ArrayList<>();
        Date now = new Date();

        for (UserAnswerItemDTO item : dto.getAnswers()) {
            String rawUserAns = item.getUserAnswer();
            System.out.println(">>> 题目ID: " + item.getQuestionId() + " | 用户原始答案: [" + rawUserAns + "]");

            Long qId = item.getQuestionId();
            Question q = questionMap.get(qId);
            PaperQuestionRel rel = relMap.get(qId);

            if (q == null || rel == null) {
                continue;
            }

            UserAnswerDetail detail = new UserAnswerDetail();
            detail.setRecordId(recordId);
            detail.setQuestionId(qId);
            detail.setUserAnswer(rawUserAns);
            detail.setTimeSpent(item.getTimeSpent() != null ? item.getTimeSpent() : 0);

            // --- 【核心修改】智能判分逻辑 ---
            String userAns = (rawUserAns != null ? rawUserAns.trim() : "");
            String correctAns = (q.getAnswer() != null ? q.getAnswer().trim() : "");

            boolean isCorrect = false;

            // 判断是否为多选题 (假设 type 2 或 4 为多选，请根据你数据库的实际定义调整)
            // 常见定义: 1-单选, 2-多选, 3-判断, 4-填空/简答 (如果4是多选请保留，如果是填空则去掉)
            // 这里假设 2 是典型的多选题
            if (q.getType() != null && q.getType() == 2) {
                System.out.println(">>> [逻辑] 进入【多选题】判分逻辑...");

                // === 多选题逻辑：忽略顺序和空格 ===
                if (userAns.isEmpty()) {
                    isCorrect = false;
                } else {
                    // 1. 去除所有空格 (防止 "A, C" 和 "A,C" 不一致)
                    String cleanUser = userAns.replaceAll("\\s+", "");
                    String cleanCorrect = correctAns.replaceAll("\\s+", "");

                    // 2. 分割成数组
                    String[] userArr = cleanUser.split(",");
                    String[] correctArr = cleanCorrect.split(",");

                    // 3. 转为 List 并排序
                    List<String> userList = new ArrayList<>(Arrays.asList(userArr));
                    List<String> correctList = new ArrayList<>(Arrays.asList(correctArr));

                    Collections.sort(userList);
                    Collections.sort(correctList);

                    // 4. 比对集合内容
                    isCorrect = userList.equals(correctList);
                }
            } else {
                // === 单选题/判断题/填空题逻辑：严格匹配 (已 trim) ===
                // 对于填空题，如果需要忽略中间空格，也可以加上 replaceAll("\\s+", "")
                isCorrect = correctAns.equals(userAns);
            }
            // -----------------------------

            detail.setIsCorrect(isCorrect ? 1 : 0);

            BigDecimal scoreObtained = isCorrect ? rel.getScore() : BigDecimal.ZERO;
            detail.setScoreObtained(scoreObtained);

            if (isCorrect) {
                totalScore = totalScore.add(scoreObtained);
            }
            System.out.println(">>> [判分调试] 题目ID: " + qId);
            System.out.println(">>> [判分调试] 题型 Type: " + q.getType());
            System.out.println(">>> [判分调试] 用户答案: [" + userAns + "]");
            System.out.println(">>> [判分调试] 标准答案: [" + correctAns + "]");
            answerDetails.add(detail);
        }

        // 4. 保存答题详情
        if (!answerDetails.isEmpty()) {
            for (UserAnswerDetail ad : answerDetails) {
                userAnswerDetailMapper.insert(ad);
            }
        }

        // 5. 更新考试记录
        long usedSeconds = (now.getTime() - record.getStartTime().getTime()) / 1000;

        // 计算及格线 (总分的 60%)
        BigDecimal fullScore = rels.stream().map(PaperQuestionRel::getScore).reduce(BigDecimal.ZERO, BigDecimal::add);
        int isPassed = 0;
        if (fullScore.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal passLine = fullScore.multiply(new BigDecimal("0.6"));
            if (totalScore.compareTo(passLine) >= 0) {
                isPassed = 1;
            }
        }

        record.setStatus(3); // 3-判卷完成
        record.setSubmitTime(now);
        record.setUsedSeconds((int) usedSeconds);
        record.setScore(totalScore);
        record.setIsPassed(isPassed);
        record.setUpdatedAt(now);

        this.updateById(record);

        Map<String, Object> result = new HashMap<>();
        result.put("score", totalScore);
        result.put("isPassed", isPassed);
        result.put("usedSeconds", usedSeconds);

        return ResponseResult.okResult(result);
    }

    @Override
    public ResponseResult getExamRecords(Long userId, Integer pageNum, Integer pageSize) {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<UserExamRecord> page =
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(pageNum, pageSize);

        LambdaQueryWrapper<UserExamRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserExamRecord::getUserId, userId);
        wrapper.orderByDesc(UserExamRecord::getCreatedAt);

        com.baomidou.mybatisplus.extension.plugins.pagination.Page<UserExamRecord> resultPage = this.page(page, wrapper);

        List<UserExamRecordVO> voList = resultPage.getRecords().stream().map(r -> {
            UserExamRecordVO vo = new UserExamRecordVO();
            vo.setId(r.getId());
            vo.setUserId(r.getUserId());
            vo.setPaperId(r.getPaperId());
            vo.setScore(r.getScore());
            vo.setStatus(r.getStatus());
            vo.setStartTime(r.getStartTime());
            vo.setSubmitTime(r.getSubmitTime());
            vo.setUsedSeconds(r.getUsedSeconds());
            vo.setAttemptNumber(r.getAttemptNumber());
            vo.setIsPassed(r.getIsPassed());
            // 如需试卷名称，可在此处调用 examPaperService 获取
            return vo;
        }).collect(Collectors.toList());

        com.system.vo.PageVo<UserExamRecordVO> pageVo = new com.system.vo.PageVo<>(
                voList,
                resultPage.getTotal(),
                pageNum,
                pageSize
        );

        return ResponseResult.okResult(pageVo);
    }

    @Override
    public ResponseResult getExamRecordDetail(Long userId, Long recordId) {
        UserExamRecord record = this.getById(recordId);
        if (record == null || !record.getUserId().equals(userId)) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "记录不存在或无权限");
        }

        List<UserAnswerDetail> details = userAnswerDetailMapper.selectList(
                new LambdaQueryWrapper<UserAnswerDetail>().eq(UserAnswerDetail::getRecordId, recordId)
        );

        UserExamRecordVO vo = new UserExamRecordVO();
        vo.setId(record.getId());
        vo.setScore(record.getScore());
        vo.setStatus(record.getStatus());
        vo.setStartTime(record.getStartTime());
        vo.setSubmitTime(record.getSubmitTime());
        vo.setUsedSeconds(record.getUsedSeconds());
        vo.setIsPassed(record.getIsPassed());
        // 补充 userId 和 paperId 以便前端展示（如果 VO 中有这些字段）
        vo.setUserId(record.getUserId());
        vo.setPaperId(record.getPaperId());

        List<UserExamRecordVO.UserAnswerDetailVO> detailVos = details.stream().map(d -> {
            UserExamRecordVO.UserAnswerDetailVO dVo = new UserExamRecordVO.UserAnswerDetailVO();
            dVo.setQuestionId(d.getQuestionId());
            dVo.setUserAnswer(d.getUserAnswer());
            dVo.setIsCorrect(d.getIsCorrect());
            dVo.setScoreObtained(d.getScoreObtained());

            Question q = questionService.getById(d.getQuestionId());
            if (q != null) {
                dVo.setQuestionContent(q.getContent());
                // 只有判卷完成后才返回正确答案
                if (record.getStatus() >= 3) {
                    dVo.setCorrectAnswer(q.getAnswer());
                }
            }
            return dVo;
        }).collect(Collectors.toList());

        vo.setAnswerDetails(detailVos);

        return ResponseResult.okResult(vo);
    }
}