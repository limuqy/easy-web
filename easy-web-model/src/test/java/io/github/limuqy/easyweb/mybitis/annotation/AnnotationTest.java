package io.github.limuqy.easyweb.mybitis.annotation;

import io.github.limuqy.easyweb.core.annotation.RowId;
import io.github.limuqy.easyweb.core.annotation.RowIdEntity;
import io.github.limuqy.easyweb.model.mybatis.BaseEntity;
import org.junit.jupiter.api.Test;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;

import static org.assertj.core.api.Assertions.*;

class AnnotationTest {

    @Test
    void queryField_value_returnsTableName() {
        @QueryField("user_name")
        @QueryFieldsFrom(BaseEntity.class)
        class TestClass {}
        QueryField annotation = TestClass.class.getAnnotation(QueryField.class);
        assertThat(annotation).isNotNull();
        assertThat(annotation.value()).isEqualTo("user_name");
    }

    @Test
    void queryFieldsFrom_value_returnsEntityClass() {
        @QueryFieldsFrom(BaseEntity.class)
        class TestClass {}
        QueryFieldsFrom annotation = TestClass.class.getAnnotation(QueryFieldsFrom.class);
        assertThat(annotation).isNotNull();
        assertThat(annotation.value()).isEqualTo(BaseEntity.class);
    }

    @Test
    void queryField_multipleValues_viaRepeatable() {
        @QueryField("name")
        @QueryField("age")
        class TestClass {}
        QueryField[] annotations = TestClass.class.getAnnotationsByType(QueryField.class);
        assertThat(annotations).hasSize(2);
        assertThat(annotations[0].value()).isEqualTo("name");
        assertThat(annotations[1].value()).isEqualTo("age");
    }

    @Test
    void queryField_target_isType() {
        assertThat(QueryField.class.getAnnotation(java.lang.annotation.Target.class).value())
                .containsExactly(java.lang.annotation.ElementType.TYPE);
    }

    @Test
    void queryField_retention_isRuntime() {
        assertThat(QueryField.class.getAnnotation(java.lang.annotation.Retention.class).value())
                .isEqualTo(java.lang.annotation.RetentionPolicy.RUNTIME);
    }

    @Test
    void queryFieldsFrom_retention_isRuntime() {
        assertThat(QueryFieldsFrom.class.getAnnotation(java.lang.annotation.Retention.class).value())
                .isEqualTo(java.lang.annotation.RetentionPolicy.RUNTIME);
    }

    @Test
    void rowId_defaultValue_isBaseEntity() {
        // Test on a field via reflection
        class TestBean {
            @RowId
            private Long id;
        }
        try {
            Field field = TestBean.class.getDeclaredField("id");
            RowId rowId = field.getAnnotation(RowId.class);
            assertThat(rowId).isNotNull();
            assertThat(rowId.value()).isEqualTo(BaseEntity.class);
            assertThat(rowId.tableName()).isEmpty();
        } catch (NoSuchFieldException e) {
            fail("Test field not found", e);
        }
    }

    @Test
    void rowId_target_isFieldMethodParameter() {
        java.lang.annotation.Target target = RowId.class.getAnnotation(java.lang.annotation.Target.class);
        assertThat(target.value()).contains(
                java.lang.annotation.ElementType.FIELD,
                java.lang.annotation.ElementType.METHOD,
                java.lang.annotation.ElementType.PARAMETER);
    }

    @Test
    void rowIdEntity_defaultValue_isBaseEntity() {
        @RowIdEntity
        class TestClass {}
        RowIdEntity annotation = TestClass.class.getAnnotation(RowIdEntity.class);
        assertThat(annotation).isNotNull();
        assertThat(annotation.value()).isEqualTo(BaseEntity.class);
        assertThat(annotation.tableName()).isEmpty();
    }

    @Test
    void rowIdEntity_customTableName_works() {
        @RowIdEntity(tableName = "custom_table")
        class TestClass {}
        RowIdEntity annotation = TestClass.class.getAnnotation(RowIdEntity.class);
        assertThat(annotation.tableName()).isEqualTo("custom_table");
    }
}
