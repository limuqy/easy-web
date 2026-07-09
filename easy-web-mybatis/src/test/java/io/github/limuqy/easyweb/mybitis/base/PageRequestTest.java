package io.github.limuqy.easyweb.mybitis.base;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

/**
 * Tests for {@link PageRequest}.
 */
class PageRequestTest {

    @Test
    void defaultConstructor_pageOne_limitTen() {
        PageRequest request = new PageRequest();
        assertThat(request.getPage()).isEqualTo(1);
        assertThat(request.getLimit()).isEqualTo(10);
    }

    @Test
    void setPage_setsValue() {
        PageRequest request = new PageRequest();
        request.setPage(3);
        assertThat(request.getPage()).isEqualTo(3);
    }

    @Test
    void setLimit_setsValue() {
        PageRequest request = new PageRequest();
        request.setLimit(50);
        assertThat(request.getLimit()).isEqualTo(50);
    }

    @Test
    void setScrollId_setsValue() {
        PageRequest request = new PageRequest();
        request.setScrollId("scroll-abc");
        assertThat(request.getScrollId()).isEqualTo("scroll-abc");
    }

    @Test
    void getPage_returnsMyBatisPlusPage() {
        PageRequest request = new PageRequest();
        request.setPage(2);
        request.setLimit(20);

        Page<Object> page = request.getPage(Object.class);
        assertThat(page.getCurrent()).isEqualTo(2);
        assertThat(page.getSize()).isEqualTo(20);
    }

    @Test
    void getPage_withClass_returnsPage() {
        PageRequest request = new PageRequest();
        Page<String> page = request.getPage(String.class);
        assertThat(page).isNotNull();
        assertThat(page.getCurrent()).isEqualTo(1);
        assertThat(page.getSize()).isEqualTo(10);
    }
}
