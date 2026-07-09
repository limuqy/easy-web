package io.github.limuqy.easyweb.poi.word.model;

import io.github.limuqy.easyweb.core.util.ObjectUtil;
import io.github.limuqy.easyweb.poi.word.config.WordResourceResolver;
import lombok.Getter;

import java.io.InputStream;

/**
 * Word 模板图片填充规格。
 */
@Getter
public class WordImageSpec {

    private static final int DEFAULT_SIZE = 100;

    private final String fileName;
    private final String resourceKey;
    private final InputStream stream;
    private final byte[] bytes;
    private final int width;
    private final int height;

    private WordImageSpec(String fileName, String resourceKey, InputStream stream, byte[] bytes, int width, int height) {
        this.fileName = fileName;
        this.resourceKey = resourceKey;
        this.stream = stream;
        this.bytes = bytes;
        this.width = width;
        this.height = height;
    }

    /**
     * 使用输入流创建图片规格。
     */
    public static WordImageSpec of(InputStream stream, String fileName, int width, int height) {
        ObjectUtil.isEmpty(stream, "图片输入流不能为空！");
        ObjectUtil.isEmpty(fileName, "图片文件名不能为空！");
        return new WordImageSpec(fileName, null, stream, null, width, height);
    }

    /**
     * 使用输入流创建图片规格，默认宽高 100。
     */
    public static WordImageSpec of(InputStream stream, String fileName) {
        return of(stream, fileName, DEFAULT_SIZE, DEFAULT_SIZE);
    }

    /**
     * 使用字节数组创建图片规格。
     */
    public static WordImageSpec ofBytes(byte[] bytes, String fileName, int width, int height) {
        ObjectUtil.isEmpty(bytes, "图片字节数组不能为空！");
        ObjectUtil.isEmpty(fileName, "图片文件名不能为空！");
        return new WordImageSpec(fileName, null, null, bytes, width, height);
    }

    /**
     * 使用资源标识创建图片规格，需配合 {@link WordResourceResolver} 解析流。
     */
    public static WordImageSpec ofResource(String resourceKey, String fileName, int width, int height) {
        ObjectUtil.isEmpty(resourceKey, "图片资源标识不能为空！");
        ObjectUtil.isEmpty(fileName, "图片文件名不能为空！");
        return new WordImageSpec(fileName, resourceKey, null, null, width, height);
    }

    /**
     * 使用资源标识创建图片规格，默认宽高 100。
     */
    public static WordImageSpec ofResource(String resourceKey, String fileName) {
        return ofResource(resourceKey, fileName, DEFAULT_SIZE, DEFAULT_SIZE);
    }

    public boolean hasResourceKey() {
        return resourceKey != null;
    }
}
