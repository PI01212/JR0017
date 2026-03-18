package com.system.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.system.dto.material.MaterialCreateDTO;
import com.system.dto.material.MaterialPageDTO;
import com.system.dto.material.MaterialUpdateDTO;
import com.system.entity.ExamMaterial;
import com.system.entity.ResponseResult;

public interface ExamMaterialService {
    /**
     * 新增资料
     */
    ResponseResult createMaterial(MaterialCreateDTO dto, Long userId);

    /**
     * 更新资料
     */
    ResponseResult updateMaterial(MaterialUpdateDTO dto, Long userId);

    /**
     * 删除资料 (逻辑删除或物理删除，这里演示物理删除)
     */
    ResponseResult deleteMaterial(Long id, Long userId);

    /**
     * 获取详情
     */
    ResponseResult getMaterialById(Long id);

    /**
     * 分页列表
     */
    ResponseResult listMaterials(MaterialPageDTO dto);
}