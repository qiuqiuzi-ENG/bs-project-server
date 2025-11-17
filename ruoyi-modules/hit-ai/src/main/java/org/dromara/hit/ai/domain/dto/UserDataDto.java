package org.dromara.hit.ai.domain.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 用户数据DTO（用于收集用户信息）
 *
 * @author HIT
 * @date 2025-01-27
 */
@Data
public class UserDataDto implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    // ===== 基础信息 =====
    private Long userId;
    private String name;
    private String gender;
    private String phone;
    private String email;
    private String school;
    private String major;
    private String grade;
    private String studentId;
    
    /**
     * 用户头像URL
     */
    private String avatar;
    
    /**
     * 年龄
     */
    private Integer age;
    
    /**
     * 出生日期
     */
    private String birthday;
    
    /**
     * 学历（本科、硕士、博士等）
     */
    private String education;
    
    /**
     * GPA
     */
    private String gpa;

    // ===== 技能数据 =====
    /**
     * 用户技能列表（包含技能标签信息）
     */
    private List<UserSkillDto> skills;

    // ===== 项目数据 =====
    /**
     * 用户参与的项目列表
     */
    private List<ProjectDataDto> projects;

    // ===== 作品集/获奖 =====
    /**
     * 用户作品集/获奖信息
     */
    private List<PortfolioDto> portfolios;
    
    // ===== 附加信息 =====
    /**
     * 附加信息（自我评价、兴趣爱好等）
     */
    private String additionalInfo;
}



