package org.dromara.hit.ai.domain.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * AI项目推荐结果
 *
 * @author HIT
 * @date 2025-01-27
 */
@Data
public class ProjectRecommendation implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 项目ID
     */
    private Long projectId;

    /**
     * 推荐理由
     */
    private String reason;

    /**
     * 匹配度分数（0-100）
     */
    private Integer matchScore;
}

