package com.system.controller;

import com.system.annotation.RequireAuth;
import com.system.dto.exam.QuestionUpdateDTO;
import com.system.dto.exam.*;
import com.system.entity.ExamPaper;
import com.system.entity.Question;
import com.system.entity.ResponseResult;
import com.system.entity.Subject;
import com.system.service.ExamPaperService;
import com.system.service.ExamSessionService;
import com.system.service.QuestionService;
import com.system.service.SubjectService;
import com.system.utils.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/exam/teacher")
public class TeacherExamController {

    @Autowired private SubjectService subjectService;
    @Autowired private QuestionService questionService;
    @Autowired private ExamPaperService examPaperService;
    @Autowired private ExamSessionService examSessionService;
    @Autowired private JwtUtil jwtUtil;

    private Long getCurrentUserId(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) return null;
        String token = authHeader.substring(7);
        return Long.parseLong(jwtUtil.getUserIdFromToken(token));
    }

    // --- 科目管理 ---
    @PostMapping("/createSubject")
    @RequireAuth
    public ResponseResult createSubject(@RequestBody com.system.entity.Subject subject) {
        return subjectService.createSubject(subject);
    }
    @PutMapping("/subject/update")
    @RequireAuth
    public ResponseResult updateSubject(@RequestBody SubjectUpdateDTO dto) {
        return subjectService.updateSubject(dto);
    }

    @DeleteMapping("/subject/{id}")
    @RequireAuth
    public ResponseResult deleteSubject(@PathVariable Long id) {
        return subjectService.deleteSubject(id);
    }

    @PostMapping("/subject/list")
    @RequireAuth
    public ResponseResult getSubjectList(@RequestBody SubjectQueryDTO dto) {
        return subjectService.getSubjectList(dto);
    }

    @GetMapping("/subject/{id}")
    @RequireAuth
    public ResponseResult getSubjectDetail(@PathVariable Long id) {
        return subjectService.getSubjectDetail(id);
    }

    @GetMapping("/subject/simple")
    public ResponseResult getSubjectSimple() {
        List<Subject> list = subjectService.list();
        return ResponseResult.okResult(list);
    }
    // --- 题目管理 ---
    @PostMapping("/createQuestion")
    @RequireAuth
    public ResponseResult createQuestion(@RequestBody QuestionDTO dto, @RequestHeader("Authorization") String authHeader) {
        Long userId = getCurrentUserId(authHeader);
        // 可以在 DTO 中添加 created_by，或在 service 中注入 userId
        // 这里假设 Question 表没有 created_by 字段，否则需要在 service 中设置
        return questionService.createQuestion(dto);
    }
    @PutMapping("/updateQuestion")
    @RequireAuth
    public ResponseResult updateQuestion(@RequestBody QuestionUpdateDTO dto) {
        return questionService.updateQuestion(dto);
    }

    @DeleteMapping("/question/{id}")
    @RequireAuth
    public ResponseResult deleteQuestion(@PathVariable Long id) {
        return questionService.deleteQuestion(id);
    }

    @PostMapping("/question/list")
    @RequireAuth
    public ResponseResult getQuestionList(@RequestBody QuestionQueryDTO dto) {
        return questionService.getQuestionList(dto);
    }

    @GetMapping("/question/{id}")
    @RequireAuth
    public ResponseResult getQuestionDetail(@PathVariable Long id) {
        return questionService.getQuestionDetail(id);
    }

    @GetMapping("/question/simple")
    public ResponseResult getQuestionSimple() {
        List<Question> list = questionService.list();
        return ResponseResult.okResult(list);
    }
    // --- 试卷管理 ---
    @PostMapping("/paper/create")
    @RequireAuth
    public ResponseResult createPaper(@RequestHeader("Authorization") String authHeader, @RequestBody PaperCreateDTO dto) {
        Long userId = getCurrentUserId(authHeader);
        return examPaperService.createPaper(dto, userId);
    }

    @PutMapping("/paper/update")
    @RequireAuth
    public ResponseResult updatePaper(@RequestBody PaperUpdateDTO dto) {
        return examPaperService.updatePaper(dto);
    }

    @DeleteMapping("/paper/{id}")
    @RequireAuth
    public ResponseResult deletePaper(@PathVariable Long id) {
        return examPaperService.deletePaper(id);
    }

    @PostMapping("/paper/list")
    @RequireAuth
    public ResponseResult getPaperList(@RequestBody PageQueryDTO dto) {
        return examPaperService.getPaperList(dto);
    }

    @GetMapping("/paper/{id}")
    @RequireAuth
    public ResponseResult getPaperDetail(@PathVariable Long id) {
        return examPaperService.getPaperDetail(id);
    }

    @GetMapping("/paper/simple")
    public ResponseResult getPaperSimple() {
        List<ExamPaper> list = examPaperService.list();
        return ResponseResult.okResult(list);
    }
    // --- 场次管理 ---
    @PostMapping("/session/create")
    @RequireAuth
    public ResponseResult createSession(@RequestBody SessionCreateDTO dto) {
        return examSessionService.createSession(dto);
    }

    @PutMapping("/session/update")
    @RequireAuth
    public ResponseResult updateSession(@RequestBody SessionUpdateDTO dto) {
        return examSessionService.updateSession(dto);
    }

    @DeleteMapping("/session/{id}")
    @RequireAuth
    public ResponseResult deleteSession(@PathVariable Long id) {
        return examSessionService.deleteSession(id);
    }

    @PostMapping("/session/list")
    @RequireAuth
    public ResponseResult getSessionList(@RequestBody PageQueryDTO dto) {
        return examSessionService.getSessionList(dto);
    }
}