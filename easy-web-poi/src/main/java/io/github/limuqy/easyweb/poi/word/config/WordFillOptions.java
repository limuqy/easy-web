package io.github.limuqy.easyweb.poi.word.config;

import com.deepoove.poi.config.Configure;
import io.github.limuqy.easyweb.core.util.StringUtil;
import org.apache.poi.xwpf.usermodel.XWPFDocument;

import java.util.function.Consumer;

/**
 * Word 模板填充可选配置。
 */
public class WordFillOptions {

    /**
     * 默认文档总页数占位符。
     */
    public static final String DEFAULT_PAGE_COUNT_PLACEHOLDER = "${count}";

    private final Configure configure;
    private final WordResourceResolver resourceResolver;
    private final boolean replacePageCount;
    private final String pageCountPlaceholder;
    private final Consumer<XWPFDocument> afterRender;

    private WordFillOptions(Configure configure, WordResourceResolver resourceResolver,
                              boolean replacePageCount, String pageCountPlaceholder,
                              Consumer<XWPFDocument> afterRender) {
        this.configure = configure;
        this.resourceResolver = resourceResolver;
        this.replacePageCount = replacePageCount;
        this.pageCountPlaceholder = pageCountPlaceholder;
        this.afterRender = afterRender;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static WordFillOptions defaults() {
        return builder().build();
    }

    public Configure getConfigure() {
        return configure;
    }

    public WordResourceResolver getResourceResolver() {
        return resourceResolver;
    }

    public boolean isReplacePageCount() {
        return replacePageCount;
    }

    /**
     * 文档总页数占位符，渲染后替换为实际页数。
     */
    public String getPageCountPlaceholder() {
        return pageCountPlaceholder;
    }

    public Consumer<XWPFDocument> getAfterRender() {
        return afterRender;
    }

    public static class Builder {

        private Configure configure;
        private WordResourceResolver resourceResolver;
        private boolean replacePageCount = true;
        private String pageCountPlaceholder = DEFAULT_PAGE_COUNT_PLACEHOLDER;
        private Consumer<XWPFDocument> afterRender;

        public Builder configure(Configure configure) {
            this.configure = configure;
            return this;
        }

        public Builder resourceResolver(WordResourceResolver resourceResolver) {
            this.resourceResolver = resourceResolver;
            return this;
        }

        public Builder replacePageCount(boolean replacePageCount) {
            this.replacePageCount = replacePageCount;
            return this;
        }

        /**
         * 设置文档总页数占位符，模板页眉中使用该文本，渲染后替换为实际页数。
         *
         * @param pageCountPlaceholder 占位符，如 {@code ${count}}、{@code ${总页数}}
         */
        public Builder pageCountPlaceholder(String pageCountPlaceholder) {
            this.pageCountPlaceholder = pageCountPlaceholder;
            return this;
        }

        public Builder afterRender(Consumer<XWPFDocument> afterRender) {
            this.afterRender = afterRender;
            return this;
        }

        public WordFillOptions build() {
            Configure effectiveConfigure = configure != null ? configure : WordFillConfigure.defaultConfigure();
            String effectivePlaceholder = StringUtil.isBlank(pageCountPlaceholder)
                    ? DEFAULT_PAGE_COUNT_PLACEHOLDER
                    : pageCountPlaceholder;
            return new WordFillOptions(effectiveConfigure, resourceResolver, replacePageCount,
                    effectivePlaceholder, afterRender);
        }
    }
}
