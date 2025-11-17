package org.dromara.hit.ai.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * AI聊天消息视图对象 ai_chat_message
 *
 * @author HIT
 * @date 2025-01-27
 */
@Data
public class AiChatMessageVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 消息ID
     */
    private Long messageId;

    /**
     * 会话ID
     */
    private Long sessionId;

    /**
     * 消息类型（user-用户消息, ai-AI回复）
     */
    private String messageType;

    /**
     * 消息内容
     */
    private String messageContent;

    /**
     * 推荐项目JSON数据
     */
    private String recommendationsJson;

    /**
     * 推荐项目列表（从JSON解析后的对象）
     */
    private List<ProjectRecommendationVo> recommendations;

    /**
     * 创建时间
     */
    private Date createTime;
}

