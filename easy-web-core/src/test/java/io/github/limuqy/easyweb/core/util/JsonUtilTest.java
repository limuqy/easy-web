package io.github.limuqy.easyweb.core.util;

import com.fasterxml.jackson.core.type.TypeReference;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;

class JsonUtilTest {

    @Test
    void toJSONString_null_returnsEmptyString() {
        assertThat(JsonUtil.toJSONString(null)).isEmpty();
    }

    @Test
    void toJSONString_simpleObject() {
        Map<String, Object> map = new HashMap<>();
        map.put("name", "test");
        map.put("value", 123);
        String json = JsonUtil.toJSONString(map);
        assertThat(json).contains("\"name\":\"test\"").contains("\"value\":123");
    }

    @Test
    void toJSONString_nullField_omitted() {
        Map<String, Object> map = new HashMap<>();
        map.put("name", "test");
        map.put("value", null);
        String json = JsonUtil.toJSONString(map);
        assertThat(json).doesNotContain("\"value\"");
    }

    @Test
    void toJSONString_emptyObject() {
        assertThat(JsonUtil.toJSONString(new HashMap<>())).isEqualTo("{}");
    }

    @Test
    void parseObject_nullJson_returnsNull() {
        assertThat(JsonUtil.parseObject(null, Map.class)).isNull();
    }

    @Test
    void parseObject_emptyJson_returnsNull() {
        assertThat(JsonUtil.parseObject("", Map.class)).isNull();
    }

    @Test
    void parseObject_toMap() {
        Map<?, ?> result = JsonUtil.parseObject("{\"a\":1,\"b\":\"xyz\"}", Map.class);
        assertThat(result).isNotNull();
        assertThat(result.get("a")).isEqualTo(1);
        assertThat(result.get("b")).isEqualTo("xyz");
    }

    @Test
    void parseObject_toStringClass() {
        assertThat(JsonUtil.parseObject("hello", String.class)).isEqualTo("hello");
    }

    @Test
    void parseObject_typeReference_toListOfMaps() {
        String json = "[{\"k\":\"v1\"},{\"k\":\"v2\"}]";
        List<Map<String, String>> result = JsonUtil.parseObject(json,
                new TypeReference<List<Map<String, String>>>() {});
        assertThat(result).hasSize(2);
        assertThat(result.get(0).get("k")).isEqualTo("v1");
    }

    @Test
    void parseArray_empty_returnsEmptyList() {
        assertThat(JsonUtil.parseArray("", String.class)).isEmpty();
        assertThat(JsonUtil.parseArray(null, String.class)).isEmpty();
    }

    @Test
    void parseArray_strings() {
        List<String> result = JsonUtil.parseArray("[\"a\",\"b\",\"c\"]", String.class);
        assertThat(result).containsExactly("a", "b", "c");
    }

    @Test
    void isArray_nullOrEmpty_returnsFalse() {
        assertThat(JsonUtil.isArray("")).isFalse();
        assertThat(JsonUtil.isArray(null)).isFalse();
    }

    @Test
    void isArray_jsonArray_returnsTrue() {
        assertThat(JsonUtil.isArray("[1,2,3]")).isTrue();
    }

    @Test
    void isArray_jsonObject_returnsFalse() {
        assertThat(JsonUtil.isArray("{\"key\":\"value\"}")).isFalse();
    }

    @Test
    void isNotArray_negatesIsArray() {
        assertThat(JsonUtil.isNotArray("[1,2]")).isFalse();
        assertThat(JsonUtil.isNotArray("{\"a\":1}")).isTrue();
    }

    @Test
    void getObjectMapper_returnsNonNull() {
        assertThat(JsonUtil.getObjectMapper()).isNotNull();
    }
}
