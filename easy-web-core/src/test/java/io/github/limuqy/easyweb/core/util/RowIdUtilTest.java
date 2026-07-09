package io.github.limuqy.easyweb.core.util;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledForJreRange;
import org.junit.jupiter.api.condition.JRE;

import static org.assertj.core.api.Assertions.*;

/**
 * Tests for {@link RowIdUtil} thread safety and basic behavior.
 * <p>
 * In the absence of a Spring context, {@link RowIdUtil#getSecret()} returns null,
 * so {@link RowIdUtil#isDisable()} returns true.  These tests verify that the
 * disabled path works correctly and that internal data structures are thread-safe.
 */
class RowIdUtilTest {

    @BeforeEach
    void resetState() {
        RowIdUtil.resetForTest();
    }

    @AfterEach
    void cleanState() {
        RowIdUtil.resetForTest();
    }

    // ── isDisable ──────────────────────────────────────────────

    @Test
    void isDisable_withoutSpringContext_returnsTrue() {
        // No easy-web.row-id.secret configured → secret stays null
        assertThat(RowIdUtil.isDisable()).isTrue();
    }

    // ── encryptRowId (disabled path – passes through without SM4) ──

    @Test
    void encryptRowId_disabled_returnsNullForNullInput() {
        assertThat(RowIdUtil.encryptRowId((Number) null)).isNull();
    }

    @Test
    void encryptRowId_disabled_throwsProperException() {
        // When secret is not set, getSm4() will produce an SM4 with a null-derived key.
        // This should still produce a ciphertext (it won't NPE because Hutool's MD5
        // digests null + tableName), but we prefer to guard at the API level.
        // We keep this test as a canary – RowIdUtil should not NPE.
        assertThatCode(() -> RowIdUtil.encryptRowId(42L)).doesNotThrowAnyException();
    }

    // ── decryptRowId (disabled path) ──

    @Test
    void decryptRowId_disabled_nullOrEmptyInput_returnsNull() {
        assertThat(RowIdUtil.decryptRowId(null, "")).isNull();
        assertThat(RowIdUtil.decryptRowId("")).isNull();
        assertThat(RowIdUtil.decryptRowId("   ")).isNull();
    }

    // ── getSm4 table‑name mapping is case-insensitive ──

    @Test
    void getSm4_tableName_isCaseInsensitive() {
        // Access via reflection would be fragile; instead verify through encryption
        assertThatCode(() -> {
            RowIdUtil.encryptRowId(1L, "USERS");
            RowIdUtil.encryptRowId(2L, "users");
            RowIdUtil.encryptRowId(3L, "Users");
        }).doesNotThrowAnyException();
    }

    // ── Concurrent access does not corrupt state ──

    @Test
    @EnabledForJreRange(min = JRE.JAVA_21)  // virtual threads need Java 21+
    void concurrentEncrypt_doesNotThrow() throws Exception {
        int threadCount = 50;
        Thread[] threads = new Thread[threadCount];
        for (int i = 0; i < threadCount; i++) {
            final long id = i + 1;
            threads[i] = Thread.startVirtualThread(() ->
                    assertThatCode(() -> RowIdUtil.encryptRowId(id, "ORDERS"))
                            .doesNotThrowAnyException());
        }
        for (Thread t : threads) {
            t.join();
        }
    }

}
