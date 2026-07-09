package io.github.limuqy.easyweb.poi.word.support;

import io.github.limuqy.easyweb.core.util.StringUtil;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFHeader;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;

import java.util.List;

/**
 * Word 填充辅助方法。
 */
public final class WordFillSupport {

    private WordFillSupport() {
    }

    /**
     * 将页眉中的占位符替换为文档总页数。
     *
     * @param document    Word 文档
     * @param placeholder 总页数占位符
     */
    public static void replacePageCount(XWPFDocument document, String placeholder) {
        if (document == null || StringUtil.isBlank(placeholder)) {
            return;
        }
        int pages = document.getProperties().getExtendedProperties().getUnderlyingProperties().getPages();
        List<XWPFHeader> headerList = document.getHeaderList();
        for (XWPFHeader header : headerList) {
            replacePlaceholderInParagraphs(header.getParagraphs(), placeholder, String.valueOf(pages));
        }
    }

    private static void replacePlaceholderInParagraphs(List<XWPFParagraph> paragraphs, String placeholder,
                                                       String replacement) {
        for (XWPFParagraph paragraph : paragraphs) {
            for (XWPFRun run : paragraph.getRuns()) {
                String text = run.text();
                if (text != null && text.contains(placeholder)) {
                    run.setText(text.replace(placeholder, replacement), 0);
                }
            }
        }
    }
}
