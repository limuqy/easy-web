package io.github.limuqy.easyweb.mybitis.base;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.assertj.core.api.Assertions.*;

/**
 * Tests for {@link QueryCondition}.
 */
class QueryConditionTest {

    @Test
    void defaultConstructor_orIsFalse() {
        QueryCondition condition = new QueryCondition();
        assertThat(condition.isOr()).isFalse();
    }

    @Test
    void setOr_setsValue() {
        QueryCondition condition = new QueryCondition();
        condition.setOr(true);
        assertThat(condition.isOr()).isTrue();
    }

    @Test
    void setConditions_setsList() {
        QueryCondition condition = new QueryCondition();
        QueryCondition child = new QueryCondition();
        condition.setConditions(Arrays.asList(child));
        assertThat(condition.getConditions()).containsExactly(child);
    }

    @Test
    void isCollection_singleCondition_returnsFalse() {
        QueryCondition condition = new QueryCondition();
        condition.setConditions(Collections.singletonList(new QueryCondition()));
        assertThat(condition.isCollection()).isFalse();
    }

    @Test
    void isCollection_multipleConditions_returnsTrue() {
        QueryCondition condition = new QueryCondition();
        condition.setConditions(Arrays.asList(new QueryCondition(), new QueryCondition()));
        assertThat(condition.isCollection()).isTrue();
    }

    @Test
    void inheritedFields_fromQueryParam() {
        QueryCondition condition = new QueryCondition();
        condition.setName("testName");
        condition.setValue("testValue");
        assertThat(condition.getName()).isEqualTo("testName");
        assertThat(condition.getValue()).isEqualTo("testValue");
    }
}
