package io.github.limuqy.easyweb.core.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class HighlightUtil {

    public static final String LEFT_TAG = "<font style='color:red;'>";
    public static final String RIGHT_TAG = "</font>";

    public static String getHighlightText(String keywordText, String str) {
        if (StringUtil.fullWidthToHalfWidth(keywordText).equals(StringUtil.fullWidthToHalfWidth(str))) {
            return LEFT_TAG + str + RIGHT_TAG;
        }
        return highlightText(str, getParticiple(keywordText));
    }

    private static List<String> getParticiple(String keywordText) {
        List<String> list = new ArrayList<>();
        list.addAll(Arrays.asList(keywordText.split("")));
        list.addAll(list.stream().map(StringUtil::fullWidthToHalfWidth).collect(Collectors.toList()));
        list.addAll(list.stream().map(StringUtil::halfWidthToFullWidth).collect(Collectors.toList()));
        return list.stream().distinct().collect(Collectors.toList());
    }

    public static String highlightText(String source, List<String> keywords) {
        if (source == null || keywords == null || keywords.isEmpty()) {
            return source;
        }
        List<String> list = Arrays.asList(source.split(""));
        String result = list.stream()
                .map(e -> keywords.contains(e) ? String.format("%s%s%s", LEFT_TAG, e, RIGHT_TAG) : e)
                .collect(Collectors.joining());
        return result.replace(RIGHT_TAG + LEFT_TAG, "");
    }

}