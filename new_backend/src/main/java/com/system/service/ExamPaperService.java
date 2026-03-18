package com.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.system.dto.exam.*;
import com.system.entity.ResponseResult;
import com.system.entity.ExamPaper;

public interface ExamPaperService extends IService<ExamPaper> {

    /**
     * 创建试卷（含组卷）
     */
    ResponseResult createPaper(PaperCreateDTO dto, Long userId);

    /**
     * 更新试卷基本信息
     */
    ResponseResult updatePaper(PaperUpdateDTO dto);

    /**
     * 删除试卷 (逻辑删除或物理删除，连带删除关联题目关系)
     */
    ResponseResult deletePaper(Long id);

    /**
     * 获取试卷列表 (分页)
     */
    ResponseResult getPaperList(PageQueryDTO dto);

    /**
     * 获取试卷详情 (含题目列表)
     */
    ResponseResult getPaperDetail(Long id);

}