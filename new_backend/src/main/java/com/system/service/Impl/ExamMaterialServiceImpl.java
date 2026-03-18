package com.system.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.system.dto.material.MaterialCreateDTO;
import com.system.dto.material.MaterialPageDTO;
import com.system.dto.material.MaterialUpdateDTO;
import com.system.entity.ExamMaterial;
import com.system.entity.ResponseResult;
import com.system.enums.AppHttpCodeEnum;
import com.system.mapper.ExamMaterialMapper;
import com.system.service.ExamMaterialService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class ExamMaterialServiceImpl extends ServiceImpl<ExamMaterialMapper, ExamMaterial> implements ExamMaterialService {

    @Autowired
    private ExamMaterialMapper examMaterialMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseResult createMaterial(MaterialCreateDTO dto, Long userId) {
        // 1. 严格校验 userId
        if (userId == null) {
            // 这种情况说明 AuthUtils.getCurrentUserId() 没拿到值
            // 可能是 Token 过期、解析失败、或者 ThreadLocal 没传进去
            return ResponseResult.errorResult(AppHttpCodeEnum.NEED_LOGIN, "用户未登录或会话已过期 (userId is null)");
        }

        ExamMaterial material = new ExamMaterial();
        material.setUserId(userId);
        material.setTitle(dto.getTitle());
        material.setImageUrl(dto.getImageUrl());
        material.setContent(dto.getContent());
        material.setStatus(1);
        material.setCreateTime(LocalDateTime.now());
        material.setUpdateTime(LocalDateTime.now());

        // 2. 执行保存
        // 如果这里还是报错说 user_id 没默认值，那只能是 material.getUserId() 在这之前变成了 null
        // 可以在这里加个断言
        if (material.getUserId() == null) {
            throw new IllegalStateException("Bug: Entity userId became null before saving!");
        }

        boolean success = save(material);

        if (!success) {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "创建资料失败");
        }

        return ResponseResult.okResult(material.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseResult updateMaterial(MaterialUpdateDTO dto, Long userId) {
        // 1. 查询原数据
        ExamMaterial existing = getById(dto.getId());
        if (existing == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "资料不存在");
        }

//        // 2. 权限校验：只能修改自己的资料 (根据业务需求决定是否放开)
//        if (!existing.getUserId().equals(userId)) {
//            return ResponseResult.errorResult(AppHttpCodeEnum.NO_OPERATOR_AUTH, "无权修改该资料");
//        }

        // 3. 更新字段
        existing.setTitle(dto.getTitle());
        existing.setImageUrl(dto.getImageUrl());
        existing.setContent(dto.getContent());
        existing.setStatus(dto.getStatus());
        existing.setUpdateTime(LocalDateTime.now());

        boolean success = updateById(existing);
        if (!success) {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "更新资料失败");
        }
        return ResponseResult.okResult("更新成功");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseResult deleteMaterial(Long id, Long userId) {
        ExamMaterial existing = getById(id);
        if (existing == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "资料不存在");
        }

//        // 权限校验：只能删除自己的资料
//        if (!existing.getUserId().equals(userId)) {
//            return ResponseResult.errorResult(AppHttpCodeEnum.NO_OPERATOR_AUTH, "无权删除该资料");
//        }

        boolean success = removeById(id);
        if (!success) {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "删除资料失败");
        }
        return ResponseResult.okResult("删除成功");
    }

    @Override
    public ResponseResult getMaterialById(Long id) {
        ExamMaterial material = getById(id);
        if (material == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "资料不存在");
        }
        return ResponseResult.okResult(material);
    }

    @Override
    public ResponseResult listMaterials(MaterialPageDTO dto) {
        Page<ExamMaterial> page = new Page<>(dto.getPageNum(), dto.getPageSize());

        LambdaQueryWrapper<ExamMaterial> wrapper = new LambdaQueryWrapper<>();
        // 模糊查询标题
        wrapper.like(dto.getTitle() != null && !dto.getTitle().isEmpty(), ExamMaterial::getTitle, dto.getTitle());
        // 精确查询状态
        wrapper.eq(dto.getStatus() != null, ExamMaterial::getStatus, dto.getStatus());
        // 按更新时间倒序
        wrapper.orderByDesc(ExamMaterial::getUpdateTime);

        Page<ExamMaterial> resultPage = page(page, wrapper);
        return ResponseResult.okResult(resultPage);
    }
}