package io.github.limuqy.easyweb.cache.service;

import com.fasterxml.jackson.core.type.TypeReference;
import io.github.limuqy.easyweb.cache.template.CacheTemplate;
import io.github.limuqy.easyweb.core.util.CollectionUtil;
import io.github.limuqy.easyweb.model.cache.DictValueEntity;

import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 字典缓存服务，通过 Spring 实例注入使用
 */
@Service
public class DictCacheService {

    public static final String MODULE_DICTIONARY = "dictionary";

    private final CacheTemplate cacheTemplate;

    public DictCacheService(CacheTemplate cacheTemplate) {
        this.cacheTemplate = cacheTemplate;
    }

    /**
     * 从缓存获取指定字典编码的键值映射
     *
     * @param dictCode 字典编码
     * @return 字典值 Map（key=code, value=DictValueEntity）
     */
    public Map<String, DictValueEntity> getDictionaryMap(String dictCode) {
        Map<String, DictValueEntity> map = new LinkedHashMap<>();
        if (dictCode == null || dictCode.isEmpty()) {
            return map;
        }
        Map<String, DictValueEntity> cacheMap = cacheTemplate.get(
                MODULE_DICTIONARY, dictCode,
                new TypeReference<Map<String, DictValueEntity>>() {
                });
        if (CollectionUtil.isEmpty(cacheMap)) {
            cacheMap = new HashMap<>();
        }
        return cacheMap;
    }

    /**
     * 填入字典缓存
     *
     * @param dictCode 字典编码
     * @param map      字典值 Map（key=code, value=DictValueEntity）
     */
    public void putDictionaryMap(String dictCode, Map<String, DictValueEntity> map) {
        cacheTemplate.put(MODULE_DICTIONARY, dictCode, map);
    }

    /**
     * 填入字典缓存
     *
     * @param dictCode 字典编码
     * @param list     字典值 List
     */
    public void putDictionaryMap(String dictCode, List<DictValueEntity> list) {
        Map<String, DictValueEntity> map = list.stream().collect(Collectors.toMap(
                DictValueEntity::getCode, dictValueEntity -> dictValueEntity));
        cacheTemplate.put(MODULE_DICTIONARY, dictCode, map);
    }

    /**
     * 批量填入字典缓存
     *
     * @param map 字典值 Map（key=code, value=List<DictValueEntity>）
     */
    public void putDictionaryMap(Map<String, List<DictValueEntity>> map) {
        Map<String, Map<String, DictValueEntity>> valueMap = map.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, entry ->
                        entry.getValue().stream().collect(Collectors.toMap(DictValueEntity::getCode, dictValueEntity -> dictValueEntity))));
        cacheTemplate.putAll(MODULE_DICTIONARY, valueMap);
    }
}
