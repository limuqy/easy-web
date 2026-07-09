package io.github.limuqy.easyweb.cache.template;

import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link CacheTemplate}.
 */
class CacheTemplateTest {

    private final StringRedisTemplate redisTemplate = mock(StringRedisTemplate.class);
    private final ValueOperations<String, String> valueOperations = mock(ValueOperations.class);
    private final CacheTemplate cacheTemplate = new CacheTemplate(redisTemplate);

    {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
    }

    @Test
    void cacheModule_defaultModule_returnsCorrectPrefix() {
        assertThat(cacheTemplate.cacheModule("test"))
                .isEqualTo("app:test");
        assertThat(cacheTemplate.cacheModule(null))
                .isEqualTo("app");
    }

    @Test
    void cacheKey_combinesModuleAndKey() {
        assertThat(cacheTemplate.cacheKey("module", "key"))
                .isEqualTo("app:module:key");
    }

    @Test
    void set_withoutExpiry_storesValue() {
        cacheTemplate.set("mod", "k", "value");
        verify(valueOperations).set(eq("app:mod:k"), eq("value"));
    }

    @Test
    void set_withExpiry_storesValueWithExpire() {
        cacheTemplate.set("mod", "k", "value", 60L);
        verify(valueOperations).set(eq("app:mod:k"), eq("value"), eq(60L), isNull());
    }

    @Test
    void set_withExpiryAndTimeUnit_storesCorrectly() {
        cacheTemplate.set("mod", "k", "value", 1L, TimeUnit.HOURS);
        verify(valueOperations).set(eq("app:mod:k"), eq("value"), eq(1L), eq(TimeUnit.HOURS));
    }

    @Test
    void delete_singleKey_deletesCorrectly() {
        cacheTemplate.delete("mod", "k1");
        verify(valueOperations).getAndDelete("app:mod:k1");
    }

    @Test
    void delete_multipleKeys_deletesAll() {
        cacheTemplate.delete("mod", "k1", "k2");
        verify(valueOperations).getAndDelete("app:mod:k1");
        verify(valueOperations).getAndDelete("app:mod:k2");
    }

    @Test
    void setIfAbsent_withExpiryAndUnit_returnsTrue() {
        when(valueOperations.setIfAbsent(eq("app:mod:lock"), eq("val"), eq(30L), eq(TimeUnit.SECONDS)))
                .thenReturn(true);

        assertThat(cacheTemplate.setIfAbsent("mod", "lock", "val", 30, TimeUnit.SECONDS)).isTrue();
    }

    @Test
    void setIfAbsent_alreadyExists_returnsFalse() {
        when(valueOperations.setIfAbsent(anyString(), anyString(), anyLong(), any()))
                .thenReturn(false);

        assertThat(cacheTemplate.setIfAbsent("mod", "lock", "val", 30, TimeUnit.SECONDS)).isFalse();
    }
}
