package io.github.limuqy.easyweb.core.util;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

/**
 * Tests for {@link StringUtil}.
 */
class StringUtilTest {

    // ==============================
    // camelConvert
    // ==============================

    @Test
    void camelConvert_camelToUnderline_returnsUnderline() {
        // 不含下划线时驼峰转下划线
        assertThat(StringUtil.camelConvert("userName")).isEqualTo("user_name");
        assertThat(StringUtil.camelConvert("userNameInfo")).isEqualTo("user_name_info");
    }

    @Test
    void camelConvert_alreadyUnderscore_returnsUnchanged() {
        // 已包含下划线则原样返回
        assertThat(StringUtil.camelConvert("user_name")).isEqualTo("user_name");
        assertThat(StringUtil.camelConvert("user_name_info")).isEqualTo("user_name_info");
    }

    @Test
    void camelConvert_null_returnsNull() {
        assertThat(StringUtil.camelConvert(null)).isNull();
    }

    @Test
    void camelConvert_empty_returnsEmpty() {
        assertThat(StringUtil.camelConvert("")).isEmpty();
    }

    // ==============================
    // toCamelCase
    // ==============================

    @Test
    void toCamelCase_underscore_returnsCamel() {
        assertThat(StringUtil.toCamelCase("user_name")).isEqualTo("userName");
        assertThat(StringUtil.toCamelCase("user_name_info")).isEqualTo("userNameInfo");
    }

    @Test
    void toCamelCase_noUnderscore_returnsUnchanged() {
        assertThat(StringUtil.toCamelCase("username")).isEqualTo("username");
    }

    // ==============================
    // fullWidthToHalfWidth / halfWidthToFullWidth
    // ==============================

    @Test
    void fullWidthToHalfWidth_fullWidth_returnsHalfWidth() {
        assertThat(StringUtil.fullWidthToHalfWidth("ＡＢＣ１２３")).isEqualTo("ABC123");
    }

    @Test
    void fullWidthToHalfWidth_null_returnsNull() {
        assertThat(StringUtil.fullWidthToHalfWidth(null)).isNull();
    }

    @Test
    void fullWidthToHalfWidth_empty_returnsEmpty() {
        assertThat(StringUtil.fullWidthToHalfWidth("")).isEmpty();
    }

    @Test
    void halfWidthToFullWidth_halfWidth_returnsFullWidth() {
        assertThat(StringUtil.halfWidthToFullWidth("ABC123")).isEqualTo("ＡＢＣ１２３");
    }

    @Test
    void halfWidthToFullWidth_null_returnsNull() {
        assertThat(StringUtil.halfWidthToFullWidth(null)).isNull();
    }

    // ==============================
    // containsChinese
    // ==============================

    @Test
    void containsChinese_onlyChinese_returnsTrue() {
        assertThat(StringUtil.containsChinese("你好")).isTrue();
    }

    @Test
    void containsChinese_mixed_returnsTrue() {
        assertThat(StringUtil.containsChinese("hello你好world")).isTrue();
    }

    @Test
    void containsChinese_noChinese_returnsFalse() {
        assertThat(StringUtil.containsChinese("hello world")).isFalse();
    }

    @Test
    void containsChinese_empty_returnsFalse() {
        assertThat(StringUtil.containsChinese("")).isFalse();
    }

    // ==============================
    // getFirstUpperCaseString / getFirstLowerCaseString
    // ==============================

    @Test
    void getFirstUpperCaseString_lowercase_returnsUppercase() {
        assertThat(StringUtil.getFirstUpperCaseString("hello")).isEqualTo("Hello");
    }

    @Test
    void getFirstUpperCaseString_alreadyUppercase_returnsUnchanged() {
        assertThat(StringUtil.getFirstUpperCaseString("Hello")).isEqualTo("Hello");
    }

    @Test
    void getFirstUpperCaseString_empty_returnsEmpty() {
        assertThat(StringUtil.getFirstUpperCaseString("")).isEmpty();
    }

    @Test
    void getFirstLowerCaseString_uppercase_returnsLowercase() {
        assertThat(StringUtil.getFirstLowerCaseString("Hello")).isEqualTo("hello");
    }

    @Test
    void getFirstLowerCaseString_alreadyLowercase_returnsUnchanged() {
        assertThat(StringUtil.getFirstLowerCaseString("hello")).isEqualTo("hello");
    }

    // ==============================
    // isStartWithEn
    // ==============================

    @Test
    void isStartWithEn_englishStart_returnsTrue() {
        assertThat(StringUtil.isStartWithEn("hello123")).isTrue();
    }

