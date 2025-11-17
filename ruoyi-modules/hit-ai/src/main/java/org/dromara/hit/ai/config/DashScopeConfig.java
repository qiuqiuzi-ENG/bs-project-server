package org.dromara.hit.ai.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 阿里云通义千问配置类
 *
 * @author HIT
 * @date 2025-01-27
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "dashscope")
public class DashScopeConfig {

    /**
     * API密钥
     */
    private String apiKey;

    /**
     * 模型配置
     */
    private ModelConfig model = new ModelConfig();

    /**
     * 代理配置
     */
    private ProxyConfig proxy = new ProxyConfig();

    @Data
    public static class ModelConfig {
        /**
         * 模型名称
         */
        private String name = "qwen-turbo";

        /**
         * 温度参数
         */
        private Double temperature = 0.7;

        /**
         * 最大token数
         */
        private Integer maxTokens = 2000;

        /**
         * Top-p采样
         */
        private Double topP = 0.9;

        /**
         * 是否启用搜索增强
         */
        private Boolean enableSearch = false;
    }

    @Data
    public static class ProxyConfig {
        /**
         * 是否启用代理
         */
        private Boolean enabled = false;

        /**
         * 代理主机
         */
        private String host = "127.0.0.1";

        /**
         * 代理端口
         */
        private Integer port = 7890;

        /**
         * 代理类型：HTTP, SOCKS
         */
        private String type = "HTTP";
    }
}

