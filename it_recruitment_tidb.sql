/*
 Navicat Premium Dump SQL

 Source Server         : common
 Source Server Type    : MySQL
 Source Server Version : 80025 (8.0.25)
 Source Host           : localhost:3306
 Source Schema         : it_recruitment

 Target Server Type    : MySQL
 Target Server Version : 80025 (8.0.25)
 File Encoding         : 65001

 Date: 04/05/2026 20:49:45
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for admin
-- ----------------------------
DROP TABLE IF EXISTS `admin`;
CREATE TABLE `admin`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '管理员账号',
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '加密密码',
  `real_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '真实姓名',
  `role` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT 'admin' COMMENT '角色',
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '头像URL',
  `last_login_time` datetime NULL DEFAULT NULL COMMENT '最后登录时间',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态：0-禁用 1-正常',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `username`(`username` ASC) USING BTREE,
  INDEX `idx_username`(`username` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '管理员表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of admin
-- ----------------------------
INSERT INTO `admin` VALUES (1, 'admin', '$2a$10$IWfEFy4T1ajx/5TVS1c2ae5J3MKDMPOSr2/h72IEh.9S4gYs61T/.', '超级管理员', 'super_admin', 'http://localhost:8080/uploads/2026/01/04/4ea97caa-881c-4c11-b337-a5891d4e24b4.png', '2026-05-04 17:41:42', 1, '2025-12-19 23:02:43', '2026-05-04 17:41:42');

-- ----------------------------
-- Table structure for aichat_message
-- ----------------------------
DROP TABLE IF EXISTS `aichat_message`;
CREATE TABLE `aichat_message`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint NOT NULL COMMENT '用户ID（求职者ID）',
  `user_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'jobseeker' COMMENT '用户类型：仅支持jobseeker-求职者',
  `role` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '角色：user-用户, assistant-助手',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '消息内容',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id_type`(`user_id` ASC, `user_type` ASC) USING BTREE,
  CONSTRAINT `fk_aichat_user` FOREIGN KEY (`user_id`) REFERENCES `job_seeker` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 50 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '客服聊天记录表（仅求职者使用）' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of aichat_message
-- ----------------------------
INSERT INTO `aichat_message` VALUES (44, 6, 'jobseeker', 'user', '你好', '2026-01-13 11:31:10');
INSERT INTO `aichat_message` VALUES (45, 6, 'jobseeker', 'assistant', '你好呀！很高兴收到你的问候。今天过得怎么样？有没有发生什么有趣的事情想和我分享一下？无论是工作上的小成就，生活里的温馨点滴，还是遇到的一些小烦恼，都可以跟我说说哦。我在这里随时准备倾听你，说不定还能给你提供一些有用的想法和建议~', '2026-01-13 11:31:10');
INSERT INTO `aichat_message` VALUES (46, 6, 'jobseeker', 'user', '你用俩个字形容你自己', '2026-01-21 11:09:03');
INSERT INTO `aichat_message` VALUES (47, 6, 'jobseeker', 'assistant', '用两个字来形容我自己的话，我会说是“智能”。因为我拥有丰富的知识储备和强大的信息处理能力，能够像人类一样与你进行流畅的交流，为你解答各种各样的问题，提供有用的信息和有趣的观点~', '2026-01-21 11:09:03');
INSERT INTO `aichat_message` VALUES (48, 5, 'jobseeker', 'user', '用俩个字描述Java就业情况', '2026-03-01 15:15:59');
INSERT INTO `aichat_message` VALUES (49, 5, 'jobseeker', 'assistant', 'Java就业情况可以用“乐观”两个字来描述。以下是具体分析：\n\n1. **岗位需求旺盛**：Java在后端开发领域占据主导地位，占后端开发总需求的45%以上。金融、电信、制造业等传统行业数字化转型以及新兴领域如云计算、物联网、人工智能和工业互联网对Java人才的需求持续增长。\n\n2. **薪资水平较高**：Java开发工程师的薪酬区间在6.5K-50K之间，其中41.3%的岗位月薪集中在10-20K范围，年薪约12-24W，比全国平均工资高出87.3%。初级Java工程师的平均年薪在15-25万元，中级Java架构师的年薪范围在35-50万元，而高级云Java专家的年薪可达60-90万元。\n\n综上所述，Java的就业前景广阔，对于有志于从事Java开发的人来说，是一个值得考虑的职业选择。', '2026-03-01 15:15:59');

-- ----------------------------
-- Table structure for announcement
-- ----------------------------
DROP TABLE IF EXISTS `announcement`;
CREATE TABLE `announcement`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '公告标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '公告内容（富文本）',
  `type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT 'system' COMMENT '公告类型',
  `publish_time` datetime NULL DEFAULT NULL COMMENT '发布时间',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态：0-草稿 1-已发布',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_publish_time`(`publish_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '系统公告表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of announcement
-- ----------------------------
INSERT INTO `announcement` VALUES (1, '系统维护通知', '灵犀直聘系统将于本周日凌晨2:00-4:00进行系统升级维护，期间服务可能暂时无法访问，请提前做好准备。', 'system', '2025-12-19 11:24:37', 1, '2025-12-19 11:24:37', '2026-03-13 13:37:07');
INSERT INTO `announcement` VALUES (2, '新功能上线：智能推荐', '基于AI算法的智能职位推荐功能已正式上线，系统将根据您的求职偏好为您推荐最合适的岗位。', 'feature', '2025-12-18 11:24:37', 1, '2025-12-19 11:24:37', '2026-03-13 13:25:45');
INSERT INTO `announcement` VALUES (3, '关于虚假招聘信息的处理公告', '近期发现部分企业发布虚假招聘信息，平台已加强审核机制并对违规企业进行永久封禁处理。', 'system', '2025-12-27 15:36:00', 1, '2025-12-19 11:24:37', '2026-03-13 13:25:48');

-- ----------------------------
-- Table structure for carousel
-- ----------------------------
DROP TABLE IF EXISTS `carousel`;
CREATE TABLE `carousel`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '轮播图标题',
  `image_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '图片URL',
  `sort_order` int NULL DEFAULT 0 COMMENT '排序序号',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
  `start_time` datetime NULL DEFAULT NULL COMMENT '开始时间',
  `end_time` datetime NULL DEFAULT NULL COMMENT '结束时间',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_sort_order`(`sort_order` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 13 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '轮播图表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of carousel
-- ----------------------------
INSERT INTO `carousel` VALUES (8, '智能招聘', 'http://localhost:8080/uploads/2026/01/04/46478f84-033b-402e-8bbf-5d4a8fcbd894.png', 0, 1, '2026-01-04 22:20:00', '2026-06-04 22:20:00', '2026-01-04 22:20:35', '2026-03-13 13:35:57');
INSERT INTO `carousel` VALUES (9, '专业顾问', 'http://localhost:8080/uploads/2026/01/04/5afda5ed-8fa7-4e69-aa23-08dd13e41846.png', 1, 1, '2026-01-04 22:21:00', '2026-06-04 22:21:00', '2026-01-04 22:21:38', '2026-03-13 13:35:39');
INSERT INTO `carousel` VALUES (10, '人才分析', 'http://localhost:8080/uploads/2026/01/04/437323a8-9263-421c-9538-eb3c0eba4bad.png', 2, 1, '2026-01-04 22:22:00', '2026-06-04 22:22:00', '2026-01-04 22:22:33', '2026-01-04 22:22:33');
INSERT INTO `carousel` VALUES (11, '成本控制', 'http://localhost:8080/uploads/2026/01/04/4add35b2-03a7-4a66-9919-1243734bb607.png', 3, 1, '2026-01-04 22:23:00', '2026-06-04 22:23:00', '2026-01-04 22:23:53', '2026-01-04 22:23:53');
INSERT INTO `carousel` VALUES (12, '降低成本', 'http://localhost:8080/uploads/2026/01/04/8d35458f-1a33-4e40-b0ca-a5cffa69242c.png', 5, 1, '2026-01-04 22:24:00', '2026-06-04 22:24:00', '2026-01-04 22:24:51', '2026-01-04 22:24:51');

-- ----------------------------
-- Table structure for chat_message
-- ----------------------------
DROP TABLE IF EXISTS `chat_message`;
CREATE TABLE `chat_message`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '消息ID',
  `sender_id` bigint NOT NULL COMMENT '发送者ID',
  `sender_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '发送者类型: job_seeker/company',
  `receiver_id` bigint NOT NULL COMMENT '接收者ID',
  `receiver_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '接收者类型: job_seeker/company',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '消息内容',
  `job_id` bigint NULL DEFAULT NULL COMMENT '关联的岗位ID',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `is_read` int NULL DEFAULT 0 COMMENT '是否已读: 0-未读, 1-已读',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_sender`(`sender_id` ASC, `sender_type` ASC) USING BTREE,
  INDEX `idx_receiver`(`receiver_id` ASC, `receiver_type` ASC) USING BTREE,
  INDEX `idx_job`(`job_id` ASC) USING BTREE,
  INDEX `idx_create_time`(`create_time` ASC) USING BTREE,
  CONSTRAINT `fk_chat_job` FOREIGN KEY (`job_id`) REFERENCES `job_position` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 48 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '聊天消息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of chat_message
-- ----------------------------
INSERT INTO `chat_message` VALUES (9, 6, 'jobseeker', 1, 'company', '你好', 2, '2026-01-09 17:43:29', 1);
INSERT INTO `chat_message` VALUES (10, 1, 'company', 6, 'jobseeker', '你好', 2, '2026-01-09 17:43:39', 1);
INSERT INTO `chat_message` VALUES (11, 6, 'jobseeker', 1, 'company', '你好', 2, '2026-01-09 17:51:09', 1);
INSERT INTO `chat_message` VALUES (12, 1, 'company', 6, 'jobseeker', '你好', 2, '2026-01-09 17:51:20', 1);
INSERT INTO `chat_message` VALUES (13, 6, 'jobseeker', 1, 'company', '你好', 2, '2026-01-09 18:30:03', 1);
INSERT INTO `chat_message` VALUES (14, 6, 'jobseeker', 1, 'company', '你好啊', 2, '2026-01-09 18:32:36', 1);
INSERT INTO `chat_message` VALUES (15, 6, 'jobseeker', 1, 'company', '你好', 2, '2026-01-09 18:38:20', 1);
INSERT INTO `chat_message` VALUES (16, 6, 'jobseeker', 3, 'company', '你好', 4, '2026-01-09 18:38:58', 1);
INSERT INTO `chat_message` VALUES (17, 3, 'company', 6, 'jobseeker', '你好', 4, '2026-01-09 18:40:14', 1);
INSERT INTO `chat_message` VALUES (18, 6, 'jobseeker', 3, 'company', '我要验牌', 4, '2026-01-09 18:40:46', 1);
INSERT INTO `chat_message` VALUES (19, 6, 'jobseeker', 1, 'company', '你好啊hr', 2, '2026-01-10 11:56:56', 1);
INSERT INTO `chat_message` VALUES (20, 1, 'company', 6, 'jobseeker', '你好啊小张同学', 2, '2026-01-10 11:57:22', 1);
INSERT INTO `chat_message` VALUES (21, 6, 'jobseeker', 1, 'company', '嗯哼', 2, '2026-01-10 12:36:21', 1);
INSERT INTO `chat_message` VALUES (22, 1, 'company', 6, 'jobseeker', '啊啊', 2, '2026-01-10 12:36:31', 1);
INSERT INTO `chat_message` VALUES (23, 6, 'jobseeker', 1, 'company', '你你你', 2, '2026-01-10 12:40:20', 1);
INSERT INTO `chat_message` VALUES (24, 6, 'jobseeker', 3, 'company', '你好', 4, '2026-01-14 14:50:47', 1);
INSERT INTO `chat_message` VALUES (25, 6, 'jobseeker', 3, 'company', 'hello', 4, '2026-01-14 14:55:06', 1);
INSERT INTO `chat_message` VALUES (26, 6, 'jobseeker', 1, 'company', '你好阿里\n', 2, '2026-01-14 15:35:19', 1);
INSERT INTO `chat_message` VALUES (27, 1, 'company', 6, 'jobseeker', '你好', 2, '2026-01-14 15:36:22', 1);
INSERT INTO `chat_message` VALUES (28, 6, 'jobseeker', 1, 'company', '你好', 2, '2026-01-16 14:33:21', 1);
INSERT INTO `chat_message` VALUES (35, 3, 'company', 6, 'jobseeker', '恭喜您！我们很高兴地通知您，经过面试评估，我们决定录用您。', 4, '2026-01-20 13:11:17', 1);
INSERT INTO `chat_message` VALUES (36, 6, 'jobseeker', 1, 'company', '你好', 1, '2026-01-21 10:14:43', 1);
INSERT INTO `chat_message` VALUES (37, 1, 'company', 6, 'jobseeker', '你好', 1, '2026-01-21 10:51:03', 1);
INSERT INTO `chat_message` VALUES (38, 4, 'company', 6, 'jobseeker', '恭喜您！我们很高兴地通知您，经过面试评估，我们决定录用您。', 9, '2026-01-21 15:37:28', 1);
INSERT INTO `chat_message` VALUES (39, 4, 'company', 6, 'jobseeker', '恭喜您！我们很高兴地通知您，经过面试评估，我们决定录用您。', 9, '2026-01-21 15:47:12', 1);
INSERT INTO `chat_message` VALUES (40, 4, 'company', 5, 'jobseeker', '恭喜您！我们很高兴地通知您，经过面试评估，我们决定录用您。', 9, '2026-01-21 15:53:01', 1);
INSERT INTO `chat_message` VALUES (41, 6, 'jobseeker', 1, 'company', '你好', 1, '2026-03-01 14:58:05', 1);
INSERT INTO `chat_message` VALUES (42, 6, 'jobseeker', 1, 'company', '你好', 1, '2026-03-13 13:44:44', 1);
INSERT INTO `chat_message` VALUES (43, 1, 'company', 6, 'jobseeker', '你好', 1, '2026-03-13 13:45:13', 1);
INSERT INTO `chat_message` VALUES (44, 1, 'company', 9, 'jobseeker', '恭喜您！我们很高兴地通知您，经过面试评估，我们决定录用您。', 2, '2026-04-19 21:20:54', 0);
INSERT INTO `chat_message` VALUES (45, 1, 'company', 1, 'jobseeker', '恭喜您！我们很高兴地通知您，经过面试评估，我们决定录用您。', 1, '2026-04-19 22:28:45', 0);
INSERT INTO `chat_message` VALUES (46, 1, 'company', 6, 'jobseeker', '恭喜您通过简历筛选！我们诚挚邀请您参加面试，具体面试安排将另行通知，请保持手机畅通。', 1, '2026-05-04 17:32:21', 1);
INSERT INTO `chat_message` VALUES (47, 6, 'jobseeker', 1, 'company', '好的', 1, '2026-05-04 20:47:38', 0);

-- ----------------------------
-- Table structure for company
-- ----------------------------
DROP TABLE IF EXISTS `company`;
CREATE TABLE `company`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `company_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '企业名称',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '登录账号',
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '加密密码',
  `industry` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '行业',
  `scale` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '规模',
  `financing_stage` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '融资阶段',
  `city` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '所在城市',
  `address` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '详细地址',
  `contact_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '联系电话',
  `contact_email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '联系邮箱',
  `logo` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '企业LOGO',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '企业简介',
  `status` tinyint NULL DEFAULT 0 COMMENT '状态：0-待审核 1-已通过 2-已拒绝',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `last_login_time` datetime NULL DEFAULT NULL COMMENT '最后登录时间',
  `audit_status` int NULL DEFAULT 0 COMMENT '审核状态：0-待审核，1-审核通过',
  `pending_audit_status` tinyint NULL DEFAULT 0 COMMENT '待审核信息状态：0-待审核，1-审核通过，2-审核不通过',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `username`(`username` ASC) USING BTREE,
  INDEX `idx_username`(`username` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '企业表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of company
-- ----------------------------
INSERT INTO `company` VALUES (1, '阿里巴巴集团', 'alibaba', '$2a$10$t4.F4EkHDtiQMGoLEnaM1OCvpeIsSG0Nxa7lPLJLIw9TvfSuQIoHa', '互联网', '1000人以上', '上市公司', '杭州', '西湖区文三路969号', '0571-85022088', 'hr@alibaba.com', 'http://localhost:8080/uploads/2026/01/04/27cd33cf-958a-4580-9582-c9d9ab26c051.png', '阿里巴巴是全球领先的电子商务和科技公司，业务涵盖电商、云计算、数字媒体等多个领域', 1, '2025-12-19 11:24:37', '2026-05-04 17:29:43', '2026-05-04 17:29:43', 1, 1);
INSERT INTO `company` VALUES (2, '腾讯科技', 'tencent', '$2a$10$t4.F4EkHDtiQMGoLEnaM1OCvpeIsSG0Nxa7lPLJLIw9TvfSuQIoHa', '互联网', '1000人以上', 'B轮', '深圳', '南山区科技园科技中一路腾讯大厦', '0755-86013388', 'hr@tencent.com', 'http://localhost:8080/uploads/2026/01/04/ce75eea4-3be2-40d1-8eac-c5c3d6e55b76.png', '腾讯是中国最大的互联网综合服务提供商之一，业务包括社交、游戏、金融科技等', 1, '2025-12-19 11:24:37', '2026-05-04 17:26:31', '2026-05-04 17:26:32', 1, 1);
INSERT INTO `company` VALUES (3, '百度在线', 'baidu', '$2a$10$t4.F4EkHDtiQMGoLEnaM1OCvpeIsSG0Nxa7lPLJLIw9TvfSuQIoHa', '互联网', '1000人以上', 'C轮', '北京', '海淀区上地十街10号百度大厦', '010-59928888', 'hr@baidu.com', 'http://localhost:8080/uploads/2026/01/04/325e3cad-27d2-4108-8d97-80f164bb0c86.png', '百度是全球领先的中文搜索引擎和人工智能公司，专注于AI技术研发和应用', 1, '2025-12-19 11:24:37', '2026-04-29 20:40:49', '2026-01-20 11:42:02', 1, 1);
INSERT INTO `company` VALUES (4, '测试公司', 'test_company', '$2a$10$t4.F4EkHDtiQMGoLEnaM1OCvpeIsSG0Nxa7lPLJLIw9TvfSuQIoHa', '计算机软件', '100-500人', '未融资', '北京', '北京市朝阳区', '010-12345678', 'company@example.com', 'http://localhost:8080/uploads/2026/01/04/92c661ae-71f5-4516-9ed3-dc3bfb0f1e94.png', '你好啊', 1, '2025-12-19 22:37:11', '2026-05-04 17:26:05', '2026-05-04 17:26:06', 1, 1);
INSERT INTO `company` VALUES (5, '抖音科技集团', 'douyin', '$2a$10$KVyA/W6Hgha4gB1JIWGpletHrQ9KoKuL4fyRNtakZf462Tn2AK5oq', '电子商务/媒体', '1000人以上', '上市公司', '北京', '北京市朝阳区', '0571-85022088', 'hr@alibaba.com', 'http://localhost:8080/uploads/2026/04/20/e647d40f-ae88-4f72-bb46-a524688570af.png', '抖音集团', 1, '2026-04-20 01:06:41', '2026-04-29 20:40:52', '2026-04-20 01:08:06', 1, 1);

-- ----------------------------
-- Table structure for company_collect
-- ----------------------------
DROP TABLE IF EXISTS `company_collect`;
CREATE TABLE `company_collect`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `seeker_id` bigint NOT NULL COMMENT '求职者ID',
  `company_id` bigint NOT NULL COMMENT '企业ID',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_company_collect`(`seeker_id` ASC, `company_id` ASC) USING BTREE COMMENT '同一求职者不能重复收藏同一企业',
  INDEX `idx_seeker_id`(`seeker_id` ASC) USING BTREE COMMENT '求职者索引',
  INDEX `idx_company_id`(`company_id` ASC) USING BTREE COMMENT '企业索引',
  CONSTRAINT `fk_company_collect_company` FOREIGN KEY (`company_id`) REFERENCES `company` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_company_collect_seeker` FOREIGN KEY (`seeker_id`) REFERENCES `job_seeker` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '企业收藏表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of company_collect
-- ----------------------------
INSERT INTO `company_collect` VALUES (4, 6, 1, '2026-01-05 20:32:50');

-- ----------------------------
-- Table structure for company_modification
-- ----------------------------
DROP TABLE IF EXISTS `company_modification`;
CREATE TABLE `company_modification`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `company_id` bigint NOT NULL COMMENT '企业ID',
  `company_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '企业名称',
  `industry` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '行业',
  `scale` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '规模',
  `financing_stage` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '融资阶段',
  `city` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '城市',
  `address` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '地址',
  `contact_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '联系电话',
  `contact_email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '联系邮箱',
  `logo` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '企业logo',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '企业简介',
  `audit_status` int NULL DEFAULT 0 COMMENT '审核状态：0-待审核，1-审核通过，2-审核不通过',
  `audit_remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '审核备注',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_company_id`(`company_id` ASC) USING BTREE,
  INDEX `idx_audit_status`(`audit_status` ASC) USING BTREE,
  INDEX `idx_create_time`(`create_time` ASC) USING BTREE,
  CONSTRAINT `fk_company_modification_company` FOREIGN KEY (`company_id`) REFERENCES `company` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '企业资料修改申请表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of company_modification
-- ----------------------------
INSERT INTO `company_modification` VALUES (1, 1, '阿里巴巴集团', '互联网', '1000人以上', '上市公司', '杭州', '西湖区文三路969号', '0571-85022088', 'hr@alibaba.com', 'http://localhost:8080/uploads/2026/01/04/cdeda6ea-90b2-4130-9de2-75c852e01bd9.png', '阿里巴巴是全球领先的电子商务和科技公司，业务涵盖电商、云计算、数字媒体等多个领域', 1, '审核通过', '2026-01-04 14:37:51', '2026-01-04 14:38:21');
INSERT INTO `company_modification` VALUES (2, 1, '阿里巴巴集团', '互联网', '1000人以上', '上市公司', '杭州', '西湖区文三路969号', '0571-85022088', 'hr@alibaba.com', 'http://localhost:8080/uploads/2026/01/04/27cd33cf-958a-4580-9582-c9d9ab26c051.png', '阿里巴巴是全球领先的电子商务和科技公司，业务涵盖电商、云计算、数字媒体等多个领域', 1, '审核通过', '2026-01-04 15:37:40', '2026-01-04 15:38:06');
INSERT INTO `company_modification` VALUES (3, 2, '腾讯科技', '互联网', '1000人以上', 'B轮', '深圳', '南山区科技园科技中一路腾讯大厦', '0755-86013388', 'hr@tencent.com', 'http://localhost:8080/uploads/2026/01/04/ce75eea4-3be2-40d1-8eac-c5c3d6e55b76.png', '腾讯是中国最大的互联网综合服务提供商之一，业务包括社交、游戏、金融科技等', 1, '审核通过', '2026-01-04 16:05:06', '2026-01-04 16:05:19');
INSERT INTO `company_modification` VALUES (4, 3, '百度在线', '互联网', '1000人以上', 'C轮', '北京', '海淀区上地十街10号百度大厦', '010-59928888', 'hr@baidu.com', 'http://localhost:8080/uploads/2026/01/04/325e3cad-27d2-4108-8d97-80f164bb0c86.png', '百度是全球领先的中文搜索引擎和人工智能公司，专注于AI技术研发和应用', 1, '审核通过', '2026-01-04 16:10:23', '2026-01-04 16:10:35');
INSERT INTO `company_modification` VALUES (5, 4, '测试公司', '互联网', '100-500人', '未融资', '北京', '北京市朝阳区', '010-12345678', 'company@example.com', 'http://localhost:8080/uploads/2026/01/04/92c661ae-71f5-4516-9ed3-dc3bfb0f1e94.png', 'nhao\n', 1, '审核通过', '2026-01-04 16:51:20', '2026-01-04 16:51:45');
INSERT INTO `company_modification` VALUES (6, 4, '测试公司', '计算机软件', '100-500人', '未融资', '北京', '北京市朝阳区', '010-12345678', 'company@example.com', 'http://localhost:8080/uploads/2026/01/04/92c661ae-71f5-4516-9ed3-dc3bfb0f1e94.png', '你好啊', 1, '审核通过', '2026-01-21 14:54:23', '2026-01-21 14:54:30');
INSERT INTO `company_modification` VALUES (7, 5, '抖音科技集团', '电子商务/媒体', '1000人以上', '上市公司', '北京', '北京市朝阳区', '0571-85022088', 'hr@alibaba.com', NULL, '抖音集团', 1, '审核通过', '2026-04-20 01:10:35', '2026-04-20 01:11:08');
INSERT INTO `company_modification` VALUES (8, 5, '抖音科技集团', '电子商务/媒体', '1000人以上', '上市公司', '北京', '北京市朝阳区', '0571-85022088', 'hr@alibaba.com', 'http://localhost:8080/uploads/2026/04/20/9b368ad6-37f6-4a8e-b2b4-98c06a54ee21.png', '抖音集团', 2, '审核不通过', '2026-04-20 01:10:57', '2026-04-20 01:16:41');
INSERT INTO `company_modification` VALUES (9, 5, '抖音科技集团', '电子商务/媒体', '1000人以上', '上市公司', '北京', '北京市朝阳区', '0571-85022088', 'hr@alibaba.com', 'http://localhost:8080/uploads/2026/04/20/e647d40f-ae88-4f72-bb46-a524688570af.png', '抖音集团', 1, '审核通过', '2026-04-20 01:11:38', '2026-04-20 01:11:46');
INSERT INTO `company_modification` VALUES (10, 1, '阿里巴巴集团', '互联网', '1000人以上', '上市公司', '杭州', '西湖区文三路969号', '0571-85022088', 'hr@alibaba.com', 'http://localhost:8080/uploads/2026/01/04/27cd33cf-958a-4580-9582-c9d9ab26c051.png', '阿里巴巴是全球领先的电子商务和科技公司，业务涵盖电商、云计算、数字媒体等多个领域', 1, '审核通过', '2026-04-29 20:39:04', '2026-04-29 20:40:06');

-- ----------------------------
-- Table structure for delivery_record
-- ----------------------------
DROP TABLE IF EXISTS `delivery_record`;
CREATE TABLE `delivery_record`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `seeker_id` bigint NOT NULL COMMENT '求职者ID',
  `position_id` bigint NOT NULL COMMENT '岗位ID',
  `resume_id` bigint NOT NULL COMMENT '简历ID',
  `status` tinyint NULL DEFAULT 0 COMMENT '状态：0-待查看 1-已查看 2-通过初筛 3-面试中 4-已录用 5-不合适',
  `delivery_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_delivery`(`seeker_id` ASC, `position_id` ASC) USING BTREE,
  INDEX `resume_id`(`resume_id` ASC) USING BTREE,
  INDEX `idx_seeker_id`(`seeker_id` ASC) USING BTREE,
  INDEX `idx_position_id`(`position_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_seeker_status`(`seeker_id` ASC, `status` ASC) USING BTREE,
  INDEX `idx_position_status`(`position_id` ASC, `status` ASC) USING BTREE,
  CONSTRAINT `delivery_record_ibfk_1` FOREIGN KEY (`seeker_id`) REFERENCES `job_seeker` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `delivery_record_ibfk_2` FOREIGN KEY (`position_id`) REFERENCES `job_position` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `delivery_record_ibfk_3` FOREIGN KEY (`resume_id`) REFERENCES `resume` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 24 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '投递记录表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of delivery_record
-- ----------------------------
INSERT INTO `delivery_record` VALUES (4, 6, 1, 7, 3, '2026-01-07 11:44:13', '2026-05-04 17:32:21');
INSERT INTO `delivery_record` VALUES (6, 6, 2, 10, 4, '2026-01-08 18:04:35', '2026-01-20 11:37:51');
INSERT INTO `delivery_record` VALUES (8, 1, 1, 12, 4, '2026-01-10 18:46:47', '2026-04-19 22:28:45');
INSERT INTO `delivery_record` VALUES (9, 1, 2, 12, 4, '2026-01-10 18:47:02', '2026-01-19 16:52:02');
INSERT INTO `delivery_record` VALUES (10, 5, 1, 13, 2, '2026-01-10 18:48:35', '2026-01-21 14:01:44');
INSERT INTO `delivery_record` VALUES (11, 5, 4, 13, 4, '2026-01-10 18:48:45', '2026-01-20 12:01:38');
INSERT INTO `delivery_record` VALUES (12, 5, 3, 13, 4, '2026-01-10 18:48:53', '2026-01-20 11:22:20');
INSERT INTO `delivery_record` VALUES (16, 1, 3, 12, 4, '2026-01-20 09:03:05', '2026-01-20 11:22:20');
INSERT INTO `delivery_record` VALUES (17, 6, 4, 10, 4, '2026-01-20 11:41:02', '2026-01-20 13:11:17');
INSERT INTO `delivery_record` VALUES (18, 6, 9, 10, 4, '2026-01-21 14:53:48', '2026-01-21 15:47:12');
INSERT INTO `delivery_record` VALUES (19, 5, 9, 13, 4, '2026-01-21 15:38:41', '2026-01-21 15:53:01');
INSERT INTO `delivery_record` VALUES (20, 8, 1, 20, 2, '2026-04-19 21:15:27', '2026-04-19 22:29:41');
INSERT INTO `delivery_record` VALUES (21, 9, 1, 21, 2, '2026-04-19 21:18:21', '2026-05-04 17:27:26');
INSERT INTO `delivery_record` VALUES (22, 9, 2, 21, 4, '2026-04-19 21:18:30', '2026-04-19 21:20:54');
INSERT INTO `delivery_record` VALUES (23, 5, 2, 13, 0, '2026-04-20 00:54:19', '2026-04-20 00:54:19');

-- ----------------------------
-- Table structure for feedback
-- ----------------------------
DROP TABLE IF EXISTS `feedback`;
CREATE TABLE `feedback`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `seeker_id` bigint NOT NULL COMMENT '求职者ID（外键关联job_seeker表）',
  `type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '反馈类型：technical-技术问题/optimization-优化建议/bug-Bug报告/other-其他',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '反馈内容',
  `contact` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '联系方式（邮箱/电话）',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态：0-待处理 1-处理中 2-已完成',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `reply_time` datetime NULL DEFAULT NULL COMMENT '回复时间',
  `reply_content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '回复内容',
  `reply_admin_id` bigint NULL DEFAULT NULL COMMENT '回复的管理员ID（外键关联admin表）',
  `is_read` tinyint NOT NULL DEFAULT 0 COMMENT '求职者是否已读回复：0-未读 1-已读',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_seeker_id`(`seeker_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_create_time`(`create_time` ASC) USING BTREE,
  INDEX `idx_reply_admin_id`(`reply_admin_id` ASC) USING BTREE,
  INDEX `idx_is_read`(`is_read` ASC) USING BTREE,
  CONSTRAINT `fk_feedback_admin` FOREIGN KEY (`reply_admin_id`) REFERENCES `admin` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT,
  CONSTRAINT `fk_feedback_seeker` FOREIGN KEY (`seeker_id`) REFERENCES `job_seeker` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `chk_feedback_is_read` CHECK (`is_read` in (0,1)),
  CONSTRAINT `chk_feedback_status` CHECK (`status` in (0,1,2)),
  CONSTRAINT `chk_feedback_type` CHECK (`type` in (_utf8mb4'technical',_utf8mb4'optimization',_utf8mb4'bug',_utf8mb4'other'))
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '意见反馈表（求职者提交，管理员回复）' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of feedback
-- ----------------------------
INSERT INTO `feedback` VALUES (1, 6, 'optimization', '岗位较少，个性化岗位推荐不足', '15354896544', 2, '2026-05-04 19:20:42', '2026-05-04 19:22:53', '尽快完善', 1, 1);
INSERT INTO `feedback` VALUES (2, 6, 'technical', '系统存在部分不合理的操作拦截', '15354896544', 2, '2026-05-04 19:45:26', '2026-05-04 19:46:26', '好的，请进一步说明意见，我们会尽快联系您', 1, 1);
INSERT INTO `feedback` VALUES (3, 6, 'other', '灵犀智聘系统整体较好，但是岗位较少', '15354896544', 2, '2026-05-04 20:06:42', '2026-05-04 20:19:01', '好的', 1, 1);
INSERT INTO `feedback` VALUES (4, 6, 'technical', '意见反馈测试反馈内容', '15354896544', 2, '2026-05-04 20:08:30', '2026-05-04 20:18:50', '测试反馈', 1, 1);
INSERT INTO `feedback` VALUES (5, 6, 'other', '系统进行反馈测试数据', '15354896544', 2, '2026-05-04 20:40:26', NULL, NULL, NULL, 1);
INSERT INTO `feedback` VALUES (6, 6, 'optimization', '意见反馈测试反馈内容', '15354896544', 2, '2026-05-04 20:40:51', NULL, NULL, NULL, 1);
INSERT INTO `feedback` VALUES (7, 6, 'bug', '意见反馈测试反馈内容', '15354896544', 2, '2026-05-04 20:41:15', NULL, NULL, NULL, 1);

-- ----------------------------
-- Table structure for industry_info
-- ----------------------------
DROP TABLE IF EXISTS `industry_info`;
CREATE TABLE `industry_info`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '行业ID（主键）',
  `industry_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '行业名称',
  `industry_desc` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '行业描述',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_industry_name`(`industry_name` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 13 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '行业信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of industry_info
-- ----------------------------
INSERT INTO `industry_info` VALUES (1, '互联网', '涵盖互联网平台搭建、网络服务运营、互联网应用开发等全产业链相关领域', '2025-12-31 15:12:42', '2025-12-31 15:42:19');
INSERT INTO `industry_info` VALUES (2, '金融', '包含银行、证券、保险、基金、支付等各类金融服务与金融产品运营领域', '2025-12-31 15:12:42', '2025-12-31 15:12:42');
INSERT INTO `industry_info` VALUES (3, '教育', '涉及K12教育、职业教育、高等教育、素质教育等各类教育教学与培训服务领域', '2025-12-31 15:12:42', '2025-12-31 15:12:42');
INSERT INTO `industry_info` VALUES (4, '医疗', '涵盖医疗机构运营、医疗器械研发与销售、医药生产与流通、医疗健康服务等领域', '2025-12-31 15:12:42', '2025-12-31 15:12:42');
INSERT INTO `industry_info` VALUES (5, '制造业', '包含装备制造、轻工制造、化工制造、汽车制造等各类实体产品生产加工领域', '2025-12-31 15:12:42', '2025-12-31 15:12:42');
INSERT INTO `industry_info` VALUES (6, '零售', '涉及线下实体零售、线上电商零售、新零售等各类商品销售与零售服务领域', '2025-12-31 15:12:42', '2025-12-31 15:12:42');
INSERT INTO `industry_info` VALUES (7, '物流', '涵盖仓储、运输、配送、供应链管理等各类物流服务与物流解决方案领域', '2025-12-31 15:12:42', '2025-12-31 15:12:42');
INSERT INTO `industry_info` VALUES (8, '计算机软件', '包含软件研发、软件测试、软件维护、定制化软件开发等计算机软件相关领域', '2025-12-31 15:12:42', '2025-12-31 15:12:42');
INSERT INTO `industry_info` VALUES (9, '大数据/云计算', '涉及大数据采集与分析、云计算平台搭建、云服务运营等相关技术应用领域', '2025-12-31 15:12:42', '2025-12-31 15:12:42');
INSERT INTO `industry_info` VALUES (10, '电子商务/媒体', '涵盖电商平台运营、直播电商、新媒体内容创作、媒体传播与运营等领域', '2025-12-31 15:12:42', '2025-12-31 15:12:42');
INSERT INTO `industry_info` VALUES (11, '其他', '未归入上述分类的各类行业领域', '2025-12-31 15:12:42', '2025-12-31 15:12:42');

-- ----------------------------
-- Table structure for job_collect
-- ----------------------------
DROP TABLE IF EXISTS `job_collect`;
CREATE TABLE `job_collect`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `seeker_id` bigint NOT NULL COMMENT '求职者ID',
  `position_id` bigint NOT NULL COMMENT '岗位ID',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_job_collect`(`seeker_id` ASC, `position_id` ASC) USING BTREE COMMENT '同一求职者不能重复收藏同一岗位',
  INDEX `idx_seeker_id`(`seeker_id` ASC) USING BTREE COMMENT '求职者索引',
  INDEX `idx_position_id`(`position_id` ASC) USING BTREE COMMENT '岗位索引',
  CONSTRAINT `fk_job_collect_position` FOREIGN KEY (`position_id`) REFERENCES `job_position` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_job_collect_seeker` FOREIGN KEY (`seeker_id`) REFERENCES `job_seeker` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 31 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '岗位收藏表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of job_collect
-- ----------------------------
INSERT INTO `job_collect` VALUES (8, 1, 1, '2026-01-10 18:45:21');
INSERT INTO `job_collect` VALUES (9, 1, 2, '2026-01-10 18:45:28');
INSERT INTO `job_collect` VALUES (10, 5, 1, '2026-01-10 18:47:34');
INSERT INTO `job_collect` VALUES (11, 5, 3, '2026-01-10 18:47:39');
INSERT INTO `job_collect` VALUES (12, 5, 4, '2026-01-10 18:47:44');
INSERT INTO `job_collect` VALUES (23, 6, 10, '2026-04-29 20:28:09');
INSERT INTO `job_collect` VALUES (27, 6, 3, '2026-04-29 20:31:42');
INSERT INTO `job_collect` VALUES (28, 6, 1, '2026-04-29 20:32:01');
INSERT INTO `job_collect` VALUES (29, 6, 9, '2026-04-29 21:40:07');
INSERT INTO `job_collect` VALUES (30, 6, 2, '2026-04-29 21:40:17');

-- ----------------------------
-- Table structure for job_match_weight_config
-- ----------------------------
DROP TABLE IF EXISTS `job_match_weight_config`;
CREATE TABLE `job_match_weight_config`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `company_id` bigint NOT NULL COMMENT '企业ID',
  `position_id` bigint NOT NULL COMMENT '岗位ID',
  `feature_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '特征名称',
  `feature_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '特征代码（用于代码中引用）',
  `weight` double NOT NULL DEFAULT 0 COMMENT '权重值（0-1之间）',
  `min_weight` double NULL DEFAULT 0 COMMENT '最小权重限制',
  `max_weight` double NULL DEFAULT 1 COMMENT '最大权重限制',
  `description` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '描述说明',
  `display_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '显示名称（前端展示用）',
  `is_enabled` tinyint NULL DEFAULT 1 COMMENT '是否启用（0禁用 1启用）',
  `sort_order` int NULL DEFAULT 0 COMMENT '排序顺序',
  `display_limit` int NULL DEFAULT 0 COMMENT '显示条数限制（0表示全部显示）',
  `created_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT 'company' COMMENT '创建人（company表示企业）',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_company_position_feature`(`company_id` ASC, `position_id` ASC, `feature_code` ASC) USING BTREE COMMENT '同一企业同一岗位同一特征代码唯一',
  INDEX `idx_company_id`(`company_id` ASC) USING BTREE,
  INDEX `idx_position_id`(`position_id` ASC) USING BTREE,
  INDEX `idx_feature_code`(`feature_code` ASC) USING BTREE,
  INDEX `idx_is_enabled`(`is_enabled` ASC) USING BTREE,
  CONSTRAINT `fk_job_match_weight_company` FOREIGN KEY (`company_id`) REFERENCES `company` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_job_match_weight_position` FOREIGN KEY (`position_id`) REFERENCES `job_position` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 207 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '岗位匹配权重配置表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of job_match_weight_config
-- ----------------------------
INSERT INTO `job_match_weight_config` VALUES (127, 2, 3, '技能匹配', 'skills', 0.4, 0, 1, '技能匹配权重配置', '技能匹配', 1, 1, 5, 'company');
INSERT INTO `job_match_weight_config` VALUES (128, 2, 3, '学历匹配', 'education', 0.2, 0, 1, '学历匹配权重配置', '学历匹配', 1, 2, 5, 'company');
INSERT INTO `job_match_weight_config` VALUES (129, 2, 3, '经验匹配', 'experience', 0.2, 0, 1, '经验匹配权重配置', '经验匹配', 1, 3, 5, 'company');
INSERT INTO `job_match_weight_config` VALUES (130, 2, 3, '薪资匹配', 'salary', 0.2, 0, 1, '薪资匹配权重配置', '薪资匹配', 1, 4, 5, 'company');
INSERT INTO `job_match_weight_config` VALUES (131, 3, 4, '技能匹配', 'skills', 0.4, 0, 1, '技能匹配权重配置', '技能匹配', 1, 1, 5, 'company');
INSERT INTO `job_match_weight_config` VALUES (132, 3, 4, '学历匹配', 'education', 0.2, 0, 1, '学历匹配权重配置', '学历匹配', 1, 2, 5, 'company');
INSERT INTO `job_match_weight_config` VALUES (133, 3, 4, '经验匹配', 'experience', 0.2, 0, 1, '经验匹配权重配置', '经验匹配', 1, 3, 5, 'company');
INSERT INTO `job_match_weight_config` VALUES (134, 3, 4, '薪资匹配', 'salary', 0.2, 0, 1, '薪资匹配权重配置', '薪资匹配', 1, 4, 5, 'company');
INSERT INTO `job_match_weight_config` VALUES (171, 4, 9, '技能匹配', 'skills', 0.4, 0, 1, '技能匹配权重配置', '技能匹配', 1, 1, 0, 'company');
INSERT INTO `job_match_weight_config` VALUES (172, 4, 9, '学历匹配', 'education', 0.2, 0, 1, '学历匹配权重配置', '学历匹配', 1, 2, 0, 'company');
INSERT INTO `job_match_weight_config` VALUES (173, 4, 9, '经验匹配', 'experience', 0.2, 0, 1, '经验匹配权重配置', '经验匹配', 1, 3, 0, 'company');
INSERT INTO `job_match_weight_config` VALUES (174, 4, 9, '薪资匹配', 'salary', 0.2, 0, 1, '薪资匹配权重配置', '薪资匹配', 1, 4, 0, 'company');
INSERT INTO `job_match_weight_config` VALUES (187, 1, 2, '技能匹配', 'skills', 0.4, 0, 1, '技能匹配权重配置', '技能匹配', 1, 1, 0, 'company');
INSERT INTO `job_match_weight_config` VALUES (188, 1, 2, '学历匹配', 'education', 0.2, 0, 1, '学历匹配权重配置', '学历匹配', 1, 2, 0, 'company');
INSERT INTO `job_match_weight_config` VALUES (189, 1, 2, '经验匹配', 'experience', 0.2, 0, 1, '经验匹配权重配置', '经验匹配', 1, 3, 0, 'company');
INSERT INTO `job_match_weight_config` VALUES (190, 1, 2, '薪资匹配', 'salary', 0.2, 0, 1, '薪资匹配权重配置', '薪资匹配', 1, 4, 0, 'company');
INSERT INTO `job_match_weight_config` VALUES (203, 1, 1, '技能匹配', 'skills', 0.4, 0, 1, '技能匹配权重配置', '技能匹配', 1, 1, 0, 'company');
INSERT INTO `job_match_weight_config` VALUES (204, 1, 1, '学历匹配', 'education', 0.2, 0, 1, '学历匹配权重配置', '学历匹配', 1, 2, 0, 'company');
INSERT INTO `job_match_weight_config` VALUES (205, 1, 1, '经验匹配', 'experience', 0.2, 0, 1, '经验匹配权重配置', '经验匹配', 1, 3, 0, 'company');
INSERT INTO `job_match_weight_config` VALUES (206, 1, 1, '薪资匹配', 'salary', 0.2, 0, 1, '薪资匹配权重配置', '薪资匹配', 1, 4, 0, 'company');

-- ----------------------------
-- Table structure for job_position
-- ----------------------------
DROP TABLE IF EXISTS `job_position`;
CREATE TABLE `job_position`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `company_id` bigint NOT NULL COMMENT '企业ID',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '岗位标题',
  `category` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '岗位类别',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '岗位描述（富文本）',
  `requirements` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '岗位要求（富文本）',
  `salary_min` decimal(10, 2) NULL DEFAULT NULL COMMENT '最低薪资',
  `salary_max` decimal(10, 2) NULL DEFAULT NULL COMMENT '最高薪资',
  `salary_unit` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '元/月' COMMENT '薪资单位',
  `work_city` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '工作城市',
  `experience_required` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '要求工作年限',
  `education_required` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '要求学历',
  `work_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '全职' COMMENT '工作性质',
  `status` tinyint NULL DEFAULT 0 COMMENT '状态：0-待审核 1-已通过 2-已拒绝 3-已下架',
  `view_count` int NULL DEFAULT 0 COMMENT '浏览量',
  `collect_count` int NULL DEFAULT 0 COMMENT '收藏量',
  `publish_time` datetime NULL DEFAULT NULL COMMENT '发布时间',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_company_id`(`company_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_category`(`category` ASC) USING BTREE,
  INDEX `idx_work_city`(`work_city` ASC) USING BTREE,
  INDEX `idx_education_required`(`education_required` ASC) USING BTREE,
  INDEX `idx_experience_required`(`experience_required` ASC) USING BTREE,
  INDEX `idx_salary_min`(`salary_min` ASC) USING BTREE,
  INDEX `idx_salary_max`(`salary_max` ASC) USING BTREE,
  INDEX `idx_company_status`(`company_id` ASC, `status` ASC) USING BTREE,
  FULLTEXT INDEX `idx_title`(`title`, `description`, `requirements`),
  CONSTRAINT `job_position_ibfk_1` FOREIGN KEY (`company_id`) REFERENCES `company` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '岗位表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of job_position
-- ----------------------------
INSERT INTO `job_position` VALUES (1, 1, 'Java高级开发工程师', '技术', '负责阿里巴巴电商平台核心系统架构设计与开发', '1. 精通Java语言 2. 熟悉SpringCloud微服务架构 3. 有大型项目经验', 25010.00, 40000.00, '元/月', '杭州', '5-10年', '本科', '全职', 1, 6, 1, '2025-12-19 11:24:37', '2025-12-19 11:24:37', '2026-04-29 20:50:35');
INSERT INTO `job_position` VALUES (2, 1, '产品经理（电商方向）', '产品运营', '负责淘宝APP某业务线产品规划与迭代', '1. 3年以上产品经验 2. 有电商行业背景 3. 数据敏感度高', 20000.00, 35000.00, '元/月', '杭州', '3-5年', '本科', '全职', 1, 2, 1, '2025-12-19 11:24:37', '2025-12-19 11:24:37', '2026-04-29 21:40:17');
INSERT INTO `job_position` VALUES (3, 2, '前端开发工程师', '技术开发', '负责腾讯社交产品前端开发', '1. 精通Vue/React 2. 熟悉前端工程化 3. 有小程序开发经验优先', 15000.00, 25000.00, '元/月', '深圳', '3-5年', '本科', '全职', 1, 7, 1, '2026-01-14 09:37:24', '2025-12-19 11:24:37', '2026-04-29 21:27:06');
INSERT INTO `job_position` VALUES (4, 3, '算法工程师（NLP方向）', '技术开发', '负责百度搜索算法优化和AI技术研发', '1. 计算机相关专业硕士 2. 熟悉深度学习框架 3. 发表过顶会论文优先', 30000.00, 50000.00, '元/月', '北京', '3-5年', '硕士', '全职', 1, 2, 0, '2025-12-19 11:24:37', '2025-12-19 11:24:37', '2026-04-29 21:40:21');
INSERT INTO `job_position` VALUES (9, 4, 'Java开发', '技术', '会使用Java', '不限', 3000.00, 4500.00, '元/月', '广州', '应届生', '本科', '全职', 1, 4, 1, '2026-01-21 14:49:02', '2026-01-21 14:49:02', '2026-04-29 21:40:07');
INSERT INTO `job_position` VALUES (10, 5, '运营', '运营', 'qqqq', '1111', 1000.00, 4000.00, '元/月', '北京', '1-3年', '本科', '全职', 1, 1, 1, '2026-04-20 01:21:33', '2026-04-20 01:21:32', '2026-04-29 20:28:09');

-- ----------------------------
-- Table structure for job_seeker
-- ----------------------------
DROP TABLE IF EXISTS `job_seeker`;
CREATE TABLE `job_seeker`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户名',
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '加密密码',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '手机号',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '邮箱',
  `real_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '真实姓名',
  `gender` tinyint NULL DEFAULT NULL COMMENT '性别：0-未知 1-男 2-女',
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '头像URL',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态：0-禁用 1-正常',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `last_login_time` datetime NULL DEFAULT NULL COMMENT '最后登录时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `username`(`username` ASC) USING BTREE,
  INDEX `idx_username`(`username` ASC) USING BTREE,
  INDEX `idx_phone`(`phone` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '求职者表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of job_seeker
-- ----------------------------
INSERT INTO `job_seeker` VALUES (1, 'zhangsan', '$2a$10$huUxI4rXv1YiAejlGUjBCe.7CmBxJIWWPVPSO9IGIAMTI8Kg1EZcq', '13800138001', 'zhangsan@example.com', '张三', 1, '', 1, '2025-12-19 11:24:37', '2026-01-22 17:30:06', '2026-01-22 17:30:06');
INSERT INTO `job_seeker` VALUES (2, 'lisi', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTV6uW6', '13800138002', 'lisi@example.com', '李四', 2, '', 1, '2025-12-19 11:24:37', '2026-01-04 16:14:58', NULL);
INSERT INTO `job_seeker` VALUES (4, 'test', '$2a$10$qsJbU79NCtA6q3wTUexgPO1uRzhIGnNEMhGLxuyjW932pmdYkX0Bi', '13800138000', 'test@example.com', '测试求职者', NULL, NULL, 1, '2025-12-19 22:28:48', '2025-12-26 21:40:48', '2025-12-26 21:40:49');
INSERT INTO `job_seeker` VALUES (5, 'zhang', '$2a$10$9/ghHxdtI0LsuMa20qbThOzdraCObEgCoCPDoSdqGkKHq8upiWcUS', '15354896544', '2320428177@qq.com', '张', 1, NULL, 1, '2025-12-26 21:41:32', '2026-04-20 00:54:12', '2026-04-20 00:54:12');
INSERT INTO `job_seeker` VALUES (6, '111', '$2a$10$pxD7dYWUQrt8mLuaqOrRs.G3I6vBJsbMUuZNhQ4StFoIqnDX2ngjm', '15354896549', 'company@example.com', '小张', 2, '/uploads/avatars/de3b3c7a-7e3b-4587-ad61-b47d8b66d54d.png', 1, '2025-12-31 16:06:59', '2026-05-04 19:43:01', '2026-05-04 19:43:02');
INSERT INTO `job_seeker` VALUES (7, '222', '$2a$10$RHi8WKfA.zZHnLmze31E7OEN60p2.cWaSrhZj8SuiB3sUv9nno8gK', '85022088', 'cfxybgs@cfxy.edu.cn', '王婉', 1, NULL, 1, '2026-01-16 15:41:57', '2026-01-16 15:46:25', '2026-01-16 15:46:25');
INSERT INTO `job_seeker` VALUES (8, '张三', '$2a$10$W7FKFvbI5NAgYQQH.zXwn.o7Krybp2l8EJU8unClmbI.oCPgU8rtq', '12345678955', '2320428573@qq.com', '张三', 1, '/uploads/avatars/f8556b33-18f6-42fc-92f2-971266a8d370.png', 1, '2026-04-19 21:12:11', '2026-04-19 21:12:46', '2026-04-19 21:12:23');
INSERT INTO `job_seeker` VALUES (9, '李四', '$2a$10$lOL04g5nL.MMmNz3VexXVOrLhzQLREnOA517PUCbBEwZ5bxUG3aEG', '12345678956', '2320428574@qq.com', '李四', 1, '/uploads/avatars/063ad8ae-b34b-46c9-b5b8-b5bdfdf66387.png', 1, '2026-04-19 21:15:59', '2026-04-19 21:16:25', '2026-04-19 21:16:09');
INSERT INTO `job_seeker` VALUES (10, '王五', '$2a$10$9i5OxLtiLtEH0ynu6xIQGu/vKq5Lya1u4C3k2IZ5VEsLlrrmFvLMu', '12345678957', '2320428577@qq.com', '王五', 1, NULL, 1, '2026-04-20 00:54:45', '2026-04-20 00:54:53', '2026-04-20 00:54:53');

-- ----------------------------
-- Table structure for resume
-- ----------------------------
DROP TABLE IF EXISTS `resume`;
CREATE TABLE `resume`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `seeker_id` bigint NOT NULL COMMENT '求职者ID',
  `resume_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '简历名称',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '姓名',
  `gender` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '性别',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '联系电话',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '联系邮箱',
  `expected_salary` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '期望薪资',
  `work_experience_years` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '工作经验',
  `school_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '学校名称',
  `major_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '专业名称',
  `education_level` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '学历',
  `education_experience` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '教育经历（JSON格式）',
  `enrollment_date` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '入学时间',
  `graduation_date` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '毕业时间',
  `major_courses` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '主修课程',
  `work_company_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '工作公司名称',
  `work_position_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '工作职位名称',
  `work_entry_date` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '入职时间',
  `work_departure_date` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '离职时间',
  `work_description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '工作描述',
  `project_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '项目名称',
  `project_start_date` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '项目开始时间',
  `project_end_date` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '项目结束时间',
  `project_description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '项目描述',
  `my_responsibilities` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '我的职责',
  `project_achievements` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '项目成果',
  `education` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '学历',
  `major` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '专业',
  `work_experience` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '工作经历（JSON格式）',
  `skills` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '技能（逗号分隔）',
  `project_experience` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '项目经历（JSON格式）',
  `self_evaluation` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '自我评价',
  `expected_salary_min` decimal(10, 2) NULL DEFAULT NULL COMMENT '期望最低薪资',
  `expected_salary_max` decimal(10, 2) NULL DEFAULT NULL COMMENT '期望最高薪资',
  `attachment_path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '附件简历路径',
  `photo_path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '求职者证件照路径',
  `is_default` tinyint NULL DEFAULT 0 COMMENT '是否默认简历：0-否 1-是',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_seeker_id`(`seeker_id` ASC) USING BTREE,
  INDEX `idx_education_level`(`education_level` ASC) USING BTREE,
  INDEX `idx_work_experience`(`work_experience_years` ASC) USING BTREE,
  FULLTEXT INDEX `ft_idx_skills`(`skills`),
  CONSTRAINT `resume_ibfk_1` FOREIGN KEY (`seeker_id`) REFERENCES `job_seeker` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 22 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '简历表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of resume
-- ----------------------------
INSERT INTO `resume` VALUES (7, 6, 'test', '张张', '女', '15354896544', '123456@qq.com', '5k-10k', '应届生', '赤峰大学', '信息与计算科学', '本科', '[{\"schoolName\":\"内蒙古大学\",\"majorName\":\"计算机科学与技术\",\"educationLevel\":\"硕士\",\"enrollmentDate\":\"2026-01-31\",\"graduationDate\":\"2026-04-05\",\"majorCourses\":\"啥都学\"}]', '2026-01-05', '2026-01-30', '数据结构，操作系统', '青软创新科技', '人工智能', '2026-01-05', '2026-01-31', '人工智能的开发', '招聘系统', '2026-01-31', '2026-02-07', '招聘系统', '开发', '完成', '本科', '信息与计算科学', '[{\"workCompanyName\":\"青软创新科技\",\"workPositionName\":\"人工智能\",\"workEntryDate\":\"2026-01-05\",\"workDepartureDate\":\"2026-01-31\",\"workDescription\":\"人工智能的开发\"}]', 'Java,Python,Vue.js', '[{\"projectName\":\"招聘系统\",\"projectStartDate\":\"2026-01-31\",\"projectEndDate\":\"2026-02-07\",\"projectDescription\":\"招聘系统\",\"myResponsibilities\":\"开发\",\"projectAchievements\":\"完成\"}]', '学习能力强', 5000.00, 10000.00, NULL, 'http://localhost:8080/uploads/2026/01/05/bc23f76e-e486-4fa5-aa30-a6f6514e4ac8.png', 0, '2026-01-05 13:21:34', '2026-01-16 12:01:56');
INSERT INTO `resume` VALUES (10, 6, '张', '张张', '女', '12345678998', '2320428173@qq.com', '5k-10k', '应届生', '赤峰学院', '大数据', '本科', '[{\"schoolName\":\"赤峰学院\",\"majorName\":\"大数据\",\"educationLevel\":\"本科\",\"educationIndex\":2,\"enrollmentDate\":\"2026-01-07\",\"graduationDate\":\"2026-02-28\",\"majorCourses\":\"数据结构\"}]', '2026-01-07', '2026-02-28', '数据结构', '青软创新科技', '人工智能开发', '2026-01-07', '2026-05-09', '人工智能产品的开发工作', 'it招聘网站设计', '2026-02-08', '2026-02-07', '为it行业人才招聘提供技术支持', '前后端接口开发及调用', '项目成功落地', '本科', '大数据', '[{\"workCompanyName\":\"青软创新科技\",\"workPositionName\":\"人工智能开发\",\"workEntryDate\":\"2026-01-07\",\"workDepartureDate\":\"2026-05-09\",\"workDescription\":\"人工智能产品的开发工作\"}]', 'java，vue', '[{\"projectName\":\"it招聘网站设计\",\"projectStartDate\":\"2026-02-08\",\"projectEndDate\":\"2026-02-07\",\"projectDescription\":\"为it行业人才招聘提供技术支持\",\"myResponsibilities\":\"前后端接口开发及调用\",\"projectAchievements\":\"项目成功落地\"},{\"projectName\":\"投票系统\",\"projectStartDate\":\"2026-01-15\",\"projectEndDate\":\"2026-01-15\",\"projectDescription\":\"为小型企业，社区提供公开透明的投票系统支持\",\"myResponsibilities\":\"前后端的开发\",\"projectAchievements\":\"成功落地，完成测试\"}]', '很好', 5000.00, 10000.00, NULL, 'http://localhost:8080/uploads/2026/01/07/c57a397e-30ab-4322-9024-0bb8c216ab48.png', 1, '2026-01-07 09:57:35', '2026-01-16 12:01:56');
INSERT INTO `resume` VALUES (12, 1, '111', '1111', '男', '111111', '111111', '20k-30k', '应届生', '111', '111', '本科', '[{\"schoolName\":\"111\",\"majorName\":\"111\",\"educationLevel\":\"本科\",\"enrollmentDate\":\"2026-01-10\",\"graduationDate\":\"2026-01-10\",\"majorCourses\":\"11111\"}]', '2026-01-10', '2026-01-10', '11111', '1111', '11111', '2026-01-10', '2026-01-10', '111111', '11111', '2026-01-10', '2026-01-10', '11111', '11111', '11111', '本科', '111', '[{\"workCompanyName\":\"1111\",\"workPositionName\":\"11111\",\"workEntryDate\":\"2026-01-10\",\"workDepartureDate\":\"2026-01-10\",\"workDescription\":\"111111\"}]', '1111', '[{\"projectName\":\"11111\",\"projectStartDate\":\"2026-01-10\",\"projectEndDate\":\"2026-01-10\",\"projectDescription\":\"11111\",\"myResponsibilities\":\"11111\",\"projectAchievements\":\"11111\"}]', '11111111', 20000.00, 30000.00, '', '', 0, '2026-01-10 18:46:34', '2026-01-10 18:46:34');
INSERT INTO `resume` VALUES (13, 5, '1111', '11111', '男', '11111', '11111', '15k-20k', '应届生', '11111', '11111', '本科', '[{\"schoolName\":\"11111\",\"majorName\":\"11111\",\"educationLevel\":\"本科\",\"enrollmentDate\":\"2026-01-10\",\"graduationDate\":\"2026-01-10\",\"majorCourses\":\"11111\"}]', '2026-01-10', '2026-01-10', '11111', '11111', '1111', '2026-01-10', '2026-01-10', '11111', '111111', '2026-01-10', '2026-01-10', '11111', '1111', '1111', '本科', '11111', '[{\"workCompanyName\":\"11111\",\"workPositionName\":\"1111\",\"workEntryDate\":\"2026-01-10\",\"workDepartureDate\":\"2026-01-10\",\"workDescription\":\"11111\"}]', '1111', '[{\"projectName\":\"111111\",\"projectStartDate\":\"2026-01-10\",\"projectEndDate\":\"2026-01-10\",\"projectDescription\":\"11111\",\"myResponsibilities\":\"1111\",\"projectAchievements\":\"1111\"}]', '1111', 15000.00, 20000.00, '', '', 0, '2026-01-10 18:48:29', '2026-01-10 22:13:57');
INSERT INTO `resume` VALUES (20, 8, 'Java高级', '张三', '男', '12345678955', '2320428573@qq.com', '10k-15k', '应届生', '赤峰大学', '大数据', '本科', '[{\"schoolName\":\"赤峰大学\",\"majorName\":\"大数据\",\"educationLevel\":\"本科\",\"enrollmentDate\":\"2026-04-19\",\"graduationDate\":\"2026-04-19\",\"majorCourses\":\"数据库\"}]', '2026-04-19', '2026-04-19', '数据库', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '本科', '大数据', '[]', 'Java，python', '[]', '学习能力强', 10000.00, 15000.00, NULL, 'http://localhost:8080/uploads/2026/04/19/bbc9e439-ada1-429c-be02-c10371625648.png', 0, '2026-04-19 21:14:58', '2026-04-19 21:14:58');
INSERT INTO `resume` VALUES (21, 9, 'Java高级', '李四', '男', '15354896588', '2320428174@qq.com', '5k-10k', '1年以下', '赤峰大学', '软件工程', '本科', '[{\"schoolName\":\"赤峰大学\",\"majorName\":\"软件工程\",\"educationLevel\":\"本科\",\"enrollmentDate\":\"2026-04-19\",\"graduationDate\":\"2026-04-19\",\"majorCourses\":\"mysql数据库\"}]', '2026-04-19', '2026-04-19', 'mysql数据库', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '本科', '软件工程', '[]', 'mysql，vue', '[]', '', 5000.00, 10000.00, NULL, 'http://localhost:8080/uploads/2026/04/19/a2a92d1f-7b3b-462b-9549-704fa904c5bd.png', 0, '2026-04-19 21:18:11', '2026-04-19 21:18:11');

-- ----------------------------
-- Table structure for system_log
-- ----------------------------
DROP TABLE IF EXISTS `system_log`;
CREATE TABLE `system_log`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `action` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '操作类型',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '操作内容',
  `operator` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '操作人',
  `ip` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'IP地址',
  `create_time` datetime NOT NULL COMMENT '创建时间',
  `type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'operation' COMMENT '日志类型：operation(操作日志), system(系统日志), error(异常日志)',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_create_time`(`create_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 84 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '系统日志表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of system_log
-- ----------------------------
INSERT INTO `system_log` VALUES (1, '管理员登录', '管理员 admin 登录成功', 'admin', '0:0:0:0:0:0:0:1', '2026-04-19 23:32:39', 'operation');
INSERT INTO `system_log` VALUES (3, '系统启动', '系统成功启动', '系统', '127.0.0.1', '2026-04-19 23:55:07', 'system');
INSERT INTO `system_log` VALUES (4, '系统启动', '系统成功启动', '系统', '127.0.0.1', '2026-04-20 00:01:15', 'system');
INSERT INTO `system_log` VALUES (5, '系统启动', '系统成功启动', '系统', '127.0.0.1', '2026-04-20 00:09:19', 'system');
INSERT INTO `system_log` VALUES (8, '系统启动', '系统成功启动', '系统', '127.0.0.1', '2026-04-20 00:24:17', 'system');
INSERT INTO `system_log` VALUES (9, '管理员登录', '管理员 admin 登录成功', 'admin', '127.0.0.1', '2026-04-20 00:24:36', 'operation');
INSERT INTO `system_log` VALUES (10, '系统启动', '系统成功启动', '系统', '127.0.0.1', '2026-04-20 00:38:09', 'system');
INSERT INTO `system_log` VALUES (11, '系统启动', '系统成功启动', '系统', '127.0.0.1', '2026-04-20 00:48:26', 'system');
INSERT INTO `system_log` VALUES (12, '系统启动', '系统成功启动', '系统', '127.0.0.1', '2026-04-20 00:50:51', 'system');
INSERT INTO `system_log` VALUES (13, '求职者登录', '求职者 111 登录成功', '111', '0:0:0:0:0:0:0:1', '2026-04-20 00:53:44', 'operation');
INSERT INTO `system_log` VALUES (14, '求职者登录', '求职者 zhang 登录成功', 'zhang', '0:0:0:0:0:0:0:1', '2026-04-20 00:54:12', 'operation');
INSERT INTO `system_log` VALUES (15, '求职者登录', '求职者 王五 登录成功', '王五', '0:0:0:0:0:0:0:1', '2026-04-20 00:54:53', 'operation');
INSERT INTO `system_log` VALUES (16, '管理员登录', '管理员 admin 登录成功', 'admin', '0:0:0:0:0:0:0:1', '2026-04-20 00:55:03', 'operation');
INSERT INTO `system_log` VALUES (17, '系统启动', '系统成功启动', '系统', '127.0.0.1', '2026-04-20 01:03:41', 'system');
INSERT INTO `system_log` VALUES (18, '企业登录', '企业 alibaba 登录成功', 'alibaba', '0:0:0:0:0:0:0:1', '2026-04-20 01:04:06', 'operation');
INSERT INTO `system_log` VALUES (19, '管理员登录', '管理员 admin 登录成功', 'admin', '0:0:0:0:0:0:0:1', '2026-04-20 01:06:53', 'operation');
INSERT INTO `system_log` VALUES (20, '企业登录', '企业 douyin 登录失败：用户名或密码错误', 'douyin', '0:0:0:0:0:0:0:1', '2026-04-20 01:07:18', 'operation');
INSERT INTO `system_log` VALUES (21, '企业登录', '企业 douyin 登录成功', 'douyin', '0:0:0:0:0:0:0:1', '2026-04-20 01:08:05', 'operation');
INSERT INTO `system_log` VALUES (22, '系统启动', '系统成功启动', '系统', '127.0.0.1', '2026-04-20 01:13:37', 'system');
INSERT INTO `system_log` VALUES (23, '管理员登录', '管理员 admin 登录成功', 'admin', '0:0:0:0:0:0:0:1', '2026-04-20 01:26:14', 'operation');
INSERT INTO `system_log` VALUES (24, '求职者登录', '求职者 111 登录成功', '111', '0:0:0:0:0:0:0:1', '2026-04-20 01:41:53', 'operation');
INSERT INTO `system_log` VALUES (25, '企业登录', '企业 alibaba 登录成功', 'alibaba', '0:0:0:0:0:0:0:1', '2026-04-20 01:42:19', 'operation');
INSERT INTO `system_log` VALUES (26, '求职者登录', '求职者 111 登录成功', '111', '0:0:0:0:0:0:0:1', '2026-04-20 01:50:20', 'operation');
INSERT INTO `system_log` VALUES (27, '管理员登录', '管理员 admin 登录成功', 'admin', '0:0:0:0:0:0:0:1', '2026-04-20 01:50:56', 'operation');
INSERT INTO `system_log` VALUES (28, '系统启动', '系统成功启动', '系统', '127.0.0.1', '2026-04-20 15:55:42', 'system');
INSERT INTO `system_log` VALUES (29, '求职者登录', '求职者 111 登录成功', '111', '0:0:0:0:0:0:0:1', '2026-04-20 15:56:00', 'operation');
INSERT INTO `system_log` VALUES (30, '企业登录', '企业 alibaba 登录成功', 'alibaba', '0:0:0:0:0:0:0:1', '2026-04-20 15:56:10', 'operation');
INSERT INTO `system_log` VALUES (31, '管理员登录', '管理员 admin 登录成功', 'admin', '0:0:0:0:0:0:0:1', '2026-04-20 15:56:16', 'operation');
INSERT INTO `system_log` VALUES (32, '系统启动', '系统成功启动', '系统', '127.0.0.1', '2026-04-23 13:18:10', 'system');
INSERT INTO `system_log` VALUES (33, '管理员登录', '管理员 admin 登录成功', 'admin', '0:0:0:0:0:0:0:1', '2026-04-23 13:19:10', 'operation');
INSERT INTO `system_log` VALUES (34, '企业登录', '企业 alibaba 登录成功', 'alibaba', '0:0:0:0:0:0:0:1', '2026-04-23 13:20:04', 'operation');
INSERT INTO `system_log` VALUES (35, '系统启动', '系统成功启动', '系统', '127.0.0.1', '2026-04-29 20:17:24', 'system');
INSERT INTO `system_log` VALUES (36, '求职者登录', '求职者 111 登录成功', '111', '0:0:0:0:0:0:0:1', '2026-04-29 20:17:37', 'operation');
INSERT INTO `system_log` VALUES (37, '系统启动', '系统成功启动', '系统', '127.0.0.1', '2026-04-29 20:24:12', 'system');
INSERT INTO `system_log` VALUES (38, '系统启动', '系统成功启动', '系统', '127.0.0.1', '2026-04-29 20:27:25', 'system');
INSERT INTO `system_log` VALUES (39, '求职者登录', '求职者 111 登录成功', '111', '0:0:0:0:0:0:0:1', '2026-04-29 20:27:39', 'operation');
INSERT INTO `system_log` VALUES (40, '系统启动', '系统成功启动', '系统', '127.0.0.1', '2026-04-29 20:30:25', 'system');
INSERT INTO `system_log` VALUES (41, '企业登录', '企业 alibaba 登录成功', 'alibaba', '0:0:0:0:0:0:0:1', '2026-04-29 20:32:31', 'operation');
INSERT INTO `system_log` VALUES (42, '管理员登录', '管理员 admin 登录成功', 'admin', '0:0:0:0:0:0:0:1', '2026-04-29 20:33:24', 'operation');
INSERT INTO `system_log` VALUES (43, '系统启动', '系统成功启动', '系统', '127.0.0.1', '2026-04-29 20:37:21', 'system');
INSERT INTO `system_log` VALUES (44, '求职者登录', '求职者 alibaba 登录失败：用户名或密码错误', 'alibaba', '0:0:0:0:0:0:0:1', '2026-04-29 20:38:42', 'operation');
INSERT INTO `system_log` VALUES (45, '企业登录', '企业 alibaba 登录成功', 'alibaba', '0:0:0:0:0:0:0:1', '2026-04-29 20:38:46', 'operation');
INSERT INTO `system_log` VALUES (46, '求职者登录', '求职者 111 登录成功', '111', '0:0:0:0:0:0:0:1', '2026-04-29 20:42:49', 'operation');
INSERT INTO `system_log` VALUES (47, '系统异常', '异常信息: Required request parameter \'keyword\' for method parameter type String is not present\n请求路径: /api/public/search/jobs\n请求方法: GET', '系统', '0:0:0:0:0:0:0:1', '2026-04-29 20:49:55', 'error');
INSERT INTO `system_log` VALUES (48, '系统异常', '异常信息: Required request parameter \'keyword\' for method parameter type String is not present\n请求路径: /api/public/search/jobs\n请求方法: GET', '系统', '0:0:0:0:0:0:0:1', '2026-04-29 20:50:40', 'error');
INSERT INTO `system_log` VALUES (49, '系统启动', '系统成功启动', '系统', '127.0.0.1', '2026-04-29 20:53:31', 'system');
INSERT INTO `system_log` VALUES (50, '求职者登录', '求职者 111 登录成功', '111', '0:0:0:0:0:0:0:1', '2026-04-29 22:21:15', 'operation');
INSERT INTO `system_log` VALUES (51, '系统启动', '系统成功启动', '系统', '127.0.0.1', '2026-04-29 22:24:42', 'system');
INSERT INTO `system_log` VALUES (52, '求职者登录', '求职者 111 登录成功', '111', '0:0:0:0:0:0:0:1', '2026-04-29 22:28:35', 'operation');
INSERT INTO `system_log` VALUES (53, '系统启动', '系统成功启动', '系统', '127.0.0.1', '2026-04-29 22:35:05', 'system');
INSERT INTO `system_log` VALUES (54, '系统启动', '系统成功启动', '系统', '127.0.0.1', '2026-04-29 22:44:51', 'system');
INSERT INTO `system_log` VALUES (55, '系统启动', '系统成功启动', '系统', '127.0.0.1', '2026-05-04 17:25:33', 'system');
INSERT INTO `system_log` VALUES (56, '企业登录', '企业 test_company 登录成功', 'test_company', '0:0:0:0:0:0:0:1', '2026-05-04 17:26:05', 'operation');
INSERT INTO `system_log` VALUES (57, '企业登录', '企业 tencent 登录成功', 'tencent', '0:0:0:0:0:0:0:1', '2026-05-04 17:26:31', 'operation');
INSERT INTO `system_log` VALUES (58, '企业登录', '企业 alibaba 登录成功', 'alibaba', '0:0:0:0:0:0:0:1', '2026-05-04 17:27:14', 'operation');
INSERT INTO `system_log` VALUES (59, '求职者登录', '求职者 111 登录成功', '111', '0:0:0:0:0:0:0:1', '2026-05-04 17:27:49', 'operation');
INSERT INTO `system_log` VALUES (60, '企业登录', '企业 alibaba 登录成功', 'alibaba', '0:0:0:0:0:0:0:1', '2026-05-04 17:29:43', 'operation');
INSERT INTO `system_log` VALUES (61, '系统启动', '系统成功启动', '系统', '127.0.0.1', '2026-05-04 17:31:25', 'system');
INSERT INTO `system_log` VALUES (62, '管理员登录', '管理员 admin 登录成功', 'admin', '0:0:0:0:0:0:0:1', '2026-05-04 17:41:42', 'operation');
INSERT INTO `system_log` VALUES (63, '系统异常', '异常信息: No static resource api/feedback/list.\n请求路径: /api/feedback/list\n请求方法: GET', '系统', '0:0:0:0:0:0:0:1', '2026-05-04 18:22:57', 'error');
INSERT INTO `system_log` VALUES (64, '系统启动', '系统成功启动', '系统', '127.0.0.1', '2026-05-04 18:39:46', 'system');
INSERT INTO `system_log` VALUES (65, '系统异常', '异常信息: \r\n### Error querying database.  Cause: java.sql.SQLSyntaxErrorException: Table \'it_recruitment.feedback\' doesn\'t exist\r\n### The error may exist in file [D:\\IT_recruitment_website\\IT_springboot\\target\\classes\\mapper\\FeedbackMapper.xml]\r\n### The error may involve defaultParameterMap\r\n### The error occurred while setting parameters\r\n### SQL: SELECT * FROM feedback                    ORDER BY create_time DESC         LIMIT ?, ?\r\n### Cause: java.sql.SQLSyntaxErrorException: Table \'it_recruitment.feedback\' doesn\'t exist\n; bad SQL grammar []\n请求路径: /api/feedback/list\n请求方法: GET', '系统', '0:0:0:0:0:0:0:1', '2026-05-04 18:40:07', 'error');
INSERT INTO `system_log` VALUES (66, '系统启动', '系统成功启动', '系统', '127.0.0.1', '2026-05-04 19:19:26', 'system');
INSERT INTO `system_log` VALUES (67, '系统异常', '异常信息: null\n请求路径: /api/feedback/1/status\n请求方法: PUT', '系统', '0:0:0:0:0:0:0:1', '2026-05-04 19:20:53', 'error');
INSERT INTO `system_log` VALUES (68, '系统异常', '异常信息: null\n请求路径: /api/feedback/1/status\n请求方法: PUT', '系统', '0:0:0:0:0:0:0:1', '2026-05-04 19:22:55', 'error');
INSERT INTO `system_log` VALUES (69, '系统异常', '异常信息: null\n请求路径: /api/feedback/1/status\n请求方法: PUT', '系统', '0:0:0:0:0:0:0:1', '2026-05-04 19:29:17', 'error');
INSERT INTO `system_log` VALUES (70, '系统启动', '系统成功启动', '系统', '127.0.0.1', '2026-05-04 19:42:20', 'system');
INSERT INTO `system_log` VALUES (71, '求职者登录', '求职者 111 登录成功', '111', '0:0:0:0:0:0:0:1', '2026-05-04 19:43:01', 'operation');
INSERT INTO `system_log` VALUES (72, '系统异常', '异常信息: null\n请求路径: /api/feedback/2/status\n请求方法: PUT', '系统', '0:0:0:0:0:0:0:1', '2026-05-04 19:45:43', 'error');
INSERT INTO `system_log` VALUES (73, '系统异常', '异常信息: null\n请求路径: /api/feedback/2/status\n请求方法: PUT', '系统', '0:0:0:0:0:0:0:1', '2026-05-04 19:47:49', 'error');
INSERT INTO `system_log` VALUES (74, '系统异常', '异常信息: null\n请求路径: /api/feedback/2/status\n请求方法: PUT', '系统', '0:0:0:0:0:0:0:1', '2026-05-04 19:48:03', 'error');
INSERT INTO `system_log` VALUES (75, '系统启动', '系统成功启动', '系统', '127.0.0.1', '2026-05-04 20:04:43', 'system');
INSERT INTO `system_log` VALUES (76, '系统启动', '系统成功启动', '系统', '127.0.0.1', '2026-05-04 20:08:56', 'system');
INSERT INTO `system_log` VALUES (77, '系统启动', '系统成功启动', '系统', '127.0.0.1', '2026-05-04 20:12:47', 'system');
INSERT INTO `system_log` VALUES (78, '系统异常', '异常信息: null\n请求路径: /api/feedback/3/status\n请求方法: PUT', '系统', '0:0:0:0:0:0:0:1', '2026-05-04 20:13:53', 'error');
INSERT INTO `system_log` VALUES (79, '系统异常', '异常信息: null\n请求路径: /api/feedback/3/status\n请求方法: PUT', '系统', '0:0:0:0:0:0:0:1', '2026-05-04 20:14:05', 'error');
INSERT INTO `system_log` VALUES (80, '系统异常', '异常信息: null\n请求路径: /api/feedback/4/status\n请求方法: PUT', '系统', '0:0:0:0:0:0:0:1', '2026-05-04 20:14:40', 'error');
INSERT INTO `system_log` VALUES (81, '系统启动', '系统成功启动', '系统', '127.0.0.1', '2026-05-04 20:17:49', 'system');
INSERT INTO `system_log` VALUES (82, '系统启动', '系统成功启动', '系统', '127.0.0.1', '2026-05-04 20:32:09', 'system');
INSERT INTO `system_log` VALUES (83, '系统启动', '系统成功启动', '系统', '127.0.0.1', '2026-05-04 20:45:55', 'system');

SET FOREIGN_KEY_CHECKS = 1;
