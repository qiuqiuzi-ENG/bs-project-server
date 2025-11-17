-- =============================================
-- AI聊天记录持久化数据库脚本
-- 功能：支持AI智能推荐项目的聊天记录保存
-- 作者：HIT项目团队
-- 日期：2025-01-27
-- =============================================

-- ----------------------------
-- 表1：AI聊天会话表
-- 用途：存储用户与AI的聊天会话信息
-- ----------------------------
DROP TABLE IF EXISTS `ai_chat_session`;
CREATE TABLE `ai_chat_session` (
  `session_id` bigint NOT NULL AUTO_INCREMENT COMMENT '会话ID（主键）',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `session_title` varchar(200) DEFAULT NULL COMMENT '会话标题（根据首条消息自动生成，可自定义修改）',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
  `create_by` varchar(64) DEFAULT NULL COMMENT '创建者',
  `update_by` varchar(64) DEFAULT NULL COMMENT '更新者',
  `is_deleted` tinyint DEFAULT '0' COMMENT '是否删除（0否 1是）',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`session_id`),
  KEY `idx_user_id` (`user_id`) COMMENT '用户ID索引',
  KEY `idx_update_time` (`update_time`) COMMENT '更新时间索引，用于排序',
  KEY `idx_create_time` (`create_time`) COMMENT '创建时间索引'
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI聊天会话表';

-- ----------------------------
-- 表2：AI聊天消息表
-- 用途：存储会话中的每条消息（包括用户消息和AI回复）
-- ----------------------------
DROP TABLE IF EXISTS `ai_chat_message`;
CREATE TABLE `ai_chat_message` (
  `message_id` bigint NOT NULL AUTO_INCREMENT COMMENT '消息ID（主键）',
  `session_id` bigint NOT NULL COMMENT '会话ID（外键，关联ai_chat_session表）',
  `message_type` varchar(20) NOT NULL COMMENT '消息类型（user-用户消息, ai-AI回复）',
  `message_content` text NOT NULL COMMENT '消息内容',
  `recommendations_json` text COMMENT '推荐项目JSON数据（仅AI消息有此字段，存储推荐的项目列表）',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` varchar(64) DEFAULT NULL COMMENT '创建者',
  `is_deleted` tinyint DEFAULT '0' COMMENT '是否删除（0否 1是）',
  PRIMARY KEY (`message_id`),
  KEY `idx_session_id` (`session_id`) COMMENT '会话ID索引，用于查询某个会话的所有消息',
  KEY `idx_create_time` (`create_time`) COMMENT '创建时间索引，用于排序',
  CONSTRAINT `fk_session_id` FOREIGN KEY (`session_id`) REFERENCES `ai_chat_session` (`session_id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI聊天消息表';

-- ----------------------------
-- 初始化数据（可选）
-- 说明：如果需要测试，可以取消以下注释
-- ----------------------------
-- INSERT INTO `ai_chat_session` (`session_id`, `user_id`, `session_title`, `create_by`, `remark`) 
-- VALUES (1, 1, '示例会话：Java项目推荐', 'admin', '这是一个示例会话');

-- INSERT INTO `ai_chat_message` (`message_id`, `session_id`, `message_type`, `message_content`, `create_by`) 
-- VALUES 
-- (1, 1, 'user', '我喜欢Java编程，推荐一些项目', 'admin'),
-- (2, 1, 'ai', '根据您对Java编程的兴趣，我为您推荐以下项目...', 'admin');

-- ----------------------------
-- 索引优化说明
-- ----------------------------
-- 1. idx_user_id: 用于快速查询某个用户的所有会话
-- 2. idx_update_time: 用于按最后更新时间倒序排列会话列表
-- 3. idx_session_id: 用于快速查询某个会话的所有消息
-- 4. idx_create_time: 用于按时间顺序显示消息

-- ----------------------------
-- 性能优化建议
-- ----------------------------
-- 1. 定期清理已删除的数据（is_deleted=1）
-- 2. 对于消息量特别大的会话，可以考虑分表存储
-- 3. recommendations_json字段建议使用TEXT类型，如果数据量很大可升级为MEDIUMTEXT
-- 4. 建议配置定期备份策略

-- ----------------------------
-- 使用示例
-- ----------------------------
-- 查询某用户的所有会话（按更新时间倒序）：
-- SELECT * FROM ai_chat_session WHERE user_id = 1 AND is_deleted = 0 ORDER BY update_time DESC;

-- 查询某会话的所有消息（按创建时间正序）：
-- SELECT * FROM ai_chat_message WHERE session_id = 1 AND is_deleted = 0 ORDER BY create_time ASC;

-- 删除会话（软删除）：
-- UPDATE ai_chat_session SET is_deleted = 1 WHERE session_id = 1;

-- 删除会话的所有消息（软删除）：
-- UPDATE ai_chat_message SET is_deleted = 1 WHERE session_id = 1;

-- ----------------------------
-- 注意事项
-- ----------------------------
-- 1. 建表前请确保数据库字符集为utf8mb4，支持emoji等特殊字符
-- 2. recommendations_json字段存储JSON格式的项目推荐数据，前端需要解析
-- 3. 外键约束确保数据一致性，删除会话时会级联删除相关消息
-- 4. 软删除机制可以方便数据恢复和审计
-- 5. 建议在生产环境使用前进行充分测试

-- =============================================
-- 脚本执行完毕
-- =============================================

