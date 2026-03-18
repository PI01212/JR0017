-- 开启事务，确保数据一致性
START TRANSACTION;

-- ==========================================
-- 1. 准备测试用户 (如果 user 表为空)
-- ==========================================
-- 注意：如果已存在 username='test_student'，请跳过此步或修改用户名
INSERT INTO `user` (`username`, `account`, `password_hash`, `email`, `address`)
VALUES ('test_student', '模拟考生小明', 'e10adc3949ba59abbe56e057f20f883e', 'student@example.com', '模拟教室A')
ON DUPLICATE KEY UPDATE `account` = VALUES(`account`);
-- 获取测试用户ID (假设是最后插入的，或者你可以手动替换下面的 @user_id)
SET @user_id = (SELECT id FROM `user` WHERE username = 'test_student' LIMIT 1);

-- ==========================================
-- 2. 插入科目数据
-- ==========================================
INSERT INTO `subject` (`name`, `code`, `description`, `is_active`) VALUES
                                                                       ('高等数学', 'MATH_01', '包含微积分、线性代数等基础数学知识', 1),
                                                                       ('Java程序设计', 'JAVA_01', 'Java语言基础、面向对象、集合框架等', 1);

-- 获取科目ID供后续使用
SET @math_id = (SELECT id FROM `subject` WHERE code = 'MATH_01');
SET @java_id = (SELECT id FROM `subject` WHERE code = 'JAVA_01');

-- ==========================================
-- 3. 插入题目数据
-- ==========================================
-- 数学题 1 (单选)
INSERT INTO `question` (`subject_id`, `type`, `content`, `options`, `answer`, `score`, `difficulty`, `analysis`) VALUES
    (@math_id, 1, '函数 f(x) = x^2 在 x=2 处的导数是？',
     '[{"key":"A","val":"2"},{"key":"B","val":"4"},{"key":"C","val":"3"},{"key":"D","val":"1"}]',
     'B', 5.00, 1, 'f''(x)=2x, f''(2)=4');

-- 数学题 2 (判断)
INSERT INTO `question` (`subject_id`, `type`, `content`, `options`, `answer`, `score`, `difficulty`, `analysis`) VALUES
    (@math_id, 3, '所有的素数都是奇数。',
     '[]',
     '错', 5.00, 2, '2是素数但不是奇数');

-- Java题 1 (单选)
INSERT INTO `question` (`subject_id`, `type`, `content`, `options`, `answer`, `score`, `difficulty`, `analysis`) VALUES
    (@java_id, 1, 'Java中，哪个关键字用于继承类？',
     '[{"key":"A","val":"implements"},{"key":"B","val":"extends"},{"key":"C","val":"inherits"},{"key":"D","val":"using"}]',
     'B', 5.00, 1, '类继承使用extends，接口实现使用implements');

-- Java题 2 (多选)
INSERT INTO `question` (`subject_id`, `type`, `content`, `options`, `answer`, `score`, `difficulty`, `analysis`) VALUES
    (@java_id, 2, '以下哪些是Java的基本数据类型？',
     '[{"key":"A","val":"int"},{"key":"B","val":"String"},{"key":"C","val":"boolean"},{"key":"D","val":"Integer"}]',
     'A,C', 10.00, 2, 'String和Integer是引用类型/包装类，int和boolean是基本类型');

-- Java题 3 (填空)
INSERT INTO `question` (`subject_id`, `type`, `content`, `options`, `answer`, `score`, `difficulty`, `analysis`) VALUES
    (@java_id, 4, 'Java程序的入口方法是 ______ 。',
     '[]',
     'main', 5.00, 1, 'public static void main(String[] args)');

-- Java题 4 (简答 - 模拟)
INSERT INTO `question` (`subject_id`, `type`, `content`, `options`, `answer`, `score`, `difficulty`, `analysis`) VALUES
    (@java_id, 5, '简述 Java 中 "==" 和 "equals()" 的区别。',
     '[]',
     '==比较地址，equals比较内容', 10.00, 3, '==对于基本类型比较值，引用类型比较内存地址；equals默认比较地址，但常被重写用于比较内容');


-- ==========================================
-- 4. 创建试卷模板
-- ==========================================
INSERT INTO `exam_paper` (`title`, `subject_id`, `total_score`, `pass_score`, `duration_minutes`, `question_count`, `status`, `created_by`)
VALUES ('2026年春季综合模拟考', @java_id, 40.00, 24.00, 60, 4, 1, @user_id);
-- 注意：这里为了演示只选了部分题目组卷，总分设为40分方便计算

