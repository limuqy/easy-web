package io.github.limuqy.easyweb.core.util;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

import static org.assertj.core.api.Assertions.*;

/**
 * Tests for {@link RowIdUtil} with Spring context and a configured secret,
 * exercising the actual SM4 encrypt/decrypt path.
 */
@SpringBootTest(
        classes = RowIdUtilEnabledTest.App.class,
        properties = "easy-web.row-id.secret=test-secret-for-sm4"
)
// Close the Spring context after this class so its ApplicationContext (held
// statically by Hutool's SpringUtil) does not leak into RowIdUtilTest, which
// must run with no active context.
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class RowIdUtilEnabledTest {

    @SpringBootApplication
    static class App {
        public static void main(String[] args) {
            SpringApplication.run(App.class, args);
        }
    }

    @BeforeEach
    void resetState() {
        RowIdUtil.resetForTest();
    }

    @AfterEach
    void cleanState() {
        RowIdUtil.resetForTest();
    }

    @Test
    void isDisable_withSecretConfigured_returnsFalse() {
        assertThat(RowIdUtil.isDisable()).isFalse();
    }

    @Test
    void encryptAndDecrypt_roundTrip_sameId() {
        String ciphertext = RowIdUtil.encryptRowId(12345L, "TEST_TABLE");
        assertThat(ciphertext).isNotNull().isNotEmpty();

        Long decrypted = RowIdUtil.decryptRowId(ciphertext, "TEST_TABLE");
        assertThat(decrypted).isEqualTo(12345L);
    }

    @Test
    void encrypt_andDecrypt_multipleTables_independentKeys() {
        String ct1 = RowIdUtil.encryptRowId(1L, "TABLE_A");
        String ct2 = RowIdUtil.encryptRowId(1L, "TABLE_B");

        assertThat(ct1).isNotEqualTo(ct2);

        assertThat(RowIdUtil.decryptRowId(ct1, "TABLE_A")).isEqualTo(1L);
        assertThat(RowIdUtil.decryptRowId(ct2, "TABLE_B")).isEqualTo(1L);

        assertThatThrownBy(() -> RowIdUtil.decryptRowId(ct1, "TABLE_B"))
                .isInstanceOf(io.github.limuqy.easyweb.core.exception.RowIdException.class);
    }

    @Test
    void encryptRowId_forNullId_returnsNull() {
        assertThat(RowIdUtil.encryptRowId(null, "ANY")).isNull();
    }

    @Test
    void decryptRowId_forEmptyOrNull_returnsNull() {
        assertThat(RowIdUtil.decryptRowId(null, "T")).isNull();
        assertThat(RowIdUtil.decryptRowId("", "T")).isNull();
        assertThat(RowIdUtil.decryptRowId("   ", "T")).isNull();
    }
}
