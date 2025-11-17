package org.dromara.hit.ai.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 聊天历史视图对象（包含会话信息和消息列表）
 *
 * @author HIT
 * @date 2025-01-27
 */
@Data
public class ChatHistoryVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 会话信息
     */
    private AiChatSessionVo session;

    /**
     * 消息列表
     */
    private List<AiChatMessageVo> messages;
}

