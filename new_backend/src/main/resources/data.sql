INSERT INTO system_notice (title, content, priority, status, created_by, created_at, updated_by, updated_at) VALUES
                                                                                                                 ('系统例行维护通知', '尊敬的用户：\n系统将于本周日凌晨 02:00 至 04:00 进行例行维护，期间部分服务可能短暂不可用，敬请谅解。', 0, 1, 1, NOW(), NULL, NULL),
                                                                                                                 ('新版本功能上线公告', '好消息！V2.0 版本正式上线。\n本次更新包含：\n1. 全新的暗黑模式界面\n2. 报表导出速度提升 50%', 1, 1, 1, DATE_SUB(NOW(), INTERVAL 2 DAY), NULL, NULL),
                                                                                                                 ('【紧急】安全升级提醒', '检测到潜在安全风险，请所有用户在 24 小时内修改密码并开启双重验证，以保障账户安全。', 2, 1, 1, DATE_SUB(NOW(), INTERVAL 5 HOUR), NULL, NULL),
                                                                                                                 ('清明节放假安排（旧）', '根据国务院办公厅通知，清明节放假时间为...', 0, 0, 2, DATE_SUB(NOW(), INTERVAL 30 DAY), 1, DATE_SUB(NOW(), INTERVAL 10 DAY)),
                                                                                                                 ('关于积分兑换规则的调整说明', '自下月1日起，积分兑换比例将调整为 100:1，原有积分不受影响。', 1, 1, 1, DATE_SUB(NOW(), INTERVAL 10 MINUTE), NULL, NULL);

INSERT INTO `exam_material` (`user_id`, `title`, `image_url`, `content`, `create_time`, `update_time`, `status`) VALUES
-- 1. 用户 1001: 正常的多图资料 (启用)
(1001, '2026年考研数学：高数核心公式汇总',
 'https://cdn.example.com/exam/math-formula-1.jpg,https://cdn.example.com/exam/math-formula-2.jpg,https://cdn.example.com/exam/math-formula-3.jpg',
 '本资料整理了考研数学中高等数学部分的所有核心公式，包括极限、导数、积分等章节的重点内容，适合冲刺阶段背诵。',
 DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY), 1),

-- 2. 用户 1001: 单图资料 (启用)
(1001, '英语六级：高频词汇思维导图',
 'https://cdn.example.com/exam/english-vocab-map.png',
 '一张图看懂英语六级高频词汇的词根词缀记忆法，包含500个核心单词。',
 DATE_SUB(NOW(), INTERVAL 5 HOUR), NOW(), 1),

-- 3. 用户 1002: 长文本内容 (启用)
(1002, '计算机统考408：操作系统复习笔记',
 'https://cdn.example.com/exam/os-note-cover.jpg',
 '详细记录了操作系统的进程管理、内存管理、文件管理和设备管理四大模块。重点标注了历年真题的高频考点，特别是PV操作和页面置换算法的解题步骤。',
 DATE_SUB(NOW(), INTERVAL 10 DAY), DATE_SUB(NOW(), INTERVAL 9 DAY), 1),

-- 4. 用户 1001: 已禁用/下架的资料 (测试状态过滤)
(1001, '【旧版】2025年政治押题卷（已过期）',
 'https://cdn.example.com/exam/politics-old.jpg',
 '此为2025年的旧版资料，内容已过时，仅供测试状态为0的数据是否被正确过滤。',
 DATE_SUB(NOW(), INTERVAL 30 DAY), DATE_SUB(NOW(), INTERVAL 25 DAY), 0),

-- 5. 用户 1002: 无图片纯文字资料 (测试空值处理)
(1002, '法硕非法学：宪法背诵口诀',
 NULL,
 '一、公民基本权利：平选人诉信监劳休物教文。\n二、国家机构职权：全人常国主军委，监审两高国务院。\n(详细解释略...)',
 DATE_SUB(NOW(), INTERVAL 3 DAY), NOW(), 1),

-- 6. 用户 1003: 多张图片且标题较长 (测试显示截断)
(1003, '注册会计师(CPA)会计科目：长期股权投资与合并报表难点解析图谱',
 'https://cdn.example.com/exam/cpa-long-invest-1.jpg,https://cdn.example.com/exam/cpa-merge-report-2.jpg',
 '针对CPA会计中最难的“长投”和“合并报表”章节制作的详细解析图，包含成本法转权益法的会计分录演示。',
 DATE_SUB(NOW(), INTERVAL 12 HOUR), NOW(), 1),

-- 7. 用户 1001: 刚刚创建的草稿 (测试最新排序)
(1001, '2026年备考计划表（草稿）',
 'https://cdn.example.com/exam/plan-draft.jpg',
 '初步制定的全年复习时间表，待完善。',
 NOW(), NOW(), 1);

SELECT id, content, type, answer
FROM question
WHERE id = 4;