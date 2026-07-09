package io.github.limuqy.easyweb.core.config;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import io.github.limuqy.easyweb.core.constant.Constant;
import io.github.limuqy.easyweb.core.context.AppContext;
import io.github.limuqy.easyweb.core.util.StringUtil;
import io.github.limuqy.easyweb.core.util.TraceIdUtil;
import io.github.limuqy.easyweb.model.core.UserProfile;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.AntPathMatcher;

import java.util.List;

@Configuration
@ConditionalOnClass(RequestInterceptor.class)
public class FeignConfig implements RequestInterceptor {

    private final FeignProperties feignProperties;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    public FeignConfig(EasyWebProperties easyWebProperties) {
        this.feignProperties = easyWebProperties.getFeign() != null
                ? easyWebProperties.getFeign() : new FeignProperties();
    }

    @Override
    public void apply(RequestTemplate requestTemplate) {
        // 配置禁用时跳过
        if (!feignProperties.isEnabled()) {
            return;
        }
        // 传递 TraceId
        if (StringUtil.isNoneBlank(TraceIdUtil.getTraceId())) {
            requestTemplate.header(TraceIdUtil.TRACE_ID, TraceIdUtil.getTraceId());
        }
        // Token 透传（带 URI 过滤 + null-safety）
        UserProfile profile = AppContext.getUserProfile();
        if (profile != null && profile.getToken() != null
                && !requestTemplate.headers().containsKey(Constant.HEADER_TOKEN)) {
            if (shouldPropagateToken(requestTemplate.url())) {
                requestTemplate.header(Constant.HEADER_TOKEN, profile.getToken());
            }
        }
    }

    private boolean shouldPropagateToken(String uri) {
        List<String> includeUris = feignProperties.getTokenPropagationUris();
        List<String> excludeUris = feignProperties.getTokenPropagationExcludeUris();

        for (String pattern : excludeUris) {
            if (pathMatcher.match(pattern, uri)) {
                return false;
            }
        }

        if (includeUris == null || includeUris.isEmpty()) {
            return true;
        }

        for (String pattern : includeUris) {
            if (pathMatcher.match(pattern, uri)) {
                return true;
            }
        }
        return false;
    }
}
