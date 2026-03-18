package com.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("exam_material")
public class ExamMaterial {
    @TableId(type = IdType.AUTO) // 确保数据库自增
    private Long id;

    private Long userId;
    private String title;
    private String imageUrl; // 支持单张或多张(逗号分隔)
    private String content;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Integer status; // 0-禁用, 1-启用
}