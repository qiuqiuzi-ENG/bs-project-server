package org.dromara.system.service;

import org.dromara.system.domain.vo.WebsiteAnalyticsVo;

import java.util.List;
import java.util.Map;

/**
 * 网站数据分析服务接口
 *
 * @author HIT
 */
public interface ISysWebsiteAnalyticsService {

    /**
     * 获取网站概览数据
     */
    WebsiteAnalyticsVo getWebsiteOverview();

    /**
     * 获取用户注册趋势数据
     *
     * @param days 天数
     * @return 趋势数据
     */
    Map<String, Object> getUserRegistrationTrends(Integer days);

    /**
     * 获取项目创建趋势数据
     *
     * @param days 天数
     * @return 趋势数据
     */
    Map<String, Object> getProjectCreationTrends(Integer days);

    /**
     * 获取项目类型分布数据
     *
     * @return 分布数据
     */
    List<Map<String, Object>> getProjectTypeDistribution();

    /**
     * 获取今日统计数据
     */
    Map<String, Object> getTodayStats();

    /**
     * 获取本周统计数据
     */
    Map<String, Object> getWeekStats();

    /**
     * 获取当前在线用户数
     */
    Long getCurrentOnlineUserCount();
}
