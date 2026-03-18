package com.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.system.dto.exam.SubjectQueryDTO;
import com.system.dto.exam.SubjectUpdateDTO;
import com.system.entity.ResponseResult;
import com.system.entity.Subject;

public interface SubjectService extends IService<Subject> {
    /**
     * 创建科目
     */
    ResponseResult createSubject(Subject subject);

    ResponseResult updateSubject(SubjectUpdateDTO dto);

    ResponseResult deleteSubject(Long id);

    ResponseResult getSubjectList(SubjectQueryDTO dto);

    ResponseResult getSubjectDetail(Long id);
}