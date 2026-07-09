package io.github.limuqy.easyweb.mybitis.base;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

/**
 * Tests for {@link QueryRequest}.
 */
class QueryRequestTest {

    @Test
    void getParams_initiallyEmpty() {
        QueryRequest request = new QueryRequest();
        assertThat(request.getParams()).isEmpty();
    }

    @Test
    void addParameter_string_setsParam() {
        QueryRequest request = new QueryRequest();
        request.addParameter("name", "value");
        List<QueryParam> params = request.getParams();
        assertThat(params).hasSize(1);
        assertThat(params.get(0).getName()).isEqualTo("name");
        assertThat(params.get(0).getValue()).isEqualTo("value");
    }

    @Test
    void addParameter_array_accumulates() {
        QueryRequest request = new QueryRequest();
        request.addParameter("name", new String[]{"a", "b"});
        assertThat(request.getParams()).hasSize(1);
        assertThat(request.getParams().get(0).getValues()).containsExactly("a", "b");
    }

    @Test
    void getQueryParam_existingName_returnsParam() {
        QueryRequest request = new QueryRequest();
        request.addParameter("field1", "val1");
        request.addParameter("field2", "val2");

        QueryParam param = request.getQueryParam("field2");
        assertThat(param).isNotNull();
        assertThat(param.getValue()).isEqualTo("val2");
    }

    @Test
    void getQueryParam_nonExistingName_returnsNull() {
        QueryRequest request = new QueryRequest();
        request.addParameter("field1", "val1");
        assertThat(request.getQueryParam("field2")).isNull();
    }

    @Test
    void getParamValueAndRemove_returnsValue() {
        QueryRequest request = new QueryRequest();
        request.addParameter("field1", "val1");
        request.addParameter("field2", "val2");

        String value = request.getParamValueAndRemove("field1");
        assertThat(value).isEqualTo("val1");
        // Should be removed
        assertThat(request.getQueryParam("field1")).isNull();
        assertThat(request.getParams()).hasSize(1);
    }

    @Test
    void getParamValueAndRemove_nonExisting_returnsNull() {
        QueryRequest request = new QueryRequest();
        request.addParameter("field1", "val1");
        String value = request.getParamValueAndRemove("field2");
        assertThat(value).isNull();
        assertThat(request.getParams()).hasSize(1);
    }

    @Test
    void addSort_asc_setsSortParam() {
        QueryRequest request = new QueryRequest();
        request.addSort("name", true);
        assertThat(request.getSorts()).hasSize(1);
        assertThat(request.getSorts().get(0).getName()).isEqualTo("name");
        assertThat(request.getSorts().get(0).isAsc()).isTrue();
    }

    @Test
    void addSort_desc_setsSortParamFalse() {
        QueryRequest request = new QueryRequest();
        request.addSort("name", false);
        assertThat(request.getSorts()).hasSize(1);
        assertThat(request.getSorts().get(0).getName()).isEqualTo("name");
        assertThat(request.getSorts().get(0).isAsc()).isFalse();
    }

    @Test
    void getParamsNames_returnsAllNames() {
        QueryRequest request = new QueryRequest();
        request.addParameter("field1", "v1");
        request.addParameter("field2", "v2");
        List<String> names = request.getParamsNames();
        assertThat(names).containsExactly("field1", "field2");
    }
}
