INSERT INTO sys_role (role_code, role_name) VALUES
('STUDENT', '学生'),
('COUNSELOR', '辅导员'),
('ADMIN', '系统管理员');

INSERT INTO sys_dept (dept_name) VALUES
('计算机科学与技术学院'),
('机械工程学院'),
('经济管理学院'),
('外国语学院');

INSERT INTO sys_user (username, password, role_id, real_name, dept_id, phone) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 3, '资助中心管理员', NULL, '13800000001'),
('counselor01', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 2, '张辅导员', 1, '13800001001'),
('counselor02', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 2, '李辅导员', 2, '13800001002'),
('student01', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 1, '王小明', 1, '13800002001'),
('student02', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 1, '李小红', 1, '13800002002'),
('student03', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 1, '赵大伟', 2, '13800002003'),
('student04', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 1, '刘小花', 1, '13800002004'),
('student05', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 1, '陈志强', 3, '13800002005');

INSERT INTO student_profile (user_id, student_no, college, major, class_name, bank_card, poverty_level, is_registered, gpa, counselor_id, id_card, home_address, family_income) VALUES
(4, '2021001001', '计算机科学与技术学院', '软件工程', '软工2101', '6222021234567890', '特殊困难', 1, 3.20, 2, '140101200301011234', '山西省太原市小店区', 12000.00),
(5, '2021001002', '计算机科学与技术学院', '软件工程', '软工2101', '6222021234567891', '比较困难', 1, 3.50, 2, '140101200302021235', '山西省大同市', 18000.00),
(6, '2021002001', '机械工程学院', '机械设计', '机设2101', '6222021234567892', '一般困难', 1, 3.10, 3, '140101200303031236', '山西省运城市', 25000.00),
(7, '2021001003', '计算机科学与技术学院', '计算机科学', '计科2102', '6222021234567893', '非困难', 0, 3.80, 2, '140101200304041237', '山西省晋中市', 45000.00),
(8, '2021003001', '经济管理学院', '会计学', '会计2101', '6222021234567894', '特殊困难', 1, 3.00, 2, '140101200305051238', '山西省临汾市', 10000.00);

INSERT INTO subsidy_batch (batch_name, start_time, end_time, counselor_deadline, total_budget, status, create_by) VALUES
('2025-2026学年寒衣补助批次', '2025-11-01 00:00:00', '2026-12-31 23:59:59', '2026-12-15 23:59:59', 50000.00, 'OPEN', 1);

INSERT INTO sys_announcement (title, content, ann_type, publish_by) VALUES
('2025-2026学年寒衣补助申请通知', '各位同学：2025-2026学年寒衣补助申请已开启，请符合条件的同学在截止日期前完成在线申请。', 'NOTICE', 1),
('寒衣发放政策说明', '本年度寒衣补助包含寒衣、棉被两类物资，学生可自主选择款式、尺码与颜色偏好。', 'POLICY', 1);
