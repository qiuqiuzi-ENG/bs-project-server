package org.dromara.hit.ai.domain;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * AI聊天消息对象 ai_chat_message
 *
 * @author HIT
 * @date 2025-01-27
 */
@Data
@TableName("ai_chat_message")
public class AiChatMessage implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 消息ID
     */
    @TableId(value = "message_id", type = IdType.AUTO)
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
     * 推荐项目JSON数据（仅AI消息）
     */
    private String recommendationsJson;

    /**
     * 创建者
     */
    @TableField(fill = FieldFill.INSERT)
    private Long createBy;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    /**
     * 是否删除（0否 1是）
     */
    @TableLogic
    private Integer isDeleted;
}

