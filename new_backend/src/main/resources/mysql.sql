use training;

CREATE TABLE `user` (
                        `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户唯一标识',
                        `username` VARCHAR(255) NOT NULL UNIQUE COMMENT '用户名（唯一）',
                        `account` VARCHAR(255) COMMENT '用户昵称（可选）',
                        `password_hash` VARCHAR(255) NOT NULL COMMENT 'MD5加密后的密码',
                        `email` VARCHAR(255) COMMENT '邮箱地址（可选）',
                        `address` VARCHAR(500) COMMENT '地址',
                        `avatar` VARCHAR(500) COMMENT '头像URL',

                        PRIMARY KEY (`id`),
                        UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';


alter table user
    add role varchar(50) null comment '角色';

INSERT INTO user (username, account, password_hash, email, address, avatar, role)
VALUES ('admin', 'admin', 'e10adc3949ba59abbe56e057f20f883e', NULL, NULL, NULL, 'admin');

CREATE TABLE system_notice (
                               id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '公告ID',
                               title VARCHAR(255) NOT NULL COMMENT '公告标题',
                               content TEXT NOT NULL COMMENT '公告内容',
                               priority TINYINT DEFAULT 0 COMMENT '优先级 (0-普通, 1-重要, 2-紧急)',
                               status TINYINT DEFAULT 1 COMMENT '状态 (0-禁用, 1-启用)',
                               created_by BIGINT COMMENT '创建人ID',
                               created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                               updated_by BIGINT COMMENT '更新人ID',
                               updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                               INDEX idx_status (status),
                               INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统公告表';

CREATE TABLE IF NOT EXISTS `exam_material` (
                                               `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                                               `user_id` bigint(20) NOT NULL COMMENT '所属用户ID',
                                               `title` varchar(255) NOT NULL COMMENT '资料标题',
                                               `image_url` varchar(2000) DEFAULT NULL COMMENT '图片URL (多张可用逗号分隔或JSON)',
                                               `content` text COMMENT '资料内容/描述',
                                               `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                               `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                               `status` tinyint(4) DEFAULT '1' COMMENT '状态: 0-禁用, 1-启用',
                                               PRIMARY KEY (`id`),
                                               KEY `idx_user_id` (`user_id`),
                                               KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='备考资料表';