SET @paper_id = LAST_INSERT_ID();

-- ==========================================
-- 5. 关联试卷与题目 (组卷)
-- ==========================================
-- 获取刚才插入的题目ID (假设顺序一致，生产环境建议通过子查询获取)
SET @q1_id = (SELECT id FROM `question` WHERE subject_id = @math_id AND type = 1 LIMIT 1); -- 数学单选
SET @q2_id = (SELECT id FROM `question` WHERE subject_id = @math_id AND type = 3 LIMIT 1); -- 数学判断
SET @q3_id = (SELECT id FROM `question` WHERE subject_id = @java_id AND type = 1 LIMIT 1); -- Java单选
SET @q4_id = (SELECT id FROM `question` WHERE subject_id = @java_id AND type = 2 LIMIT 1); -- Java多选
-- 为了简化，我们只把这4道题放入试卷

INSERT INTO `paper_question_rel` (`paper_id`, `question_id`, `order_num`, `score`) VALUES
                                                                                       (@paper_id, @q1_id, 1, 5.00),
                                                                                       (@paper_id, @q2_id, 2, 5.00),
                                                                                       (@paper_id, @q3_id, 3, 10.00),
                                                                                       (@paper_id, @q4_id, 4, 20.00); -- 加大多选分值

-- ==========================================
-- 6. 创建考试场次 (Session)
-- ==========================================
-- 设置时间为今天 (2026-03-14) 的 14:00 到 18:00，确保当前时间 (14:38) 处于考试时间内
INSERT INTO `exam_session` (`paper_id`, `title`, `start_time`, `end_time`, `duration_minutes`, `max_attempts`, `is_public`, `status`)
VALUES
    (@paper_id, '3月14日午后模拟测验', '2026-03-14 14:00:00', '2026-03-14 18:00:00', 60, 2, 1, 1);

SET @session_id = LAST_INSERT_ID();

-- ==========================================
-- 7. 模拟用户参加考试 (Record)
-- ==========================================
-- 模拟用户已经开始考试，并提交了试卷 (状态: 3-系统判卷完成)
INSERT INTO `user_exam_record` (`user_id`, `session_id`, `paper_id`, `score`, `status`, `start_time`, `submit_time`, `used_seconds`, `attempt_number`, `is_passed`)
VALUES
    (@user_id, @session_id, @paper_id, 30.00, 3, '2026-03-14 14:10:00', '2026-03-14 14:40:00', 1800, 1, 1);
-- 得分30分 (满分40)，及格线24，所以 is_passed=1

SET @record_id = LAST_INSERT_ID();

-- ==========================================
-- 8. 模拟答题详情 (Details)
-- ==========================================
-- 假设用户答题情况：
-- 第1题 (数学单选): 选B (正确) -> 得5分
-- 第2题 (数学判断): 选"对" (错误，答案是错) -> 得0分
-- 第3题 (Java单选): 选B (正确) -> 得10分
-- 第4题 (Java多选): 选"A" (漏选，答案是A,C) -> 假设策略给一半分或0分，这里给10分 (半对) 或 0分。这里模拟得5分。

INSERT INTO `user_answer_detail` (`record_id`, `question_id`, `user_answer`, `is_correct`, `score_obtained`, `time_spent`) VALUES
                                                                                                                               (@record_id, @q1_id, 'B', 1, 5.00, 60),
                                                                                                                               (@record_id, @q2_id, '对', 0, 0.00, 30),
                                                                                                                               (@record_id, @q3_id, 'B', 1, 10.00, 45),
                                                                                                                               (@record_id, @q4_id, 'A', 0, 5.00, 120);
-- 注意：多选题少选是否给分取决于业务逻辑，这里手动给了5分作为演示

-- 提交事务
COMMIT;

-- ==========================================
-- 验证查询
-- ==========================================
SELECT
    u.username,
    es.title as session_title,
    ep.title as paper_title,
    uer.score,
    uer.is_passed,
    uer.status
FROM user_exam_record uer
         JOIN user u ON uer.user_id = u.id
         JOIN exam_session es ON uer.session_id = es.id
         JOIN exam_paper ep ON uer.paper_id = ep.id
WHERE u.username = 'test_student';

-- 查看答题详情
SELECT
    q.content,
    q.answer as correct_answer,
    uad.user_answer,
    uad.is_correct,
    uad.score_obtained
FROM user_answer_detail uad
         JOIN question q ON uad.question_id = q.id
WHERE uad.record_id = @record_id;