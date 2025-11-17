package org.dromara.system.controller.monitor;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.web.core.BaseController;
import org.dromara.system.domain.vo.WebsiteAnalyticsVo;
import org.dromara.system.service.ISysWebsiteAnalyticsService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 网站数据分析控制器
 *
 * @author HIT
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("/monitor/websiteAnalytics")
public class SysWebsiteAnalyticsController extends BaseController {

    private final ISysWebsiteAnalyticsService websiteAnalyticsService;

    /**
     * 获取网站分析概览数据
     */
    @SaCheckPermission("monitor:websiteAnalytics:query")
    @GetMapping("/overview")
    public R<WebsiteAnalyticsVo> getOverview() {
        WebsiteAnalyticsVo overview = websiteAnalyticsService.getWebsiteOverview();
        return R.ok(overview);
    }

    /**
     * 获取用户注册趋势数据
     */
    @SaCheckPermission("monitor:websiteAnalytics:userStats")
    @GetMapping("/userTrends")
    public R<Map<String, Object>> getUserTrends(@RequestParam(defaultValue = "30") Integer days) {
        Map<String, Object> trends = websiteAnalyticsService.getUserRegistrationTrends(days);
        return R.ok(trends);
    }

    /**
     * 获取项目创建趋势数据
     */
    @SaCheckPermission("monitor:websiteAnalytics:projectStats")
    @GetMapping("/projectTrends")
    public R<Map<String, Object>> getProjectTrends(@RequestParam(defaultValue = "30") Integer days) {
        Map<String, Object> trends = websiteAnalyticsService.getProjectCreationTrends(days);
        return R.ok(trends);
    }

    /**
     * 获取项目类型分布数据
     */
    @SaCheckPermission("monitor:websiteAnalytics:projectStats")
    @GetMapping("/projectTypeDistribution")
    public R<List<Map<String, Object>>> getProjectTypeDistribution() {
        List<Map<String, Object>> distribution = websiteAnalyticsService.getProjectTypeDistribution();
        return R.ok(distribution);
    }

    /**
     * 获取今日统计数据
     */
    @SaCheckPermission("monitor:websiteAnalytics:query")
    @GetMapping("/todayStats")
    public R<Map<String, Object>> getTodayStats() {
        Map<String, Object> stats = websiteAnalyticsService.getTodayStats();
        return R.ok(stats);
    }

    /**
     * 获取本周统计数据
     */
    @SaCheckPermission("monitor:websiteAnalytics:query")
    @GetMapping("/weekStats")
    public R<Map<String, Object>> getWeekStats() {
        Map<String, Object> stats = websiteAnalyticsService.getWeekStats();
        return R.ok(stats);
    }
}
