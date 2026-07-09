package io.github.limuqy.easyweb.cache.template;

import com.fasterxml.jackson.core.type.TypeReference;
import io.github.limuqy.easyweb.core.constant.Constant;
import io.github.limuqy.easyweb.core.util.JsonUtil;
import io.github.limuqy.easyweb.core.util.ObjectUtil;
import io.github.limuqy.easyweb.core.util.TypeUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@RequiredArgsConstructor
public class CacheTemplate {

    private final StringRedisTemplate redisTemplate;

    /**
     * 普通缓存获取字符串
     *
     * @param module module
     * @param key    键
     */
    public String getString(String module, String key) {
        return get(module, key, String.class);
    }

    /**
     * 普通缓存获取长整数
     *
     * @param module module
     * @param key    键
     */
    public Long getLong(String module, String key) {
        return get(module, key, Long.class);
    }

    /**
     * 普通缓存获取整数
     *
     * @param module module
     * @param key    键
     */
    public Integer getInt(String module, String key) {
        return get(module, key, Integer.class);
    }

    /**
     * 获取自增长数
     *
     * @param module module
     * @param key    键
     */
    public Long getIncrement(String module, String key) {
        return this.getIncrement(module, key, 1L);
    }

    /**
     * 获取自增长数
     *
     * @param module module
     * @param key    键
     * @param delta  增长值
     */
    private Long getIncrement(String module, String key, long delta) {
        Long value;
        try {
            value = redisTemplate.opsForValue().increment(cacheKey(module, key), delta);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return value;
    }

    /**
     * 普通缓存获取
     *
     * @param module module
     * @param key    键
     * @param clazz  返回类型
     */
    public <T> T get(String module, String key, Class<T> clazz) {
        T result;
        Object value = redisTemplate.opsForValue().get(cacheKey(module, key));
        //基本类型
        if (TypeUtil.isBasicType(clazz)) {
            result = TypeUtil.convert(value, clazz);
        } else {
            result = JsonUtil.parseObject(String.valueOf(value), clazz);
        }
        return result;
    }

    /**
     * 普通缓存获取
     *
     * @param module module
     * @param key    键
     * @param type   返回类型
     */
    public <T> T get(String module, String key, TypeReference<T> type) {
        T result;
        Object value = redisTemplate.opsForValue().get(cacheKey(module, key));
        result = JsonUtil.parseObject(String.valueOf(value), type);
        return result;
    }

    /**
     * 普通缓存放入并设置时间
     *
     * @param module module
     * @param key    键
     * @param value  值
     */
    public void set(String module, String key, Object value) {
        set(module, key, value, null, null);
    }

    /**
     * 普通缓存放入并设置时间
     *
     * @param module module
     * @param key    键
     * @param value  值
     * @param time   时间（秒） time要大于0 如果time小于等于0 将设置无限期
     */
    public void set(String module, String key, Object value, Long time) {
        set(module, key, value, time, null);
    }

    /**
     * 普通缓存放入并设置时间
     *
     * @param module   module
     * @param key      键
     * @param value    值
     * @param time     时间（秒） time要大于0 如果time小于等于0 将设置无限期
     * @param timeUnit 时间类型
     */
    public void set(String module, String key, Object value, Long time, TimeUnit timeUnit) {
        if (Objects.nonNull(value) && !TypeUtil.isBasicType(value.getClass())) {
            value = JsonUtil.toJSONString(value);
        }
        String cacheKey = cacheKey(module, key);
        if (time != null && time > 0) {
            redisTemplate.opsForValue().set(cacheKey, String.valueOf(value), time, timeUnit);
            log.info("缓存写入成功, key={}, expire={}{}", cacheKey, time, timeUnit != null ? timeUnit : TimeUnit.MINUTES);
        } else {
            redisTemplate.opsForValue().set(cacheKey, String.valueOf(value));
            log.info("缓存写入成功(永不过期), key={}", cacheKey);
        }
    }

    public void delete(String module, String... keys) {
        for (String key : keys) {
            String cacheKey = cacheKey(module, key);
            redisTemplate.opsForValue().getAndDelete(cacheKey);
            log.info("缓存删除成功, key={}", cacheKey);
        }
    }

    public String cacheModule(String module) {
        if (module == null) {
            return Constant.DEFAULT_REDIS_MODULE_NAME;
        }
        return String.format("%s:%s", Constant.DEFAULT_REDIS_MODULE_NAME, module);
    }

    public String cacheKey(String module, String key) {
        return String.format("%s:%s", cacheModule(module), key);
    }

    /**
     * 重新设置key的值，可以用于锁(过期时间默认按秒)
     *
     * @param module module
     * @param key    键
     * @param value  值
     * @param time   时间(秒) time要大于0 如果time小于等于0 将设置无限期
     * @return 是否存在
     */
    public boolean setIfAbsent(String module, String key, Object value, long time) {
        return this.setIfAbsent(module, key, value, time, TimeUnit.SECONDS);
    }

    /**
     * 重新设置key的值，可以用于锁
     *
     * @param module   module
     * @param key      键
     * @param value    值
     * @param time     时间 time要大于0 如果time小于等于0 将设置无限期
     * @param timeUnit 时间类型
     * @return 是否存在
     */
    public boolean setIfAbsent(String module, String key, Object value, long time, TimeUnit timeUnit) {
        return this.setIfAbsent(this.cacheKey(module, key), value, time, timeUnit);
    }

    /**
     * 重新设置key的值，可以用于锁
     *
     * @param key      键
     * @param value    值
     * @param time     时间 time要大于0 如果time小于等于0 将设置无限期
     * @param timeUnit 时间类型
     * @return 是否存在
     */
    private boolean setIfAbsent(String key, Object value, long time, TimeUnit timeUnit) {
        return Boolean.TRUE.equals(redisTemplate.opsForValue().setIfAbsent(key, String.valueOf(value), time, timeUnit));
    }

    /**
     * 重新设置key的值，可以用于锁(不删除的话，当前锁永不过期)
     *
     * @param module module
     * @param key    键
     * @param value  值
     * @return 是否存在
     */
    public boolean setIfAbsent(String module, String key, Object value) {
        return this.setIfAbsent(this.cacheKey(module, key), value, -1, TimeUnit.SECONDS);
    }

    /**
     * 指定缓存失效时间
     *
     * @param key  键
     * @param time 时间(秒)
     * @return true:设置成功，false：设置失败
     */
    public boolean expire(String key, long time) {
        return this.expire(null, key, time, TimeUnit.SECONDS);
    }

    /**
     * 指定缓存失效时间
     *
     * @param module module
     * @param key    键
     * @param time   时间(秒)
     * @return true:设置成功，false：设置失败
     */
    public boolean expire(String module, String key, long time) {
        return this.expire(module, key, time, TimeUnit.SECONDS);
    }

    /**
     * 指定缓存失效时间
     *
     * @param key      键
     * @param time     时间(秒)
     * @param timeUnit 时间单位
     * @return true:设置成功，false：设置失败
     */
    public boolean expire(String key, long time, TimeUnit timeUnit) {
        return this.expire(null, key, time, timeUnit);
    }

    /**
     * 指定缓存失效时间
     *
     * @param module   module
     * @param key      键
     * @param time     时间(秒)
     * @param timeUnit 时间单位
     * @return true:设置成功，false：设置失败
     */
    public boolean expire(String module, String key, long time, TimeUnit timeUnit) {
        try {
            if (time > 0) {
                redisTemplate.expire(this.cacheKey(module, key), time, ObjectUtil.getNotEmptyElse(timeUnit, TimeUnit.MINUTES));
            }
            return true;
        } catch (Exception e) {
            log.error("缓存失效时间设置失败：", e);
            return false;
        }
    }

    /**
     * 获取缓存失效时间
     *
     * @param module   module
     * @param key      键
     * @param timeUnit 时间单位
     * @return 缓存失效时间
     */
    public Long getExpire(String module, String key, TimeUnit timeUnit) {
        return redisTemplate.getExpire(this.cacheKey(module, key), timeUnit);
    }

    /**
     * 获取缓存失效时间
     *
     * @param module module
     * @param key    键
     * @return 缓存失效时间
     */
    public long getExpire(String module, String key) {
        return this.getExpire(module, key, TimeUnit.MILLISECONDS);
    }

    /**
     * Map缓存获取字符串
     *
     * @param module module
     * @param key    键
     */
    public String getMapString(String module, String key) {
        return getMap(module, key, String.class);
    }

    /**
     * Map缓存获取长整数
     *
     * @param module module
     * @param key    键
     */
    public Long getMapLong(String module, String key) {
        return getMap(module, key, Long.class);
    }

    /**
     * Map缓存获取整数
     *
     * @param module module
     * @param key    键
     */
    public Integer getMapInt(String module, String key) {
        return getMap(module, key, Integer.class);
    }

    /**
     * Map缓存获取
     *
     * @param module module
     * @param key    键
     * @param clazz  返回类型
     */
    public <T> T getMap(String module, String key, Class<T> clazz) {
        T result;
        Object value = redisTemplate.opsForHash().get(cacheModule(module), key);
        //基本类型
        if (TypeUtil.isBasicType(clazz)) {
            result = TypeUtil.convert(value, clazz);
        } else {
            result = JsonUtil.parseObject(String.valueOf(value), clazz);
        }
        return result;
    }

    /**
     * Map缓存获取
     *
     * @param module module
     * @param key    键
     * @param type   返回类型
     */
    public <T> T getMap(String module, String key, TypeReference<T> type) {
        T result;
        Object value = redisTemplate.opsForHash().get(cacheModule(module), key);
        result = JsonUtil.parseObject(String.valueOf(value), type);
        return result;
    }

    /**
     * Map缓存放入
     *
     * @param module module
     * @param key    键
     * @param value  值
     */
    public void put(String module, String key, Object value) {
        if (Objects.nonNull(value) && !TypeUtil.isBasicType(value.getClass())) {
            value = JsonUtil.toJSONString(value);
        }
        String mapKey = cacheModule(module);
        redisTemplate.opsForHash().put(mapKey, key, value);
        log.info("Hash缓存写入成功, key={}, field={}", mapKey, key);
    }

    /**
     * Map缓存批量放入
     *
     * @param module module
     * @param map    键值
     */
    public void putAll(String module, Map<String, ?> map) {
        Map<String, Object> values = new HashMap<>(map);
        map.forEach((k, v) -> {
            if (Objects.nonNull(v) && !TypeUtil.isBasicType(v.getClass())) {
                values.put(k, JsonUtil.toJSONString(v));
            }
        });
        String mapKey = cacheModule(module);
        redisTemplate.opsForHash().putAll(mapKey, values);
        log.info("Hash缓存写入成功, key={}, size={}", mapKey, values.size());
    }

    public void deleteMap(String module, String... keys) {
        String mapKey = this.cacheModule(module);
        redisTemplate.opsForHash().delete(mapKey, (Object[]) keys);
        log.info("Hash缓存删除成功, key={}, fields={}", mapKey, keys);
    }
}
