package io.github.limuqy.easyweb.cache.service;

import io.github.limuqy.easyweb.cache.template.CacheTemplate;
import io.github.limuqy.easyweb.model.cache.DictValueEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link DictCacheService}.
 */
@SpringBootTest(classes = DictCacheService.class)
class DictCacheServiceTest {

    @MockBean
    private CacheTemplate cacheTemplate;

    @Autowired
    private DictCacheService dictCacheService;

    @Test
    void getDictionaryMap_existingDictCode_returnsMap() {
        Map<String, DictValueEntity> mockMap = new LinkedHashMap<>();
        DictValueEntity entity = new DictValueEntity();
        entity.setCode("A001");
        entity.setValue("Value1");
        mockMap.put("A001", entity);

        when(cacheTemplate.get(eq("dictionary"), eq("TEST_DICT"), org.mockito.ArgumentMatchers.<com.fasterxml.jackson.core.type.TypeReference<Map<String, DictValueEntity>>>any()))
                .thenReturn(mockMap);

        Map<String, DictValueEntity> result = dictCacheService.getDictionaryMap("TEST_DICT");
        assertThat(result).hasSize(1);
        assertThat(result.get("A001").getValue()).isEqualTo("Value1");
    }

    @Test
    void getDictionaryMap_nullDictCode_returnsEmptyMap() {
        Map<String, DictValueEntity> result = dictCacheService.getDictionaryMap(null);
        assertThat(result).isEmpty();
    }

    @Test
    void getDictionaryMap_emptyDictCode_returnsEmptyMap() {
        Map<String, DictValueEntity> result = dictCacheService.getDictionaryMap("");
        assertThat(result).isEmpty();
    }

    @Test
    void getDictionaryMap_nullFromCache_returnsEmptyMap() {
        when(cacheTemplate.get(eq("dictionary"), eq("NONEXIST"), org.mockito.ArgumentMatchers.<com.fasterxml.jackson.core.type.TypeReference<Map<String, DictValueEntity>>>any()))
                .thenReturn(null);

        Map<String, DictValueEntity> result = dictCacheService.getDictionaryMap("NONEXIST");
        assertThat(result).isEmpty();
    }

    @Test
    void putDictionaryMap_withMap_delegatesToCacheTemplate() {
        Map<String, DictValueEntity> map = new LinkedHashMap<>();
        DictValueEntity entity = new DictValueEntity();
        entity.setCode("B001");
        map.put("B001", entity);

        dictCacheService.putDictionaryMap("DICT", map);
        verify(cacheTemplate).put(eq("dictionary"), eq("DICT"), eq(map));
    }
}
