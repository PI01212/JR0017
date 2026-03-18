package com.system.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.system.dto.exam.SubjectQueryDTO;
import com.system.dto.exam.SubjectUpdateDTO;
import com.system.entity.ResponseResult;
import com.system.entity.Subject;
import com.system.enums.AppHttpCodeEnum;
import com.system.mapper.SubjectMapper;
import com.system.service.SubjectService;
import com.system.utils.BeanCopyUtils;
import com.system.vo.PageVo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Date;

@Service
public class SubjectServiceImpl extends ServiceImpl<SubjectMapper, Subject> implements SubjectService {

    @Override
    @Transactional
    public ResponseResult createSubject(Subject subject) {
        // 1. 参数校验
        if (subject.getName() == null || subject.getName().trim().isEmpty()) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_ERROR, "科目名称不能为空");
        }

        // 2. 检查科目名称是否已存在
        LambdaQueryWrapper<Subject> checkNameWrapper = new LambdaQueryWrapper<>();
        checkNameWrapper.eq(Subject::getName, subject.getName().trim());
        long count = this.count(checkNameWrapper);
        if (count > 0) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_ERROR, "科目名称已存在");
        }

        // 3. 设置默认值
        subject.setName(subject.getName().trim()); // 规范化名称
        subject.setIsActive(1);
        subject.setCreatedAt(new Date());

        // 4. 如果未提供Code，生成一个默认Code
        if (subject.getCode() == null || subject.getCode().trim().isEmpty()) {
            // 可以根据名称生成code，或使用时间戳
            subject.setCode("SUB_" + System.currentTimeMillis());
        } else {
            subject.setCode(subject.getCode().trim());
            // 检查 Code 是否已存在 (可选)
            LambdaQueryWrapper<Subject> checkCodeWrapper = new LambdaQueryWrapper<>();
            checkCodeWrapper.eq(Subject::getCode, subject.getCode());
            if (this.count(checkCodeWrapper) > 0) {
                return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_ERROR, "科目Code已存在");
            }
        }

        // 5. 保存到数据库
        boolean save = this.save(subject);
        if (save) {
            return ResponseResult.okResult(subject.getId());
        }
        return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "创建失败");
    }

    @Override
    @Transactional
    public ResponseResult updateSubject(SubjectUpdateDTO dto) {
        // 1. 参数校验
        if (dto.getId() == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_ERROR, "ID不能为空");
        }
        if (dto.getName() == null || dto.getName().trim().isEmpty()) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_ERROR, "科目名称不能为空");
        }

        // 2. 检查要更新的科目是否存在
        Subject existingSubject = this.getById(dto.getId());
        if (existingSubject == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "科目不存在");
        }

        // 3. 检查新名称是否与其他已存在的科目冲突（排除自身）
        LambdaQueryWrapper<Subject> checkNameWrapper = new LambdaQueryWrapper<>();
        checkNameWrapper.eq(Subject::getName, dto.getName().trim())
                .ne(Subject::getId, dto.getId()); // 排除当前更新的记录
        if (this.count(checkNameWrapper) > 0) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_ERROR, "科目名称已存在");
        }

        // 4. 构建更新对象
        Subject subjectToUpdate = new Subject();
        subjectToUpdate.setId(dto.getId());
        subjectToUpdate.setName(dto.getName().trim());

        // 只更新非空字段
        if (StringUtils.hasText(dto.getCode())) {
            // 检查新 Code 是否与其他已存在的科目冲突（排除自身）
            LambdaQueryWrapper<Subject> checkCodeWrapper = new LambdaQueryWrapper<>();
            checkCodeWrapper.eq(Subject::getCode, dto.getCode().trim())
                    .ne(Subject::getId, dto.getId());
            if (this.count(checkCodeWrapper) > 0) {
                return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_ERROR, "科目Code已存在");
            }
            subjectToUpdate.setCode(dto.getCode().trim());
        }
        if (dto.getDescription() != null) {
            subjectToUpdate.setDescription(dto.getDescription());
        }
        if (dto.getIsActive() != null) {
            subjectToUpdate.setIsActive(dto.getIsActive());
        }
        // 5. 执行更新
        boolean updated = this.updateById(subjectToUpdate);
        if (updated) {
            return ResponseResult.okResult();
        }
        return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR,"更新失败");
    }

    @Override
    @Transactional
    public ResponseResult deleteSubject(Long id) {
        // 1. 参数校验
        if (id == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_ERROR, "ID不能为空");
        }

        // 2. 检查科目是否存在
        Subject existingSubject = this.getById(id);
        if (existingSubject == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "科目不存在");
        }

        // 3. (重要) 检查是否有其他数据关联此科目（例如 Question, ExamPaper 等）
        // 如果有，需要先处理关联数据，否则可能导致数据不一致或违反外键约束。
        // 例如，检查 Question 表中是否有该 subject_id 的记录
        // long questionCount = questionService.count(new LambdaQueryWrapper<Question>().eq(Question::getSubjectId, id));
        // if (questionCount > 0) {
        //     return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "无法删除，该科目下还有题目");
        // }
        // 同理，检查 ExamPaper 表
        // long paperCount = examPaperService.count(new LambdaQueryWrapper<ExamPaper>().eq(ExamPaper::getSubjectId, id));
        // if (paperCount > 0) {
        //     return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "无法删除，该科目下还有试卷");
        // }

        // 4. 执行删除 (这里执行物理删除，根据业务需求也可以改为逻辑删除 set_deleted_at)
        boolean removed = this.removeById(id);
        if (removed) {
            return ResponseResult.okResult();
        }
        return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR,"删除失败");
    }

    @Override
    public ResponseResult getSubjectList(SubjectQueryDTO dto) {
        // 1. 设置分页参数
        int current = dto.getPageNum() != null ? dto.getPageNum() : 1;
        int size = dto.getPageSize() != null ? dto.getPageSize() : 10;
        Page<Subject> page = new Page<>(current, size);

        // 2. 构建查询条件
        LambdaQueryWrapper<Subject> queryWrapper = new LambdaQueryWrapper<>();
        // 按激活状态筛选
        if (dto.getIsActive() != null) {
            queryWrapper.eq(Subject::getIsActive, dto.getIsActive());
        }
        // 按名称关键字筛选
        if (StringUtils.hasText(dto.getKeyword())) {
            queryWrapper.like(Subject::getName, dto.getKeyword());
        }

        // 3. 执行分页查询
        Page<Subject> resultPage = this.page(page, queryWrapper);

        // 4. 封装返回结果
        PageVo pageVo = new PageVo(resultPage.getRecords(), resultPage.getTotal());
        return ResponseResult.okResult(pageVo);
    }

    @Override
    public ResponseResult getSubjectDetail(Long id) {
        // 1. 参数校验
        if (id == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_ERROR, "ID不能为空");
        }

        // 2. 查询详情
        Subject subject = this.getById(id);
        if (subject == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "科目不存在");
        }

        // 3. 直接返回 Subject 对象，或者转换为一个更精简的 VO
        // 如果需要返回特定格式，可以创建 SubjectDetailVo 并使用 BeanCopyUtils 转换
        // SubjectDetailVo vo = BeanCopyUtils.copyBean(subject, SubjectDetailVo.class);

        return ResponseResult.okResult(subject);
    }
}