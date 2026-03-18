package com.system.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.system.dto.exam.PageQueryDTO;
import com.system.dto.exam.SessionCreateDTO;
import com.system.dto.exam.SessionUpdateDTO;
import com.system.entity.ExamSession;
import com.system.entity.ResponseResult;
import com.system.enums.AppHttpCodeEnum;
import com.system.mapper.ExamSessionMapper;
import com.system.service.ExamSessionService;
import com.system.utils.BeanCopyUtils;
import com.system.vo.PageVo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

@Service
public class ExamSessionServiceImpl extends ServiceImpl<ExamSessionMapper, ExamSession> implements ExamSessionService {

    private static final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    @Override
    @Transactional
    public ResponseResult createSession(SessionCreateDTO dto) {
        try {
            // 1. 参数校验
            if (!validateSessionTime(dto.getStartTime(), dto.getEndTime())) {
                return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_ERROR, "开始时间必须早于结束时间");
            }

            // 2. 创建实体对象
            ExamSession session = new ExamSession();
            session.setPaperId(dto.getPaperId()); // 关联试卷
            session.setTitle(dto.getTitle());
            session.setStartTime(sdf.parse(dto.getStartTime()));
            session.setEndTime(sdf.parse(dto.getEndTime()));
            session.setDurationMinutes(dto.getDurationMinutes());
            session.setIsPublic(dto.getIsPublic());
            session.setMaxAttempts(1); // 默认最大尝试次数
            session.setStatus(0); // 初始状态设为未开始
            session.setCreatedAt(new Date());

            // 3. 保存到数据库
            this.save(session);

            return ResponseResult.okResult(session.getId());
        } catch (ParseException e) {
            // 解析时间字符串失败
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_ERROR, "时间格式错误，请使用 yyyy-MM-dd HH:mm:ss");
        }
    }

    @Override
    @Transactional
    public ResponseResult updateSession(SessionUpdateDTO dto) {
        try {
            // 1. 参数校验
            if (dto.getId() == null) {
                return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_ERROR, "ID不能为空");
            }

            // 2. 查询是否存在
            ExamSession existingSession = this.getById(dto.getId());
            if (existingSession == null) {
                return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "考试场次不存在");
            }

            // 3. 校验时间逻辑 (如果更新了时间)
            String newStartTimeStr = dto.getStartTime();
            String newEndTimeStr = dto.getEndTime();
            if (newStartTimeStr != null && newEndTimeStr != null) {
                if (!validateSessionTime(newStartTimeStr, newEndTimeStr)) {
                    return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_ERROR, "开始时间必须早于结束时间");
                }
            }

            // 4. 构建更新对象
            ExamSession sessionToUpdate = new ExamSession();
            sessionToUpdate.setId(dto.getId());

            // 只更新非空字段
            if (StringUtils.hasText(dto.getTitle())) {
                sessionToUpdate.setTitle(dto.getTitle());
            }
            if (StringUtils.hasText(newStartTimeStr)) {
                sessionToUpdate.setStartTime(sdf.parse(newStartTimeStr));
            }
            if (StringUtils.hasText(newEndTimeStr)) {
                sessionToUpdate.setEndTime(sdf.parse(newEndTimeStr));
            }
            if (dto.getDurationMinutes() != null) {
                sessionToUpdate.setDurationMinutes(dto.getDurationMinutes());
            }
            if (dto.getIsPublic() != null) {
                sessionToUpdate.setIsPublic(dto.getIsPublic());
            }
            if (dto.getStatus() != null) {
                sessionToUpdate.setStatus(dto.getStatus());
            }

            // 5. 执行更新
            boolean updated = this.updateById(sessionToUpdate);
            if (!updated) {
                return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR,"更新失败");
            }

            return ResponseResult.okResult();

        } catch (ParseException e) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_ERROR, "时间格式错误，请使用 yyyy-MM-dd HH:mm:ss");
        }
    }

    @Override
    @Transactional
    public ResponseResult deleteSession(Long id) {
        // 1. 参数校验
        if (id == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_ERROR, "ID不能为空");
        }

        // 2. 检查是否存在
        ExamSession session = this.getById(id);
        if (session == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "考试场次不存在");
        }

        // 3. (可选) 检查是否有用户已经开始考试或提交过记录
        // 这里需要引入 UserExamRecordService 或 mapper 来查询
        // 如果存在关联记录，则不允许删除或需要先删除关联记录
        // 示例伪代码:
        // long count = userExamRecordService.count(new LambdaQueryWrapper<UserExamRecord>().eq(UserExamRecord::getSessionId, id));
        // if (count > 0) {
        //     return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "无法删除，已有用户参加过此考试");
        // }

        // 4. 执行删除
        boolean removed = this.removeById(id);
        if (!removed) {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR,"删除失败");
        }

        return ResponseResult.okResult();
    }

    @Override
    public ResponseResult getSessionList(PageQueryDTO dto) {
        // 1. 设置分页参数
        int current = dto.getPageNum() != null ? dto.getPageNum() : 1;
        int size = dto.getPageSize() != null ? dto.getPageSize() : 10;
        Page<ExamSession> page = new Page<>(current, size);

        // 2. 构建查询条件
        LambdaQueryWrapper<ExamSession> queryWrapper = new LambdaQueryWrapper<>();
        // 按状态筛选
        if (dto.getStatus() != null) {
            queryWrapper.eq(ExamSession::getStatus, dto.getStatus());
        }
        // 按标题关键字筛选
        if (StringUtils.hasText(dto.getKeyword())) {
            queryWrapper.like(ExamSession::getTitle, dto.getKeyword());
        }
        // 按试卷 ID 筛选 (如果 DTO 中有此字段)
        // if (dto.getPaperId() != null) {
        //     queryWrapper.eq(ExamSession::getPaperId, dto.getPaperId());
        // }

        // 3. 执行分页查询
        Page<ExamSession> resultPage = this.page(page, queryWrapper);

        // 4. 封装返回结果
        PageVo pageVo = new PageVo(resultPage.getRecords(), resultPage.getTotal());
        return ResponseResult.okResult(pageVo);
    }

    /**
     * 辅助方法：校验考试时间
     */
    private boolean validateSessionTime(String startTimeStr, String endTimeStr) {
        try {
            Date startTime = sdf.parse(startTimeStr);
            Date endTime = sdf.parse(endTimeStr);
            return startTime.before(endTime);
        } catch (ParseException e) {
            // 如果时间格式本身错误，这里不应到达，因为 parse 已经在外层捕获
            return false;
        }
    }
}