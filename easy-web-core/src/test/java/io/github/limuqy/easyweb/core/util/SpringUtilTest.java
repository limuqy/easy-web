package io.github.limuqy.easyweb.core.util;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.context.ApplicationContext;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link SpringUtil}.
 */
class SpringUtilTest {

    private MockedStatic<cn.hutool.extra.spring.SpringUtil> mockedHutool;

    @BeforeEach
    void setUp() {
        mockedHutool = mockStatic(cn.hutool.extra.spring.SpringUtil.class);
    }

    @AfterEach
    void tearDown() {
        if (mockedHutool != null) {
            mockedHutool.close();
        }
    }

    @Test
    void getBean_byType_returnsBean() {
        Object expected = new Object();
        mockedHutool.when(() -> cn.hutool.extra.spring.SpringUtil.getBean(Object.class))
                .thenReturn(expected);

        Object result = SpringUtil.getBean(Object.class);
        assertThat(result).isSameAs(expected);
    }

    @Test
    void getBean_byType_notFound_returnsNull() {
        mockedHutool.when(() -> cn.hutool.extra.spring.SpringUtil.getBean(String.class))
                .thenReturn(null);

        Object result = SpringUtil.getBean(String.class);
        assertThat(result).isNull();
    }

    @Test
    void getBean_byNameAndType_returnsBean() {
        String expected = "testBean";
        mockedHutool.when(() -> cn.hutool.extra.spring.SpringUtil.getBean("myBean", String.class))
                .thenReturn(expected);

        String result = SpringUtil.getBean("myBean", String.class);
        assertThat(result).isEqualTo(expected);
    }

    @Test
    void getProperty_existingKey_returnsValue() {
        mockedHutool.when(() -> cn.hutool.extra.spring.SpringUtil.getProperty("app.name"))
                .thenReturn("easy-web");

        String result = SpringUtil.getProperty("app.name");
        assertThat(result).isEqualTo("easy-web");
    }

    @Test
    void getApplicationContext_returnsContext() {
        ApplicationContext ctx = mock(ApplicationContext.class);
        mockedHutool.when(cn.hutool.extra.spring.SpringUtil::getApplicationContext)
                .thenReturn(ctx);

        ApplicationContext result = SpringUtil.getApplicationContext();
        assertThat(result).isSameAs(ctx);
    }
}
