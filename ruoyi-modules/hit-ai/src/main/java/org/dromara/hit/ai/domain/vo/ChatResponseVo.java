package org.dromara.hit.ai.domain.vo;

import org.dromara.hit.project.domain.vo.HitProjectVo;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * AI聊天响应VO
 *
 * @author HIT
 * @date 2025-01-27
 */
@Data
public class ChatResponseVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 会话ID（新创建或当前会话）
     */
    private Long sessionId;

    /**
     * AI回复内容
     */
    private String aiMessage;

    /**
     * 推荐的项目列表
     */
    private List<ProjectRecommendationVo> recommendations;

    /**
     * 是否成功
     */
    private Boolean success;

    /**
     * 错误信息（如果有）
     */
    private String errorMessage;
}

