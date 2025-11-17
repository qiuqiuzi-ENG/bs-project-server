package org.dromara.system.domain.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 网站分析数据VO
 *
 * @author HIT
 */
@Data
public class WebsiteAnalyticsVo {

    /**
     * 用户统计
     */
    private UserStats userStats;

    /**
     * 项目统计
     */
    private ProjectStats projectStats;

    /**
     * 在线统计
     */
    private OnlineStats onlineStats;

    /**
     * 最后更新时间
     */
    private LocalDateTime lastUpdateTime;

    @Data
    public static class UserStats {
        /**
         * 总注册用户数
         */
        private Long totalUsers;

        /**
         * 今日注册用户数
         */
        private Long todayRegistrations;

        /**
         * 本周注册用户数
         */
        private Long weekRegistrations;

        /**
         * 本月注册用户数
         */
        private Long monthRegistrations;

        /**
         * 较昨日增长率
         */
        private Double dailyGrowthRate;

        /**
         * 较上周增长率
         */
        private Double weeklyGrowthRate;
    }

    @Data
    public static class ProjectStats {
        /**
         * 项目总数
         */
        private Long totalProjects;

        /**
         * 今日创建项目数
         */
        private Long todayProjects;

        /**
         * 本周创建项目数
         */
        private Long weekProjects;

        /**
         * 本月创建项目数
         */
        private Long monthProjects;

        /**
         * 活跃项目数
         */
        private Long activeProjects;

        /**
         * 已完成项目数
         */
        private Long completedProjects;

        /**
         * 较昨日增长率
         */
        private Double dailyGrowthRate;

        /**
         * 较上周增长率
         */
        private Double weeklyGrowthRate;
    }

    @Data
    public static class OnlineStats {
        /**
         * 当前在线用户数
         */
        private Long currentOnlineUsers;

        /**
         * 今日最高在线用户数
         */
        private Long todayMaxOnlineUsers;

        /**
         * 今日平均在线用户数
         */
        private Double todayAvgOnlineUsers;
    }
}
