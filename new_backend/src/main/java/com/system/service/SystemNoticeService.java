package com.system.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.system.dto.Notice.NoticeCreateDTO;
import com.system.dto.Notice.NoticePageDTO;
import com.system.dto.Notice.NoticeUpdateDTO;
import com.system.entity.ResponseResult;
import com.system.entity.SystemNotice;

public interface SystemNoticeService {
    ResponseResult createNotice(NoticeCreateDTO dto, Long userId);

    ResponseResult updateNotice(NoticeUpdateDTO dto, Long userId);

    ResponseResult deleteNotice(Long noticeId, Long userId);

    ResponseResult getNoticeById(Long noticeId);

    ResponseResult listNotices(NoticePageDTO dto);
}