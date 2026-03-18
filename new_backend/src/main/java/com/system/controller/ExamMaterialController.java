package com.system.controller;

import com.system.annotation.RequireAuth;
import com.system.dto.material.MaterialCreateDTO;
import com.system.dto.material.MaterialPageDTO;
import com.system.dto.material.MaterialUpdateDTO;
import com.system.entity.ResponseResult;
import com.system.service.ExamMaterialService;
import com.system.utils.AuthUtils;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/material")
public class ExamMaterialController {

    @Autowired
    private ExamMaterialService examMaterialService;

    /**
     * 新增资料
     * POST /api/material/create
     */
    @PostMapping("/create")
    @RequireAuth
    public ResponseResult create(@Valid @RequestBody MaterialCreateDTO dto) {
        Long currentUserId = AuthUtils.getCurrentUserId();
        return examMaterialService.createMaterial(dto, currentUserId);
    }

    /**
     * 更新资料
     * PUT /api/material/update
     */
    @PutMapping("/update")
    @RequireAuth
    public ResponseResult update(@Valid @RequestBody MaterialUpdateDTO dto) {
        Long currentUserId = AuthUtils.getCurrentUserId();
        return examMaterialService.updateMaterial(dto, currentUserId);
    }

    /**
     * 删除资料
     * DELETE /api/material/delete/{id}
     */
    @DeleteMapping("/delete/{id}")
    @RequireAuth
    public ResponseResult delete(@PathVariable Long id) {
        Long currentUserId = AuthUtils.getCurrentUserId();
        return examMaterialService.deleteMaterial(id, currentUserId);
    }

    /**
     * 获取详情
     * GET /api/material/{id}
     */
    @GetMapping("/{id}")
    @RequireAuth
    public ResponseResult detail(@PathVariable Long id) {
        return examMaterialService.getMaterialById(id);
    }

    /**
     * 分页列表
     * GET /api/material/list?pageNum=1&pageSize=10&title=xxx&status=1
     */
    @GetMapping("/list")
    @RequireAuth
    public ResponseResult list(MaterialPageDTO dto) {
        return examMaterialService.listMaterials(dto);
    }
}