    @Test
    void isStartWithEn_chineseStart_returnsFalse() {
        assertThat(StringUtil.isStartWithEn("你好abc")).isFalse();
    }

    @Test
    void isStartWithEn_blank_returnsFalse() {
        assertThat(StringUtil.isStartWithEn("")).isFalse();
        assertThat(StringUtil.isStartWithEn(" ")).isFalse();
    }

    // ==============================
    // checkCodeFormat / checkSortFormat
    // ==============================

    @Test
    void checkCodeFormat_valid_returnsTrue() {
        assertThat(StringUtil.checkCodeFormat("ABC123")).isTrue();
        assertThat(StringUtil.checkCodeFormat("test_code")).isTrue();
    }

    @Test
    void checkCodeFormat_blank_returnsFalse() {
        assertThat(StringUtil.checkCodeFormat("")).isFalse();
        assertThat(StringUtil.checkCodeFormat(null)).isFalse();
    }

    @Test
    void checkSortFormat_valid_returnsTrue() {
        assertThat(StringUtil.checkSortFormat("123")).isTrue();
        assertThat(StringUtil.checkSortFormat("999")).isTrue();
    }

    @Test
    void checkSortFormat_zeroStart_returnsFalse() {
        assertThat(StringUtil.checkSortFormat("0123")).isFalse();
    }

    @Test
    void checkSortFormat_blank_returnsFalse() {
        assertThat(StringUtil.checkSortFormat("")).isFalse();
    }

    // ==============================
    // trimFullString
    // ==============================

    @Test
    void trimFullString_multipleSpaces_singleSpace() {
        assertThat(StringUtil.trimFullString("hello  world")).isEqualTo("hello world");
        assertThat(StringUtil.trimFullString("hello\nworld")).isEqualTo("hello world");
        assertThat(StringUtil.trimFullString("hello\t\r\nworld")).isEqualTo("hello world");
    }

    @Test
    void trimFullString_empty_returnsNull() {
        assertThat(StringUtil.trimFullString("")).isNull();
    }

    @Test
    void trimFullString_trimWhitespace() {
        assertThat(StringUtil.trimFullString("  hello world  ")).isEqualTo("hello world");
    }

    // ==============================
    // valueOf
    // ==============================

    @Test
    void valueOf_nonNull_returnsToString() {
        assertThat(StringUtil.valueOf(123)).isEqualTo("123");
        assertThat(StringUtil.valueOf("abc")).isEqualTo("abc");
    }

    @Test
    void valueOf_null_returnsEmpty() {
        // cast to Object to resolve overload ambiguity with char[]
        assertThat(StringUtil.valueOf((Object) null)).isEmpty();
    }

    @Test
    void valueOf_withDefault_nullReturnsDefault() {
        assertThat(StringUtil.valueOf(null, "default")).isEqualTo("default");
    }

    // ==============================
    // isGeneral / isNotGeneral
    // ==============================

    @Test
    void isGeneral_alphanumeric_returnsTrue() {
        assertThat(StringUtil.isGeneral("abc123")).isTrue();
    }

    @Test
    void isGeneral_withSpecialChar_returnsFalse() {
        assertThat(StringUtil.isGeneral("abc-123")).isFalse();
    }

    @Test
    void isNotGeneral_negatesResult() {
        assertThat(StringUtil.isNotGeneral("abc-123")).isTrue();
        assertThat(StringUtil.isNotGeneral("abc123")).isFalse();
    }

    // ==============================
    // toFullWidth
    // ==============================

    @Test
    void toFullWidth_specialChars_converts() {
        String result = StringUtil.toFullWidth("a/b:c");
        assertThat(result).contains("／").contains("：");
    }

    @Test
    void toFullWidth_empty_returnsEmpty() {
        assertThat(StringUtil.toFullWidth("")).isEmpty();
    }

    // ==============================
    // getNotEmpty
    // ==============================

    @Test
    void getNotEmpty_firstNonBlank_returnsFirst() {
        assertThat(StringUtil.getNotEmpty("a", "b")).isEqualTo("a");
    }

    @Test
    void getNotEmpty_firstBlank_returnsSecond() {
        assertThat(StringUtil.getNotEmpty(null, "b")).isEqualTo("b");
    }

    @Test
    void getNotEmpty_allBlank_returnsNull() {
        assertThat(StringUtil.getNotEmpty(null, null)).isNull();
    }

    // ==============================
    // isStartWith / isNotStartWith
    // ==============================

    @Test
    void isNotStartWith_negatesIsStartWithEn() {
        assertThat(StringUtil.isNotStartWith("english")).isFalse();
        assertThat(StringUtil.isNotStartWith("你好")).isTrue();
    }
}
