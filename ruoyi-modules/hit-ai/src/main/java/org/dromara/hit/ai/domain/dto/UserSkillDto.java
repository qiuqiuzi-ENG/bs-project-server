package org.dromara.hit.ai.domain.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 用户技能DTO
 *
 * @author HIT
 * @date 2025-01-27
 */
@Data
public class UserSkillDto implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 技能ID
     */
    private Long tagId;

    /**
     * 技能名称
     */
    private String skillName;

    /**
     * 技能等级(1-5)
     */
    private Integer skillLevel;

    /**
     * 学习时长(月)
     */
    private Integer learningTime;

    /**
     * 相关项目数量
     */
    private Integer projectCount;

    /**
     * 自我评价
     */
    private String selfEvaluation;

    /**
     * 技能分类（从标签表获取）
     */
    private String skillCategory;
}








