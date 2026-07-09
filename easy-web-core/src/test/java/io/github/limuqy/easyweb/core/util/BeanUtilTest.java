package io.github.limuqy.easyweb.core.util;

import io.github.limuqy.easyweb.core.exception.BusinessException;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.assertj.core.api.Assertions.*;

/**
 * Tests for {@link BeanUtil}.
 */
class BeanUtilTest {

    // ========================================
    // Inner POJOs for testing
    // ========================================

    @Data
    static class TestParentBean {
        private Long id;
        private String name;
    }

    @Data
    static class TestChildBean extends TestParentBean {
        private String extra;
    }

    @Data
    static class TestBean {
        @Schema(title = "名称")
        private String name;
        @Schema(title = "数值")
        private Long value;
        private String noAnnotationField;
    }

    // ========================================
    // getEntityClassField
    // ========================================

    @Test
    void getEntityClassField_nullClass_returnsEmptyList() {
        assertThat(BeanUtil.getEntityClassField(null)).isEmpty();
    }

    @Test
    void getEntityClassField_simpleClass_returnsDeclaredFields() {
        List<java.lang.reflect.Field> fields = BeanUtil.getEntityClassField(TestChildBean.class);
        assertThat(fields).isNotEmpty();
        // Should contain both child and parent fields
        assertThat(fields.stream().anyMatch(f -> f.getName().equals("id"))).isTrue();
        assertThat(fields.stream().anyMatch(f -> f.getName().equals("name"))).isTrue();
        assertThat(fields.stream().anyMatch(f -> f.getName().equals("extra"))).isTrue();
    }

    @Test
    void getEntityClassField_superclassFields_noDuplicates() {
        // TestChildBean overrides nothing — parent fields included once
        List<java.lang.reflect.Field> fields = BeanUtil.getEntityClassField(TestChildBean.class);
        long idCount = fields.stream().filter(f -> f.getName().equals("id")).count();
        assertThat(idCount).isEqualTo(1);
    }

    // ========================================
    // getAllFields
    // ========================================

    @Test
    void getAllFields_simpleClass_returnsAllFields() {
        List<java.lang.reflect.Field> fields = BeanUtil.getAllFields(TestChildBean.class);
        assertThat(fields.stream().anyMatch(f -> f.getName().equals("id"))).isTrue();
        assertThat(fields.stream().anyMatch(f -> f.getName().equals("name"))).isTrue();
        assertThat(fields.stream().anyMatch(f -> f.getName().equals("extra"))).isTrue();
    }

    @Test
    void getAllFields_interfaceType_returnsObjectFields() {
        List<java.lang.reflect.Field> fields = BeanUtil.getAllFields(Runnable.class);
        // Runnable is an interface; superclass null — returns empty
        assertThat(fields).isEmpty();
    }

    // ========================================
    // isBeanFieldNotEmpty
    // ========================================

    @Test
    void isBeanFieldNotEmpty_nullObj_doesNotThrow() {
        assertThatCode(() -> BeanUtil.isBeanFieldNotEmpty("testBean", null, "name"))
                .doesNotThrowAnyException();
    }

    @Test
    void isBeanFieldNotEmpty_allFieldsFilled_doesNotThrow() {
        TestBean bean = new TestBean();
        bean.setName("test");
        bean.setValue(123L);
        assertThatCode(() -> BeanUtil.isBeanFieldNotEmpty("testBean", bean, Collections.<String>emptyList()))
                .doesNotThrowAnyException();
    }

    @Test
    void isBeanFieldNotEmpty_emptyField_throwsBusinessException() {
        TestBean bean = new TestBean();
        bean.setName("test");
        // value is null and has @Schema annotation
        assertThatThrownBy(() -> BeanUtil.isBeanFieldNotEmpty("testBean", bean, Collections.<String>emptyList()))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("testBean")
                .hasMessageContaining("value");
    }

    @Test
    void isBeanFieldNotEmpty_specificFieldEmpty_throwsException() {
        TestBean bean = new TestBean();
        bean.setName("test");
        // Only check value field which is null
        assertThatThrownBy(() -> BeanUtil.isBeanFieldNotEmpty("testBean", bean, "value"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("value");
    }

    @Test
    void isBeanFieldNotEmpty_specificFieldNotInList_notChecked() {
        TestBean bean = new TestBean();
        bean.setName("test");
        // Name is filled, only check it; value=null but not in check list
        assertThatCode(() -> BeanUtil.isBeanFieldNotEmpty("testBean", bean, "name"))
                .doesNotThrowAnyException();
    }

    // ========================================
    // copyProperties
    // ========================================

    @Test
    void copyProperties_ignoreNullValue_skipsNullFields() {
        TestBean source = new TestBean();
        source.setName("test");   // has value
        source.setValue(null);    // null — should be skipped

        TestBean target = new TestBean();
        target.setName("oldName");
        target.setValue(456L);

        BeanUtil.copyProperties(source, target, true);

        assertThat(target.getName()).isEqualTo("test");   // copied
        assertThat(target.getValue()).isEqualTo(456L);     // skipped (null ignored)
    }

    @Test
    void copyProperties_notIgnoreNullValue_copiesNullFields() {
        TestBean source = new TestBean();
        source.setName("test");
        source.setValue(null);

        TestBean target = new TestBean();
        target.setName("oldName");
        target.setValue(456L);

        BeanUtil.copyProperties(source, target, false);

        assertThat(target.getName()).isEqualTo("test");
        assertThat(target.getValue()).isNull();   // null copied
    }

    // ========================================
    // copyToListIgnoreId
    // ========================================

    @Test
    void copyToListIgnoreId_collection_ignoresIdField() {
        TestParentBean source = new TestParentBean();
        source.setId(1L);
        source.setName("test");

        List<TestParentBean> list = BeanUtil.copyToListIgnoreId(
                Collections.singletonList(source), TestParentBean.class);

        assertThat(list).hasSize(1);
        assertThat(list.get(0).getName()).isEqualTo("test");
        assertThat(list.get(0).getId()).isNull();  // id ignored
    }

    // ========================================
    // copyToListByFieldValueEditor
    // ========================================

    @Test
    void copyToListByFieldValueEditor_withEditor_appliesTransformation() {
        TestParentBean source = new TestParentBean();
        source.setName("original");

        List<TestParentBean> list = BeanUtil.copyToListByFieldValueEditor(
                Collections.singletonList(source), TestParentBean.class,
                (fieldName, fieldValue) -> "name".equals(fieldName) ? "transformed" : fieldValue);

        assertThat(list).hasSize(1);
        assertThat(list.get(0).getName()).isEqualTo("transformed");
    }
}
