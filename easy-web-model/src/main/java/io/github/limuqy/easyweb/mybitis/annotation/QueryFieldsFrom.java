package io.github.limuqy.easyweb.mybitis.annotation;

import java.lang.annotation.*;

/**
 * 查询字段白名单 — 批量引入指定类的所有字段到白名单。
 * 适用于关联查询返回额外字段的场景，例如自定义 SQL 中 JOIN 了其他表。
 */
@Repeatable(QueryFieldsFrom.QueryFieldsFromList.class)
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface QueryFieldsFrom {

    /** 指定类，该类所有字段将被加入白名单 */
    Class<?> value();

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    @interface QueryFieldsFromList {
        QueryFieldsFrom[] value();
    }
}
