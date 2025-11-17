package org.dromara.hit.ai.domain.vo;

import org.dromara.hit.project.domain.vo.HitProjectVo;
import lombok.Data;

import java.io.Serializable;

/**
 * 项目推荐VO（包含项目信息和推荐理由）
 *
 * @author HIT
 * @date 2025-01-27
 */
@Data
public class ProjectRecommendationVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 项目详细信息
     */
    private HitProjectVo project;

    /**
     * 推荐理由
     */
    private String reason;

    /**
     * 匹配度分数（0-100）
     */
    private Integer matchScore;
}

