package io.github.limuqy.easyweb.mybitis.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 查询字段白名单配置。
 * 开启 strictFieldCheck 后，PageQueryUtil 会校验查询参数字段是否在 entity 字段
 * 或 @QueryField / @QueryFieldsFrom 注解声明的白名单中。
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "easy-web.query")
public class QueryProperties {

    /**
     * 是否开启严格字段校验。默认 false（宽松模式，仅正则校验）。
     * 开启后不在白名单中的查询字段将抛出 IllegalArgumentException。
     */
    private boolean strictFieldCheck = false;
}
