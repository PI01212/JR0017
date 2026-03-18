package com.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.system.entity.ExamMaterial;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ExamMaterialMapper extends BaseMapper<ExamMaterial> {
    // MyBatis-Plus BaseMapper 已包含基本的 CRUD 方法，无需额外编写
}