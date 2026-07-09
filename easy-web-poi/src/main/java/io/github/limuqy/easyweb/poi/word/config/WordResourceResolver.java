package io.github.limuqy.easyweb.poi.word.config;

import java.io.InputStream;

/**
 * Word 填充资源解析器，按资源标识获取输入流。
 */
@FunctionalInterface
public interface WordResourceResolver {

    /**
     * 解析资源输入流，调用方或框架在使用后负责关闭。
     *
     * @param resourceKey 资源标识
     * @return 资源输入流
     */
    InputStream resolve(String resourceKey);
}
