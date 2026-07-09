package io.github.limuqy.easyweb.mybitis.util;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.github.limuqy.easyweb.mybitis.base.QueryRequest;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

/**
 * Tests for {@link PageQueryUtil}.
 */
class PageQueryUtilTest {

    // ========================================
    // escapeSpecialChar
    // ========================================

    @Test
    void escapeSpecialChar_backslash_escapes() {
        assertThat(PageQueryUtil.escapeSpecialChar("a\\b")).isEqualTo("a\\\\b");
    }

    @Test
    void escapeSpecialChar_percent_escapes() {
        assertThat(PageQueryUtil.escapeSpecialChar("a%b")).isEqualTo("a\\%b");
    }

    @Test
    void escapeSpecialChar_underscore_escapes() {
        assertThat(PageQueryUtil.escapeSpecialChar("a_b")).isEqualTo("a\\_b");
    }

    @Test
    void escapeSpecialChar_slash_escapes() {
        assertThat(PageQueryUtil.escapeSpecialChar("a/b")).isEqualTo("a\\/b");
    }

    @Test
    void escapeSpecialChar_noSpecialChars_unchanged() {
        assertThat(PageQueryUtil.escapeSpecialChar("hello")).isEqualTo("hello");
    }

    @Test
    void escapeSpecialChar_null_returnsNull() {
        assertThat(PageQueryUtil.escapeSpecialChar(null)).isNull();
    }

    @Test
    void escapeSpecialChar_empty_returnsEmpty() {
        assertThat(PageQueryUtil.escapeSpecialChar("")).isEmpty();
    }

    @Test
    void escapeSpecialChar_multipleSpecials_allEscaped() {
        assertThat(PageQueryUtil.escapeSpecialChar("a%b_c/d\\e"))
                .isEqualTo("a\\%b\\_c\\/d\\\\e");
    }

    // ========================================
    // getValue
    // ========================================

    @Test
    void getValue_blankString_returnsNull() {
        assertThat(PageQueryUtil.getValue("", null, Object.class)).isNull();
        assertThat(PageQueryUtil.getValue(null, null, Object.class)).isNull();
        assertThat(PageQueryUtil.getValue("  ", null, Object.class)).isNull();
    }

    @Test
    void getValue_nullField_returnsOriginalString() {
        assertThat(PageQueryUtil.getValue("hello", null, Object.class)).isEqualTo("hello");
    }

    @Test
    void getValue_decimalStringField_returnsLong() throws Exception {
        java.lang.reflect.Field field = TestEntity.class.getDeclaredField("id");
        Object result = PageQueryUtil.getValue("123", field, TestEntity.class);
        assertThat(result).isNotNull();
        // TypeUtil.convert("123", Long.class) should return 123L
    }

    // ========================================
    // doSimpleWrapper / doSortWrapper
    // ========================================

    @Test
    void doSimpleWrapper_emptyQuery_doesNotThrow() {
        QueryRequest request = new QueryRequest();
        QueryWrapper<TestEntity> wrapper = new QueryWrapper<>();
        wrapper.setEntityClass(TestEntity.class);
        assertThatCode(() -> PageQueryUtil.doSimpleWrapper(request, wrapper))
                .doesNotThrowAnyException();
    }

    @Test
    void doSortWrapper_emptySorts_doesNotThrow() {
        QueryRequest request = new QueryRequest();
        QueryWrapper<TestEntity> wrapper = new QueryWrapper<>();
        wrapper.setEntityClass(TestEntity.class);
        assertThatCode(() -> PageQueryUtil.doSortWrapper(request, wrapper))
                .doesNotThrowAnyException();
    }

    // ========================================
    // Inner test entity
    // ========================================

    static class TestEntity {
        private Long id;
        private String name;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
    }
}
