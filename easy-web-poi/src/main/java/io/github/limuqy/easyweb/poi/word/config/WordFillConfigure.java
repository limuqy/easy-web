package io.github.limuqy.easyweb.poi.word.config;

import com.deepoove.poi.config.Configure;
import com.deepoove.poi.plugin.table.LoopColumnTableRenderPolicy;
import com.deepoove.poi.plugin.table.LoopRowTableRenderPolicy;
import com.deepoove.poi.policy.AttachmentRenderPolicy;
import com.deepoove.poi.policy.DocumentRenderPolicy;
import org.ddr.poi.html.HtmlRenderPolicy;

/**
 * Word 模板填充默认 poi-tl 配置。
 */
public final class WordFillConfigure {

    private static volatile Configure defaultConfigure;

    private WordFillConfigure() {
    }

    /**
     * 获取默认 Configure，包含行/列循环表格、附件、HTML、嵌套文档等插件。
     */
    public static Configure defaultConfigure() {
        if (defaultConfigure == null) {
            synchronized (WordFillConfigure.class) {
                if (defaultConfigure == null) {
                    defaultConfigure = Configure.builder()
                            .addPlugin('#', new LoopRowTableRenderPolicy())
                            .addPlugin('|', new LoopColumnTableRenderPolicy())
                            .addPlugin('%', new AttachmentRenderPolicy())
                            .addPlugin('>', new HtmlRenderPolicy())
                            .addPlugin('∞', new DocumentRenderPolicy())
                            .build();
                }
            }
        }
        return defaultConfigure;
    }
}
