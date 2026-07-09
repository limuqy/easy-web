package io.github.limuqy.easyweb.core.config;

import lombok.Getter;
import lombok.Setter;

import java.util.Collections;
import java.util.List;

/**
 * CORS 跨域配置
 * 默认不启用跨域，需显式配置 allowed-origins
 */
@Getter
@Setter
public class CorsProperties {
    /**
     * 允许的跨域来源，默认空（不启用跨域）
     * 生产环境请配置具体域名，如 https://example.com
     */
    private List<String> allowedOrigins = Collections.emptyList();
    /**
     * 允许的请求头，默认 *
     */
    private String allowedHeaders = "*";
    /**
     * 是否允许携带凭证（Cookie），默认 false
     */
    private Boolean allowCredentials = false;
    /**
     * 允许的请求方法，默认 *
     */
    private String allowedMethods = "*";
    /**
     * 暴露的响应头，默认 *
     */
    private String exposedHeaders = "*";
    /**
     * 预检请求缓存时间（秒），默认 1800
     */
    private Long maxAge = 1800L;
}
