package io.github.limuqy.easyweb.core.config;

import lombok.Getter;
import lombok.Setter;

import java.util.Collections;
import java.util.List;

/**
 * Feign 调用配置
 */
@Getter
@Setter
public class FeignProperties {
    /**
     * 是否启用 Feign Token 透传，默认 true
     */
    private boolean enabled = true;
    /**
     * Token 透传的 URI 白名单（Ant 风格路径匹配，如 /api/**）
     * 默认空列表 = 所有下游服务都透传 Token
     * 配置后仅对匹配的 URI 透传当前用户 Token
     */
    private List<String> tokenPropagationUris = Collections.emptyList();
    /**
     * Token 透传排除的 URI 列表（Ant 风格路径匹配）
     * 在白名单范围内的 URI 若匹配排除列表则不进行透传
     */
    private List<String> tokenPropagationExcludeUris = Collections.emptyList();
}
