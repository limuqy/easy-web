package io.github.limuqy.easyweb.poi.write;

import io.github.limuqy.easyweb.core.function.Func2;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.util.*;

import static org.assertj.core.api.Assertions.*;

class SimpleExportTest {

    @Test
    void build_createsSimpleExport() {
        SimpleExport<TestEntity> export = SimpleExport.build(TestEntity.class);
        assertThat(export).isNotNull();
    }

    @Test
    void build_returnsChainableBuilder() {
        SimpleExport<TestEntity> export = SimpleExport.build(TestEntity.class);
        assertThat(export).isNotNull();
    }

    @Test
    void limit_setsLimitValue() {
        SimpleExport<TestEntity> export = SimpleExport.build(TestEntity.class);
        assertThat(export.limit).isEqualTo(500);
        export.limit(200);
        assertThat(export.limit).isEqualTo(200);
    }

    @Test
    void out_setsOutputStream() {
        SimpleExport<TestEntity> export = SimpleExport.build(TestEntity.class);
        OutputStream os = new ByteArrayOutputStream();
        export.out(os);
        assertThat(export.outputStream).isEqualTo(os);
    }

    @Test
    void query_setsQueryFunction() {
        SimpleExport<TestEntity> export = SimpleExport.build(TestEntity.class);
        Func2<Integer, Integer, List<TestEntity>> queryFunc = (pageNum, pageSize) ->
                Collections.singletonList(new TestEntity("test"));
        export.query(queryFunc);
        assertThat(export.listQuery).isEqualTo(queryFunc);
    }

    @Test
    void include_setsIncludeColumns() {
        SimpleExport<TestEntity> export = SimpleExport.build(TestEntity.class);
        List<String> cols = Arrays.asList("name", "id");
        export.include(cols);
        assertThat(export.includeColumnFieldNames).containsExactly("name", "id");
    }

    @Test
    void exclude_setsExcludeColumns() {
        SimpleExport<TestEntity> export = SimpleExport.build(TestEntity.class);
        List<String> cols = Collections.singletonList("id");
        export.exclude(cols);
        assertThat(export.excludeColumnFieldNames).containsExactly("id");
    }

    @Test
    void converter_addsConverter() {
        SimpleExport<TestEntity> export = SimpleExport.build(TestEntity.class);
        assertThat(export.converters).isEmpty();
        export.converter(new io.github.limuqy.easyweb.poi.converter.TimestampStringConverter());
        assertThat(export.converters).hasSize(1);
    }

    @Test
    void head_setsCustomHead() {
        SimpleExport<TestEntity> export = SimpleExport.build(TestEntity.class);
        List<List<String>> customHead = Arrays.asList(
                Collections.singletonList("Column1"),
                Collections.singletonList("Column2"));
        export.head(customHead);
        assertThat(export.head).isEqualTo(customHead);
    }

    @Test
    void addHead_addsToHeadList() {
        SimpleExport<TestEntity> export = SimpleExport.build(TestEntity.class);
        export.head(new ArrayList<>(Collections.singletonList(
                Collections.singletonList("Existing"))));
        export.addHead(Collections.singletonList("NewColumn"));
        assertThat(export.head).hasSize(2);
    }

    // Simple POJO for testing
    public static class TestEntity {
        private String name;
        private Long id;

        public TestEntity() {}

        public TestEntity(String name) {
            this.name = name;
        }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
    }
}
