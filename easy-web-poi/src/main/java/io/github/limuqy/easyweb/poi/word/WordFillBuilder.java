package io.github.limuqy.easyweb.poi.word;

import io.github.limuqy.easyweb.poi.word.model.WordAttachmentSpec;
import io.github.limuqy.easyweb.poi.word.model.WordImageSpec;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Word 填充数据构建器，显式构建 {@link Map} 填充数据。
 */
public class WordFillBuilder {

    private final Map<String, Object> data = new LinkedHashMap<>();

    private WordFillBuilder() {
    }

    public static WordFillBuilder create() {
        return new WordFillBuilder();
    }

    /**
     * 放入普通字段。
     */
    public WordFillBuilder put(String key, Object value) {
        if (value != null) {
            data.put(key, value);
        }
        return this;
    }

    /**
     * 放入嵌套对象。
     */
    public WordFillBuilder putNested(String key, Consumer<WordFillBuilder> nestedBuilder) {
        WordFillBuilder nested = create();
        nestedBuilder.accept(nested);
        data.put(key, nested.build());
        return this;
    }

    /**
     * 放入列表数据，用于表格行/列循环。
     */
    public WordFillBuilder putList(String key, List<?> list) {
        if (list != null) {
            data.put(key, list);
        }
        return this;
    }

    /**
     * 放入单张图片。
     */
    public WordFillBuilder putImage(String key, WordImageSpec image) {
        if (image != null) {
            data.put(key, image);
        }
        return this;
    }

    /**
     * 放入图片列表。
     */
    public WordFillBuilder putImageList(String key, List<WordImageSpec> images) {
        if (images != null) {
            data.put(key, images);
        }
        return this;
    }

    /**
     * 放入单个附件。
     */
    public WordFillBuilder putAttachment(String key, WordAttachmentSpec attachment) {
        if (attachment != null) {
            data.put(key, attachment);
        }
        return this;
    }

    /**
     * 放入附件列表。
     */
    public WordFillBuilder putAttachmentList(String key, List<WordAttachmentSpec> attachments) {
        if (attachments != null) {
            data.put(key, attachments);
        }
        return this;
    }

    public Map<String, Object> build() {
        return data;
    }
}
