package org.dromara.hit.ai.domain.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 项目数据DTO
 *
 * @author HIT
 * @date 2025-01-27
 */
@Data
public class ProjectDataDto implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 项目ID
     */
    private Long projectId;

    /**
     * 项目名称
     */
    private String projectName;

    /**
     * 项目描述
     */
    private String projectDescription;

    /**
     * 项目类型
     */
    private String projectType;

    /**
     * 项目分类
     */
    private String projectCategory;

    /**
     * 难度等级
     */
    private Integer difficultyLevel;

    /**
     * 用户在项目中的角色
     */
    private String memberRole;

    /**
     * 加入时间
     */
    private LocalDateTime joinTime;

    /**
     * 项目开始时间
     */
    private LocalDateTime startDate;

    /**
     * 项目结束时间
     */
    private LocalDateTime endDate;

    /**
     * 项目状态
     */
    private String status;
}








