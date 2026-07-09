package io.github.limuqy.easyweb.cache.util;

import io.github.limuqy.easyweb.cache.service.DictCacheService;
import io.github.limuqy.easyweb.cache.template.CacheTemplate;
import io.github.limuqy.easyweb.model.cache.DictValueEntity;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;

/**
 * Tests for {@link DictUtil}.
 */
class DictUtilTest {

    @AfterEach
    void tearDown() {
        DictUtil.clear();
    }

    @Test
    void getMeaning_nullDictCode_returnsCode() {
        // Without Spring context, dictCacheService and cacheTemplate are null
        assertThat(DictUtil.getMeaning(null, "CODE")).isEqualTo("CODE");
        assertThat(DictUtil.getMeaning("", "CODE")).isEqualTo("CODE");
    }

    @Test
    void getMeaning_nullCode_returnsNull() {
        assertThat(DictUtil.getMeaning("DICT", null)).isNull();
    }

    @Test
    void getMeaningCode_nullMeaning_returnsMeaning() {
        assertThat(DictUtil.getMeaningCode("DICT", null)).isNull();
    }

    @Test
    void getMeaningCode_emptyMeaning_returnsMeaning() {
        assertThat(DictUtil.getMeaningCode("DICT", "")).isEmpty();
    }

    @Test
    void getDictionaryMap_nullDictCode_returnsEmptyMap() {
        Map<String, DictValueEntity> result = DictUtil.getDictionaryMap(null);
        assertThat(result).isEmpty();
    }

    @Test
    void getDictionaryMap_emptyDictCode_returnsEmptyMap() {
        Map<String, DictValueEntity> result = DictUtil.getDictionaryMap("");
        assertThat(result).isEmpty();
    }

    @Test
    void getDictionaryValueMap_nullDictCode_returnsEmptyMap() {
        Map<String, String> result = DictUtil.getDictionaryValueMap(null);
        assertThat(result).isEmpty();
    }

    @Test
    void clear_clearsThreadLocal() {
        DictUtil.clear();
        // No exception, ThreadLocal is cleared
    }

    @Test
    void getMeaning_withSplit_delegates() {
        // Without context, returns the codes themselves as fallback
        String result = DictUtil.getMeaning("DICT", "A,B", ",");
        assertThat(result).isEqualTo("A,B");
    }
}
