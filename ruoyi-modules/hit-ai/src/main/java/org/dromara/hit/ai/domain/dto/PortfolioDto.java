package org.dromara.hit.ai.domain.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户作品集/获奖DTO
 *
 * @author HIT
 * @date 2025-01-27
 */
@Data
public class PortfolioDto implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 作品ID
     */
    private Long portfolioId;

    /**
     * 作品类型（project/certificate/award/other）
     */
    private String portfolioType;

    /**
     * 作品标题
     */
    private String portfolioTitle;

    /**
     * 作品描述
     */
    private String portfolioDescription;

    /**
     * 获奖等级（如果是获奖类型）
     */
    private String awardLevel;

    /**
     * 完成时间/获奖时间
     */
    private LocalDateTime completionDate;

    /**
     * 技术栈
     */
    private String techStack;
}






