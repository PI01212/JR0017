package com.system.controller;

import com.system.dto.exam.*;
import com.system.entity.ExamPaper;
import com.system.entity.ResponseResult;
import com.system.service.PaperQuestionRelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 试卷题目关联 前端控制器
 * </p>
 *
 * @author system
 * @since 2026-03-15
 */
@RestController
@RequestMapping("/exam/paper-question-rel")
public class PaperQuestionRelController {

    @Autowired
    private PaperQuestionRelService paperQuestionRelService;
    /**
     * 向试卷中添加题目
     */
    @PostMapping("/add-questions")
    public ResponseResult addQuestionsToPaper(@RequestParam Long paperId, @RequestBody List<PaperAddQuestionDTO> questions) {
        return paperQuestionRelService.addQuestionsToPaper(paperId, questions);
    }

    /**
     * 从试卷中移除题目
     */
    @DeleteMapping("/remove-questions")
    public ResponseResult removeQuestionsFromPaper(@RequestParam Long paperId, @RequestBody List<Long> questionIds) {
        return paperQuestionRelService.removeQuestionsFromPaper(paperId, questionIds);
    }

    /**
     * 更新试卷中的题目信息（如分数、序号等）
     */
    @PutMapping("/update-question")
    public ResponseResult updateQuestionInPaper(@RequestBody PaperUpdateQuestionDTO dto) {
        return paperQuestionRelService.updateQuestionInPaper(dto);
    }

    /**
     * 获取试卷中的所有题目详情
     */
    @GetMapping("/get-paper-questions/{paperId}")
    public ResponseResult getPaperQuestions(@PathVariable Long paperId) {
        return paperQuestionRelService.getPaperQuestions(paperId);
    }
}