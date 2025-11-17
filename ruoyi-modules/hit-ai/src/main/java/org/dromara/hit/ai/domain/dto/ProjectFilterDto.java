package org.dromara.hit.ai.domain.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 项目筛选条件DTO
 *
 * @author HIT
 * @date 2025-01-27
 */
@Data
public class ProjectFilterDto implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 只包含特定类型的项目
     */
    private List<String> projectTypes;

    /**
     * 只包含特定角色的项目（如：后端、前端、全栈）
     */
    private List<String> memberRoles;

    /**
     * 最多包含多少个项目
     */
    private Integer maxProjects = 5;

    /**
     * 最近N个月的项目
     */
    private Integer recentMonths;
}



