package io.github.limuqy.easyweb.mybitis.base;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

/**
 * Tests for {@link PageResult}.
 */
class PageResultTest {

    @Test
    void build_manualData_setsTableAndTotal() {
        List<String> data = Arrays.asList("a", "b", "c");
        PageResult<String> result = PageResult.build(data, 3);
        assertThat(result.getTable()).containsExactly("a", "b", "c");
        assertThat(result.getTotal()).isEqualTo(3);
    }

    @Test
    void build_manualData_nullTotal_treatsAsZero() {
        List<String> data = Arrays.asList("a", "b");
        PageResult<String> result = PageResult.build(data, null);
        assertThat(result.getTotal()).isEqualTo(0);
        assertThat(result.getTable()).hasSize(2);
    }

    @Test
    void build_fromPage_setsTableAndTotal() {
        Page<String> page = new Page<>(1, 10);
        page.setRecords(Arrays.asList("x", "y"));
        page.setTotal(2);

        PageResult<String> result = PageResult.build(page);
        assertThat(result.getTable()).containsExactly("x", "y");
        assertThat(result.getTotal()).isEqualTo(2);
    }

    @Test
    void build_fromPage_setsScrollIdFromCountId() {
        Page<String> page = new Page<>(1, 10);
        page.setRecords(Collections.<String>emptyList());
        page.setCountId("count-id-123");

        PageResult<String> result = PageResult.build(page);
        assertThat(result.getScrollId()).isEqualTo("count-id-123");
    }

    @Test
    void response_returnsRestResponse() {
        PageResult<String> result = PageResult.build(Arrays.asList("a"), 1);
        RestResponse<PageResult<String>> response = result.response();
        assertThat(response.getCode()).isEqualTo(200);
        assertThat(response.getData()).isSameAs(result);
    }

    @Test
    void emptyTable_totalZero() {
        PageResult<String> result = PageResult.build(Collections.<String>emptyList(), 0);
        assertThat(result.getTable()).isEmpty();
        assertThat(result.getTotal()).isEqualTo(0);
    }
}
