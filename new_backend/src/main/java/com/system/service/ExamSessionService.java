package com.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.system.dto.exam.PageQueryDTO;
import com.system.dto.exam.SessionCreateDTO;
import com.system.dto.exam.SessionUpdateDTO;
import com.system.entity.ExamSession;
import com.system.entity.ResponseResult;

public interface ExamSessionService extends IService<ExamSession> {
    ResponseResult createSession(SessionCreateDTO dto);

    ResponseResult updateSession(SessionUpdateDTO dto);

    ResponseResult deleteSession(Long id);

    ResponseResult getSessionList(PageQueryDTO dto);
}
