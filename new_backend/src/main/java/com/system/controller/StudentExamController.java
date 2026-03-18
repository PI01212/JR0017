package com.system.controller;


import com.system.annotation.RequireAuth;
import com.system.dto.StudentExam.StartExamDTO;
import com.system.dto.StudentExam.SubmitExamDTO;
import com.system.entity.ResponseResult;
import com.system.enums.AppHttpCodeEnum;
import com.system.service.UserExamService;
import com.system.utils.AuthUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 学生考试控制器
 */
@RestController
@RequestMapping("/student/exam")
public class StudentExamController {

    @Autowired
    private UserExamService userExamService;

    /**
     * 开始考试
     * POST /student/exam/start
     */
    @PostMapping("/start")
    @RequireAuth
    public ResponseResult startExam(@RequestBody StartExamDTO dto) {
        // 从上下文获取当前登录用户ID (假设通过拦截器或注解已放入 ThreadLocal 或 RequestAttribute)
        // 这里模拟从安全上下文获取，实际项目中请替换为真实的获取方式

        Long userId = getCurrentUserId();
        if (userId == null) {
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.NO_OPERATOR_AUTH);
        }
        return userExamService.startExam(userId, dto);
    }

    /**
     * 提交试卷
     * POST /student/exam/submit
     */
    @PostMapping("/submit")
    @RequireAuth
    public ResponseResult submitExam(@RequestBody SubmitExamDTO dto) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.NO_OPERATOR_AUTH);
        }
        return userExamService.submitExam(userId, dto);
    }

    /**
     * 获取我的考试记录列表
     * GET /student/exam/records?pageNum=1&pageSize=10
     */
    @GetMapping("/records")
    @RequireAuth
    public ResponseResult getRecords(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.NO_OPERATOR_AUTH);
        }
        return userExamService.getExamRecords(userId, pageNum, pageSize);
    }

    /**
     * 查看某次考试详情（含答题情况）
     * GET /student/exam/record/{recordId}
     */
    @GetMapping("/record/{recordId}")
    @RequireAuth
    public ResponseResult getRecordDetail(@PathVariable Long recordId) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.NO_OPERATOR_AUTH);
        }
        return userExamService.getExamRecordDetail(userId, recordId);
    }

    // 辅助方法：获取当前登录用户ID
    private Long getCurrentUserId() {
        Long userId = AuthUtils.getCurrentUserId();
        return userId; // 模拟用户ID 1
    }
}