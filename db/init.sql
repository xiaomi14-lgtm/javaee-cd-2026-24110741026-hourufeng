-- ============================================================
-- 医疗健康门诊预约服务系统 数据库初始化脚本
-- 数据库: MySQL 8.x
-- 执行方式: mysql -u root -p < db/init.sql
-- ============================================================

DROP DATABASE IF EXISTS health_service;
CREATE DATABASE health_service DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE health_service;

-- ------------------------------------------------------------
-- 1. 用户表 user
-- ------------------------------------------------------------
CREATE TABLE `user` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username`    VARCHAR(50)  NOT NULL COMMENT '登录用户名',
    `password`    VARCHAR(100) NOT NULL COMMENT '登录密码',
    `real_name`   VARCHAR(50)  NOT NULL COMMENT '真实姓名',
    `phone`       VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    `role`        VARCHAR(20)  NOT NULL DEFAULT 'PATIENT' COMMENT '角色: PATIENT-患者, ADMIN-管理员',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ------------------------------------------------------------
-- 2. 科室表 department
-- ------------------------------------------------------------
CREATE TABLE `department` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '科室ID',
    `name`        VARCHAR(50)  NOT NULL COMMENT '科室名称',
    `description` VARCHAR(255) DEFAULT NULL COMMENT '科室简介',
    `location`    VARCHAR(100) DEFAULT NULL COMMENT '科室位置',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_department_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='科室表';

-- ------------------------------------------------------------
-- 3. 医生表 doctor
-- ------------------------------------------------------------
CREATE TABLE `doctor` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '医生ID',
    `name`          VARCHAR(50)  NOT NULL COMMENT '医生姓名',
    `department_id` BIGINT       NOT NULL COMMENT '所属科室ID',
    `title`         VARCHAR(50)  DEFAULT NULL COMMENT '职称',
    `specialty`     VARCHAR(255) DEFAULT NULL COMMENT '擅长领域',
    `phone`         VARCHAR(20)  DEFAULT NULL COMMENT '联系电话',
    `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_doctor_department` (`department_id`),
    CONSTRAINT `fk_doctor_department` FOREIGN KEY (`department_id`)
        REFERENCES `department` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='医生表';

-- ------------------------------------------------------------
-- 4. 预约表 appointment
-- ------------------------------------------------------------
CREATE TABLE `appointment` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '预约ID',
    `user_id`       BIGINT       NOT NULL COMMENT '患者用户ID',
    `doctor_id`     BIGINT       NOT NULL COMMENT '医生ID',
    `department_id` BIGINT       NOT NULL COMMENT '科室ID',
    `appoint_date`  DATE         NOT NULL COMMENT '预约日期',
    `time_slot`     VARCHAR(20)  DEFAULT NULL COMMENT '预约时段: 上午/下午',
    `remark`        VARCHAR(255) DEFAULT NULL COMMENT '备注/症状描述',
    `status`        VARCHAR(20)  NOT NULL DEFAULT 'BOOKED' COMMENT '状态: BOOKED-已预约, CANCELLED-已取消, FINISHED-已完成',
    `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_appointment_user` (`user_id`),
    KEY `idx_appointment_doctor` (`doctor_id`),
    KEY `idx_appointment_department` (`department_id`),
    CONSTRAINT `fk_appointment_user` FOREIGN KEY (`user_id`)
        REFERENCES `user` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_appointment_doctor` FOREIGN KEY (`doctor_id`)
        REFERENCES `doctor` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_appointment_department` FOREIGN KEY (`department_id`)
        REFERENCES `department` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约表';

-- ------------------------------------------------------------
-- 初始化数据
-- ------------------------------------------------------------
-- 管理员账号: admin / admin123
-- 患者账号:   patient / patient123
INSERT INTO `user` (`username`, `password`, `real_name`, `phone`, `role`) VALUES
('admin',   'admin123',   '系统管理员', '13800000000', 'ADMIN'),
('patient', 'patient123', '张三',       '13900000001', 'PATIENT');

INSERT INTO `department` (`name`, `description`, `location`) VALUES
('内科',   '负责常见内科疾病的诊断与治疗', '门诊楼1层101'),
('外科',   '负责外科手术及创伤处理',       '门诊楼2层201'),
('儿科',   '负责儿童常见病诊疗',           '门诊楼1层105'),
('口腔科', '负责牙齿及口腔疾病诊疗',       '门诊楼3层301');

INSERT INTO `doctor` (`name`, `department_id`, `title`, `specialty`, `phone`) VALUES
('李医生', 1, '主任医师', '高血压、糖尿病等慢性病管理', '13700000001'),
('王医生', 1, '主治医师', '呼吸系统疾病',                 '13700000002'),
('赵医生', 2, '副主任医师', '普外科手术',                 '13700000003'),
('钱医生', 3, '主治医师', '小儿呼吸道感染',               '13700000004'),
('孙医生', 4, '主治医师', '牙体牙髓病治疗',               '13700000005');

INSERT INTO `appointment` (`user_id`, `doctor_id`, `department_id`, `appoint_date`, `time_slot`, `remark`, `status`) VALUES
(2, 1, 1, CURDATE(), '上午', '近期血压偏高，需要复诊', 'BOOKED');
