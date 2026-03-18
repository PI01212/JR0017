package com.system.controller;

import com.system.dto.Notice.NoticeCreateDTO;
import com.system.dto.Notice.NoticePageDTO;
import com.system.dto.Notice.NoticeUpdateDTO;
import com.system.entity.ResponseResult;
import com.system.service.SystemNoticeService;
import com.system.utils.AuthUtils;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;



@RestController
@RequestMapping("/notice")
public class SystemNoticeController {

    @Autowired
    private SystemNoticeService systemNoticeService;

    @PostMapping("/create")
    public ResponseResult createNotice(@Valid @RequestBody NoticeCreateDTO dto) {
        // 假设从SecurityContext或Token中获取userId
        Long userId = AuthUtils.getCurrentUserId();
        return systemNoticeService.createNotice(dto, userId);
    }

    @PutMapping("/update")
    public ResponseResult updateNotice(@Valid @RequestBody NoticeUpdateDTO dto) {
        Long userId = AuthUtils.getCurrentUserId();
        return systemNoticeService.updateNotice(dto, userId);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseResult deleteNotice(@PathVariable Long id) {
        Long userId = AuthUtils.getCurrentUserId();
        return systemNoticeService.deleteNotice(id, userId);
    }

    @GetMapping("/{id}")
    public ResponseResult getNoticeById(@PathVariable Long id) {
        return systemNoticeService.getNoticeById(id);
    }

    @GetMapping("/list")
    public ResponseResult listNotices(NoticePageDTO dto) {
        return systemNoticeService.listNotices(dto);
    }
}