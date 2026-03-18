package com.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.system.dto.exam.QuestionUpdateDTO;
import com.system.dto.exam.QuestionDTO;
import com.system.dto.exam.QuestionQueryDTO;
import com.system.entity.Question;
import com.system.entity.ResponseResult;

public interface QuestionService extends IService<Question> {
    /**
     * 录入题目
     */
    ResponseResult createQuestion(QuestionDTO dto);

    ResponseResult updateQuestion(QuestionUpdateDTO dto);

    ResponseResult deleteQuestion(Long id);

    ResponseResult getQuestionList(QuestionQueryDTO dto);

    ResponseResult getQuestionDetail(Long id);
}