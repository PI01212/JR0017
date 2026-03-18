package com.system.vo.exam;

import lombok.Data;

@Data
public class QuestionVo {
    private Long id;
    private Integer type;
    private String content;
    private String options;
    // 注意：不返回 answer 字段给学生在考试过程中看
}