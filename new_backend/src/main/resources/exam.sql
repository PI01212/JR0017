CREATE TABLE `subject` (
                           `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '科目唯一标识',
                           `name` VARCHAR(100) NOT NULL COMMENT '科目名称',
                           `code` VARCHAR(50) NOT NULL UNIQUE COMMENT '科目编码（如 MATH_01）',
                           `description` VARCHAR(500) COMMENT '科目描述',
                           `is_active` TINYINT(1) DEFAULT 1 COMMENT '是否启用：1-启用，0-禁用',
                           `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',

                           PRIMARY KEY (`id`),
                           UNIQUE KEY `uk_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='科目表';
CREATE TABLE `question` (
                            `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '题目唯一标识',
                            `subject_id` BIGINT NOT NULL COMMENT '关联科目ID',
                            `type` TINYINT NOT NULL COMMENT '题目类型：1-单选，2-多选，3-判断，4-填空，5-简答',
                            `content` TEXT NOT NULL COMMENT '题目内容（支持HTML/Markdown）',
                            `options` JSON COMMENT '选项内容（JSON格式，如 [{"key":"A","val":"选项1"},...]，判断题和简答题可为空）',
                            `answer` TEXT NOT NULL COMMENT '标准答案（多选用逗号分隔或JSON，简答为关键词）',
                            `score` DECIMAL(5,2) DEFAULT 0.00 COMMENT '默认分值',
                            `difficulty` TINYINT DEFAULT 1 COMMENT '难度等级：1-易，2-中，3-难',
                            `analysis` TEXT COMMENT '答案解析',
                            `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                            `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',

                            PRIMARY KEY (`id`),
                            KEY `idx_subject_id` (`subject_id`),
                            CONSTRAINT `fk_question_subject` FOREIGN KEY (`subject_id`) REFERENCES `subject` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='题目表';
CREATE TABLE `exam_paper` (
                              `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '试卷唯一标识',
                              `title` VARCHAR(255) NOT NULL COMMENT '试卷标题',
                              `subject_id` BIGINT NOT NULL COMMENT '关联科目ID',
                              `total_score` DECIMAL(5,2) NOT NULL DEFAULT 100.00 COMMENT '试卷总分',
                              `pass_score` DECIMAL(5,2) DEFAULT 60.00 COMMENT '及格分数',
                              `duration_minutes` INT NOT NULL COMMENT '建议考试时长（分钟）',
                              `question_count` INT NOT NULL COMMENT '题目总数',
                              `status` TINYINT DEFAULT 0 COMMENT '状态：0-草稿，1-发布，2-归档',
                              `created_by` BIGINT COMMENT '创建者用户ID（关联user.id）',
                              `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',

                              PRIMARY KEY (`id`),
                              KEY `idx_subject_id` (`subject_id`),
                              CONSTRAINT `fk_paper_subject` FOREIGN KEY (`subject_id`) REFERENCES `subject` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='试卷模板表';
CREATE TABLE `paper_question_rel` (
                                      `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '关联ID',
                                      `paper_id` BIGINT NOT NULL COMMENT '试卷ID',
                                      `question_id` BIGINT NOT NULL COMMENT '题目ID',
                                      `order_num` INT NOT NULL COMMENT '题目在试卷中的显示顺序',
                                      `score` DECIMAL(5,2) NOT NULL COMMENT '该题目在此试卷中的分值（可覆盖题目默认分）',

                                      PRIMARY KEY (`id`),
                                      UNIQUE KEY `uk_paper_question` (`paper_id`, `question_id`),
                                      KEY `idx_paper_id` (`paper_id`),
                                      CONSTRAINT `fk_rel_paper` FOREIGN KEY (`paper_id`) REFERENCES `exam_paper` (`id`) ON DELETE CASCADE,
                                      CONSTRAINT `fk_rel_question` FOREIGN KEY (`question_id`) REFERENCES `question` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='试卷题目关联表';
CREATE TABLE `exam_session` (
                                `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '考试场次ID',
                                `paper_id` BIGINT NOT NULL COMMENT '关联试卷模板ID',
                                `title` VARCHAR(255) NOT NULL COMMENT '考试场次名称（如：2026年3月模拟考）',
                                `start_time` DATETIME NOT NULL COMMENT '考试开始时间',
                                `end_time` DATETIME NOT NULL COMMENT '考试结束时间',
                                `duration_minutes` INT NOT NULL COMMENT '实际允许答题时长（分钟）',
                                `max_attempts` INT DEFAULT 1 COMMENT '最大允许尝试次数',
                                `is_public` TINYINT(1) DEFAULT 0 COMMENT '是否公开：1-所有用户可见，0-指定用户可见',
                                `status` TINYINT DEFAULT 0 COMMENT '状态：0-未开始，1-进行中，2-已结束，3-已取消',
                                `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',

                                PRIMARY KEY (`id`),
                                KEY `idx_paper_id` (`paper_id`),
                                KEY `idx_time_range` (`start_time`, `end_time`),
                                CONSTRAINT `fk_session_paper` FOREIGN KEY (`paper_id`) REFERENCES `exam_paper` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考试场次表';
CREATE TABLE `user_exam_record` (
                                    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录ID',
                                    `user_id` BIGINT NOT NULL COMMENT '用户ID（关联user.id）',
                                    `session_id` BIGINT NOT NULL COMMENT '考试场次ID',
                                    `paper_id` BIGINT NOT NULL COMMENT '冗余字段：试卷ID，方便查询',
                                    `score` DECIMAL(5,2) DEFAULT 0.00 COMMENT '最终得分',
                                    `status` TINYINT DEFAULT 0 COMMENT '状态：0-未开始，1-考试中，2-已提交，3-系统判卷完成，4-人工阅卷中',
                                    `start_time` DATETIME COMMENT '用户实际开始答题时间',
                                    `submit_time` DATETIME COMMENT '用户实际提交时间',
                                    `used_seconds` INT DEFAULT 0 COMMENT '实际用时（秒）',
                                    `attempt_number` INT DEFAULT 1 COMMENT '第几次尝试',
                                    `is_passed` TINYINT(1) DEFAULT 0 COMMENT '是否及格：1-是，0-否',
                                    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',

                                    PRIMARY KEY (`id`),
                                    UNIQUE KEY `uk_user_session_attempt` (`user_id`, `session_id`, `attempt_number`),
                                    KEY `idx_user_id` (`user_id`),
                                    KEY `idx_session_id` (`session_id`),
                                    CONSTRAINT `fk_record_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
                                    CONSTRAINT `fk_record_session` FOREIGN KEY (`session_id`) REFERENCES `exam_session` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户考试记录表';
CREATE TABLE `user_answer_detail` (
                                      `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '详情ID',
                                      `record_id` BIGINT NOT NULL COMMENT '关联考试记录ID',
                                      `question_id` BIGINT NOT NULL COMMENT '题目ID',
                                      `user_answer` TEXT COMMENT '用户提交的答案',
                                      `is_correct` TINYINT(1) DEFAULT 0 COMMENT '是否正确：1-是，0-否，NULL-待判卷',
                                      `score_obtained` DECIMAL(5,2) DEFAULT 0.00 COMMENT '该题得分',
                                      `time_spent` INT DEFAULT 0 COMMENT '该题耗时（秒，可选，前端统计）',

                                      PRIMARY KEY (`id`),
                                      KEY `idx_record_id` (`record_id`),
                                      KEY `idx_question_id` (`question_id`),
                                      CONSTRAINT `fk_detail_record` FOREIGN KEY (`record_id`) REFERENCES `user_exam_record` (`id`) ON DELETE CASCADE,
                                      CONSTRAINT `fk_detail_question` FOREIGN KEY (`question_id`) REFERENCES `question` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户答题详情表';

ALTER TABLE user_exam_record MODIFY COLUMN session_id BIGINT NULL;