package com.system.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.system.dto.Notice.NoticeCreateDTO;
import com.system.dto.Notice.NoticePageDTO;
import com.system.dto.Notice.NoticeUpdateDTO;
import com.system.entity.ResponseResult;
import com.system.entity.SystemNotice;
import com.system.enums.AppHttpCodeEnum;
import com.system.mapper.SystemNoticeMapper;
import com.system.service.SystemNoticeService;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class SystemNoticeServiceImpl extends ServiceImpl<SystemNoticeMapper, SystemNotice> implements SystemNoticeService {

    @Autowired
    private SystemNoticeMapper systemNoticeMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseResult createNotice(NoticeCreateDTO dto, Long userId) {
        SystemNotice notice = new SystemNotice();
        notice.setTitle(dto.getTitle());
        notice.setContent(dto.getContent());
        notice.setPriority(dto.getPriority());
        notice.setStatus(1); // 默认启用
        notice.setCreatedBy(userId);
        notice.setCreatedAt(LocalDateTime.now());

        int result = systemNoticeMapper.insert(notice);
        if (result <= 0) {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "创建公告失败");
        }

        return ResponseResult.okResult(notice.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseResult updateNotice(NoticeUpdateDTO dto, Long userId) {
        SystemNotice existing = systemNoticeMapper.selectById(dto.getId());
        if (existing == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "公告不存在");
        }

        existing.setTitle(dto.getTitle());
        existing.setContent(dto.getContent());
        existing.setPriority(dto.getPriority());
        existing.setStatus(dto.getStatus());
        existing.setUpdatedBy(userId);
        existing.setUpdatedAt(LocalDateTime.now());

        int result = systemNoticeMapper.updateById(existing);
        if (result <= 0) {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "更新公告失败");
        }

        return ResponseResult.okResult("更新成功");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseResult deleteNotice(Long noticeId, Long userId) {
        SystemNotice existing = systemNoticeMapper.selectById(noticeId);
        if (existing == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "公告不存在");
        }

        int result = systemNoticeMapper.deleteById(noticeId);
        if (result <= 0) {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "删除公告失败");
        }

        return ResponseResult.okResult("删除成功");
    }

    @Override
    public ResponseResult getNoticeById(Long noticeId) {
        SystemNotice notice = systemNoticeMapper.selectById(noticeId);
        if (notice == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "公告不存在");
        }
        return ResponseResult.okResult(notice);
    }

    @Override
    public ResponseResult listNotices(NoticePageDTO dto) {
        Page<SystemNotice> page = new Page<>(dto.getPageNum(), dto.getPageSize());

        LambdaQueryWrapper<SystemNotice> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(dto.getTitle() != null, SystemNotice::getTitle, dto.getTitle())
                .eq(dto.getPriority() != null, SystemNotice::getPriority, dto.getPriority())
                .eq(dto.getStatus() != null, SystemNotice::getStatus, dto.getStatus())
                .orderByDesc(SystemNotice::getCreatedAt); // 按创建时间倒序

        Page<SystemNotice> resultPage = systemNoticeMapper.selectPage(page, wrapper);

        return ResponseResult.okResult(resultPage);
    }
}