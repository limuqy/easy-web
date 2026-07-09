package io.github.limuqy.easyweb.poi.word.model;

import com.deepoove.poi.data.AttachmentType;
import io.github.limuqy.easyweb.core.util.ObjectUtil;
import io.github.limuqy.easyweb.core.util.StringUtil;
import io.github.limuqy.easyweb.poi.word.config.WordResourceResolver;
import lombok.Getter;

import java.io.InputStream;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Word 模板附件填充规格。
 */
@Getter
public class WordAttachmentSpec {

    private final String fileName;
    private final AttachmentType attachmentType;
    private final String resourceKey;
    private final InputStream stream;
    private final byte[] bytes;
    private final Map<String, Object> meta;

    private WordAttachmentSpec(String fileName, AttachmentType attachmentType, String resourceKey,
                               InputStream stream, byte[] bytes, Map<String, Object> meta) {
        this.fileName = fileName;
        this.attachmentType = attachmentType;
        this.resourceKey = resourceKey;
        this.stream = stream;
        this.bytes = bytes;
        this.meta = meta == null ? Collections.emptyMap() : Collections.unmodifiableMap(new HashMap<>(meta));
    }

    /**
     * 使用输入流创建附件规格，附件类型由文件名后缀推断。
     */
    public static WordAttachmentSpec of(InputStream stream, String fileName) {
        return of(stream, fileName, resolveAttachmentType(fileName), null);
    }

    /**
     * 使用输入流创建附件规格。
     */
    public static WordAttachmentSpec of(InputStream stream, String fileName, AttachmentType attachmentType) {
        return of(stream, fileName, attachmentType, null);
    }

    /**
     * 使用输入流创建附件规格，并附加元数据字段。
     */
    public static WordAttachmentSpec of(InputStream stream, String fileName, Map<String, Object> meta) {
        return of(stream, fileName, resolveAttachmentType(fileName), meta);
    }

    /**
     * 使用输入流创建附件规格。
     */
    public static WordAttachmentSpec of(InputStream stream, String fileName, AttachmentType attachmentType,
                                        Map<String, Object> meta) {
        ObjectUtil.isEmpty(stream, "附件输入流不能为空！");
        ObjectUtil.isEmpty(fileName, "附件文件名不能为空！");
        ObjectUtil.isEmpty(attachmentType, "附件类型不能为空！");
        return new WordAttachmentSpec(fileName, attachmentType, null, stream, null, meta);
    }

    /**
     * 使用字节数组创建附件规格。
     */
    public static WordAttachmentSpec ofBytes(byte[] bytes, String fileName) {
        return ofBytes(bytes, fileName, resolveAttachmentType(fileName), null);
    }

    /**
     * 使用字节数组创建附件规格。
     */
    public static WordAttachmentSpec ofBytes(byte[] bytes, String fileName, AttachmentType attachmentType,
                                             Map<String, Object> meta) {
        ObjectUtil.isEmpty(bytes, "附件字节数组不能为空！");
        ObjectUtil.isEmpty(fileName, "附件文件名不能为空！");
        ObjectUtil.isEmpty(attachmentType, "附件类型不能为空！");
        return new WordAttachmentSpec(fileName, attachmentType, null, null, bytes, meta);
    }

    /**
     * 使用资源标识创建附件规格，需配合 {@link WordResourceResolver} 解析流。
     */
    public static WordAttachmentSpec ofResource(String resourceKey, String fileName) {
        return ofResource(resourceKey, fileName, resolveAttachmentType(fileName), null);
    }

    /**
     * 使用资源标识创建附件规格。
     */
    public static WordAttachmentSpec ofResource(String resourceKey, String fileName, AttachmentType attachmentType,
                                                Map<String, Object> meta) {
        ObjectUtil.isEmpty(resourceKey, "附件资源标识不能为空！");
        ObjectUtil.isEmpty(fileName, "附件文件名不能为空！");
        ObjectUtil.isEmpty(attachmentType, "附件类型不能为空！");
        return new WordAttachmentSpec(fileName, attachmentType, resourceKey, null, null, meta);
    }

    public boolean hasResourceKey() {
        return resourceKey != null;
    }

    /**
     * 根据文件名后缀推断附件类型。
     */
    public static AttachmentType resolveAttachmentType(String fileName) {
        ObjectUtil.isEmpty(fileName, "附件文件名不能为空！");
        String ext = StringUtil.substringAfterLast(fileName, ".").toLowerCase();
        switch (ext) {
            case "xls":
            case "xlsx":
                return AttachmentType.XLSX;
            case "doc":
            case "docx":
            default:
                return AttachmentType.DOCX;
        }
    }
}
