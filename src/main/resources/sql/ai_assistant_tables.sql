-- AI助手相关表结构

-- AI聊天会话表
CREATE TABLE IF NOT EXISTS ai_chat_sessions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    session_id VARCHAR(100) NOT NULL UNIQUE COMMENT '会话ID',
    user_id BIGINT COMMENT '用户ID',
    title VARCHAR(200) COMMENT '会话标题',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_active BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否活跃',
    INDEX idx_session_id (session_id),
    INDEX idx_user_id (user_id),
    INDEX idx_created_at (created_at),
    INDEX idx_updated_at (updated_at),
    INDEX idx_is_active (is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI聊天会话表';

-- AI聊天消息表
CREATE TABLE IF NOT EXISTS ai_chat_messages (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    session_id BIGINT NOT NULL COMMENT '会话ID',
    sender_type VARCHAR(10) NOT NULL COMMENT '发送者类型：USER/AI',
    content TEXT NOT NULL COMMENT '消息内容',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    tokens_used INT COMMENT '使用的token数量',
    response_time_ms BIGINT COMMENT '响应时间（毫秒）',
    is_helpful BOOLEAN COMMENT '是否有用',
    user_feedback VARCHAR(500) COMMENT '用户反馈',
    INDEX idx_session_id (session_id),
    INDEX idx_sender_type (sender_type),
    INDEX idx_created_at (created_at),
    INDEX idx_tokens_used (tokens_used),
    INDEX idx_response_time (response_time_ms),
    FOREIGN KEY (session_id) REFERENCES ai_chat_sessions(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI聊天消息表';

-- 插入一些示例数据
INSERT INTO ai_chat_sessions (session_id, user_id, title, created_at, updated_at, is_active) VALUES
('demo_session_1', NULL, 'AI助手演示会话', NOW(), NOW(), TRUE),
('demo_session_2', NULL, '新手指导会话', NOW(), NOW(), TRUE);

INSERT INTO ai_chat_messages (session_id, sender_type, content, created_at, tokens_used, response_time_ms) VALUES
(1, 'USER', '你好，我是新手，想了解小丑牌游戏', NOW(), 15, NULL),
(1, 'AI', '你好！欢迎来到小丑牌世界！作为新手，我建议您：\n\n1. **熟悉基本规则**：小丑牌是一个卡牌游戏，目标是获得最高分数\n2. **学习卡牌效果**：每张卡牌都有独特的效果，理解它们很重要\n3. **尝试不同组合**：不同的卡牌组合会产生意想不到的效果\n4. **观察对手**：学习其他玩家的策略和技巧\n\n有什么具体问题吗？我可以为您详细解答！', NOW(), 120, 1500),
(2, 'USER', '如何提高得分？', NOW(), 8, NULL),
(2, 'AI', '提高得分的关键策略：\n\n1. **卡牌组合**：寻找能相互增强的卡牌组合\n2. **时机把握**：在合适的时机使用强力卡牌\n3. **资源管理**：合理分配和使用游戏资源\n4. **风险控制**：不要贪心，适可而止\n5. **学习经验**：从每次游戏中总结经验教训\n\n您想了解哪个方面的具体技巧？', NOW(), 95, 1200);
