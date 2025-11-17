package org.dromara.hit.ai.domain.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serializable;

/**
 * AI聊天消息DTO
 *
 * @author HIT
 * @date 2025-01-27
 */
@Data
public class ChatMessageDto implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 用户消息内容
     */
    @NotBlank(message = "消息内容不能为空")
    private String message;

    /**
     * 用户ID（可选，如果不传则从登录信息获取）
     */
    private Long userId;

    /**
     * 会话ID（可选，如果不传则创建新会话）
     */
    private Long sessionId;

    /**
     * 是否只推荐公开项目（默认false）
     */
    private Boolean onlyPublic = false;
}

