package io.github.limuqy.easyweb.mybitis.annotation;

import java.lang.annotation.*;

/**
 * 查询字段白名单 — 声明 entity 外允许作为查询条件的额外字段。
 * 值使用 camelCase 命名（转下划线前的字段名），与前后端字段名保持一致。
 */
@Repeatable(QueryField.QueryFields.class)
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface QueryField {

    /** camelCase 字段名 */
    String value();

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    @interface QueryFields {
        QueryField[] value();
    }
}
