package com.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.system.entity.UserExamRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.springframework.data.repository.query.Param;

@Mapper
public interface UserExamRecordMapper extends BaseMapper<UserExamRecord> {
    @Select("SELECT MAX(attempt_number) FROM user_exam_record WHERE user_id = #{userId} AND paper_id = #{paperId}")
    Integer selectMaxAttempt(@Param("userId") Long userId, @Param("paperId") Long paperId);
}