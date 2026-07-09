package io.github.limuqy.easyweb.poi.word.support;

import com.deepoove.poi.data.Attachments;
import com.deepoove.poi.data.Documents;
import com.deepoove.poi.data.Paragraphs;
import com.deepoove.poi.data.PictureType;
import com.deepoove.poi.data.Pictures;
import io.github.limuqy.easyweb.core.exception.BusinessException;
import io.github.limuqy.easyweb.core.util.BeanUtil;
import io.github.limuqy.easyweb.core.util.ObjectUtil;
import io.github.limuqy.easyweb.core.util.StringUtil;
import io.github.limuqy.easyweb.poi.word.config.WordFillOptions;
import io.github.limuqy.easyweb.poi.word.config.WordResourceResolver;
import io.github.limuqy.easyweb.poi.word.model.WordAttachmentSpec;
import io.github.limuqy.easyweb.poi.word.model.WordImageSpec;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.time.temporal.Temporal;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Word 填充数据转换器，将业务 Map 递归转换为 poi-tl 渲染数据。
 */
public final class WordFillConverter {

    private WordFillConverter() {
    }

    /**
     * 转换填充数据。
     *
     * @param source  原始数据
     * @param options 填充配置
     * @return poi-tl 渲染数据
     */
    public static Map<String, Object> convert(Map<String, Object> source, WordFillOptions options) {
        ObjectUtil.isEmpty(source, "填充数据不能为空！");
        ObjectUtil.isEmpty(options, "填充配置不能为空！");
        Map<String, Object> target = new LinkedHashMap<>(source.size());
        for (Map.Entry<String, Object> entry : source.entrySet()) {
            target.put(entry.getKey(), convertValue(entry.getValue(), options));
        }
        return target;
    }

    private static Object convertValue(Object value, WordFillOptions options) {
        if (value == null) {
            return null;
        }
        if (value instanceof WordImageSpec) {
            return convertImage((WordImageSpec) value, options);
        }
        if (value instanceof WordAttachmentSpec) {
            return convertAttachment((WordAttachmentSpec) value, options);
        }
        if (value instanceof String) {
            return convertString((String) value);
        }
        if (value instanceof Map) {
            return convertMap((Map<?, ?>) value, options);
        }
        if (value instanceof List) {
            return convertList((List<?>) value, options);
        }
        if (isSimpleType(value)) {
            return value;
        }
        return convertMap(BeanUtil.beanToMap(value), options);
    }

    private static Object convertString(String value) {
        if (isNestedDocumentPlaceholder(value)) {
            return Documents.of().addParagraph(Paragraphs.of(value).create()).create();
        }
        return value;
    }

    private static Map<String, Object> convertMap(Map<?, ?> source, WordFillOptions options) {
        Map<String, Object> target = new LinkedHashMap<>(source.size());
        for (Map.Entry<?, ?> entry : source.entrySet()) {
            target.put(String.valueOf(entry.getKey()), convertValue(entry.getValue(), options));
        }
        return target;
    }

    private static List<Object> convertList(List<?> source, WordFillOptions options) {
        return source.stream().map(item -> convertValue(item, options)).collect(Collectors.toList());
    }

    private static Object convertImage(WordImageSpec spec, WordFillOptions options) {
        InputStream inputStream = null;
        boolean closeStream = false;
        try {
            StreamHolder holder = openStream(spec.getStream(), spec.getBytes(), spec.getResourceKey(), options);
            inputStream = holder.stream;
            closeStream = holder.closeAfterUse;
            return Pictures.ofStream(inputStream, PictureType.suggestFileType(spec.getFileName()))
                    .size(spec.getWidth(), spec.getHeight())
                    .altMeta(spec.getFileName())
                    .create();
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException(e, "图片转换失败：%s", e.getMessage());
        } finally {
            closeQuietly(inputStream, closeStream);
        }
    }

    private static Map<String, Object> convertAttachment(WordAttachmentSpec spec, WordFillOptions options) {
        InputStream inputStream = null;
        boolean closeStream = false;
        try {
            StreamHolder holder = openStream(spec.getStream(), spec.getBytes(), spec.getResourceKey(), options);
            inputStream = holder.stream;
            closeStream = holder.closeAfterUse;
            Map<String, Object> result = new HashMap<>(spec.getMeta());
            result.put("attach", Attachments.ofStream(inputStream, spec.getAttachmentType()).create());
            return result;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException(e, "附件转换失败：%s", e.getMessage());
        } finally {
            closeQuietly(inputStream, closeStream);
        }
    }

    private static StreamHolder openStream(InputStream stream, byte[] bytes, String resourceKey,
                                           WordFillOptions options) {
        if (stream != null) {
            return new StreamHolder(stream, false);
        }
        if (bytes != null) {
            return new StreamHolder(new ByteArrayInputStream(bytes), true);
        }
        if (StringUtil.isNotBlank(resourceKey)) {
            WordResourceResolver resolver = options.getResourceResolver();
            if (ObjectUtil.isEmpty(resolver)) {
                throw new BusinessException("未配置资源解析器，无法解析资源：%s", resourceKey);
            }
            InputStream resolved = resolver.resolve(resourceKey);
            if (ObjectUtil.isEmpty(resolved)) {
                throw new BusinessException("资源解析结果为空：%s", resourceKey);
            }
            return new StreamHolder(resolved, true);
        }
        throw new BusinessException("图片或附件缺少有效的数据来源！");
    }

    private static void closeQuietly(InputStream stream, boolean close) {
        if (!close || stream == null) {
            return;
        }
        try {
            stream.close();
        } catch (Exception ignored) {
            // 忽略关闭异常
        }
    }

    private static final class StreamHolder {
        private final InputStream stream;
        private final boolean closeAfterUse;

        private StreamHolder(InputStream stream, boolean closeAfterUse) {
            this.stream = stream;
            this.closeAfterUse = closeAfterUse;
        }
    }

    private static boolean isNestedDocumentPlaceholder(String value) {
        return value.startsWith("{{") && value.endsWith("}}");
    }

    private static boolean isSimpleType(Object value) {
        if (value instanceof CharSequence || value instanceof Number || value instanceof Boolean) {
            return true;
        }
        if (value instanceof Date || value instanceof Temporal) {
            return true;
        }
        Class<?> clazz = value.getClass();
        return clazz.isPrimitive() || clazz.isEnum() || value instanceof Class || value instanceof Collection;
    }
}
