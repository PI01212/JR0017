package com.system.service;


import com.system.dto.StudentExam.StartExamDTO;
import com.system.dto.StudentExam.SubmitExamDTO;
import com.system.entity.ResponseResult;
import com.system.vo.UserExamRecordVO;

import java.util.List;

public interface UserExamService {

    /**
     * 开始模拟考试
     * @param userId 当前用户ID
     * @param dto 请求参数
     * @return 考试记录ID等信息
     */
    ResponseResult startExam(Long userId, StartExamDTO dto);

    /**
     * 提交试卷并自动判卷
     * @param userId 当前用户ID
     * @param dto 包含答案的请求
     * @return 判卷结果
     */
    ResponseResult submitExam(Long userId, SubmitExamDTO dto);

    /**
     * 获取用户的考试记录列表
     * @param userId 当前用户ID
     * @param pageNum 页码
     * @param pageSize 页大小
     * @return 分页记录
     */
    ResponseResult getExamRecords(Long userId, Integer pageNum, Integer pageSize);

    /**
     * 获取某次考试的详细信息（含答题详情）
     * @param userId 当前用户ID
     * @param recordId 记录ID
     * @return 详细VO
     */
    ResponseResult getExamRecordDetail(Long userId, Long recordId);
}