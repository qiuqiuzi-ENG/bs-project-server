package org.dromara.common.interfaces.service;

import org.dromara.common.interfaces.vo.AdminStatisticsVo;
import org.dromara.common.interfaces.vo.TrendDataVo;
import org.dromara.common.interfaces.vo.TypeDistributionVo;

import java.util.List;

/**
 * 项目统计服务接口
 *
 * @author HIT-project-team
 */
public interface IProjectStatisticsService {

    /**
     * 获取管理后台统计数据
     */
    AdminStatisticsVo getAdminStatistics();

    /**
     * 获取项目创建趋势数据
     */
    List<TrendDataVo> getProjectTrends(String startDate, String endDate);

    /**
     * 获取项目类型分布数据
     */
    List<TypeDistributionVo> getProjectTypeDistribution();

    /**
     * 获取指定日期的项目创建数量
     */
    Integer getProjectCreationsByDate(String date);

    /**
     * 获取指定日期范围的项目创建数量
     */
    Integer getProjectCreationsByDateRange(String startDate, String endDate);
}
