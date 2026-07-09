package io.github.limuqy.easyweb.core.context;

import io.github.limuqy.easyweb.core.constant.Constant;
import io.github.limuqy.easyweb.model.core.UserProfile;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.*;

/**
 * Tests for {@link AppContext}.
 */
class AppContextTest {

    @AfterEach
    void tearDown() {
        AppContext.clear();
    }

    // ========================================
    // setUserProfile / getUserProfile
    // ========================================

    @Test
    void setUserProfile_thenGet_returnsSameProfile() {
        UserProfile profile = buildProfile("E001", "Alice");
        AppContext.setUserProfile(profile);
        assertThat(AppContext.getUserProfile()).isSameAs(profile);
    }

    @Test
    void getUserProfile_notSet_returnsNull() {
        assertThat(AppContext.getUserProfile()).isNull();
    }

    // ========================================
    // getEmployeeCode / getEmployeeName
    // ========================================

    @Test
    void getEmployeeCode_set_returnsCode() {
        UserProfile profile = buildProfile("E001", "Alice");
        AppContext.setUserProfile(profile);
        assertThat(AppContext.getEmployeeCode()).isEqualTo("E001");
    }

    @Test
    void getEmployeeCode_notSet_returnsAnonymous() {
        assertThat(AppContext.getEmployeeCode()).isEqualTo(Constant.ANONYMOUS_USER_CODE);
    }

    @Test
    void getEmployeeName_set_returnsName() {
        UserProfile profile = buildProfile("E001", "Alice");
        AppContext.setUserProfile(profile);
        assertThat(AppContext.getEmployeeName()).isEqualTo("Alice");
    }

    @Test
    void getEmployeeName_notSet_returnsAnonymous() {
        assertThat(AppContext.getEmployeeName()).isEqualTo(Constant.ANONYMOUS_USER_NAME);
    }

    // ========================================
    // getEmployeeNameJointCode
    // ========================================

    @Test
    void getEmployeeNameJointCode_set_returnsNameAndCode() {
        UserProfile profile = buildProfile("E001", "Alice");
        AppContext.setUserProfile(profile);
        assertThat(AppContext.getEmployeeNameJointCode()).isEqualTo("Alice(E001)");
    }

    @Test
    void getEmployeeNameJointCode_notSet_returnsAnonymous() {
        assertThat(AppContext.getEmployeeNameJointCode()).isEqualTo(Constant.ANONYMOUS_USER_CODE);
    }

    // ========================================
    // getOrgCode / getRoleCodes
    // ========================================

    @Test
    void getOrgCode_set_returnsOrgCode() {
        UserProfile profile = buildProfile("E001", "Alice");
        profile.setOrgCode("DEPT01");
        AppContext.setUserProfile(profile);
        assertThat(AppContext.getOrgCode()).isEqualTo("DEPT01");
    }

    @Test
    void getOrgCode_notSet_returnsEmpty() {
        assertThat(AppContext.getOrgCode()).isEqualTo(Constant.EMPTY);
    }

    @Test
    void getRoleCodes_set_returnsRoleCodes() {
        UserProfile profile = buildProfile("E001", "Alice");
        profile.setUserRolesCodes(Arrays.asList("ADMIN", "USER"));
        AppContext.setUserProfile(profile);
        assertThat(AppContext.getRoleCodes()).containsExactly("ADMIN", "USER");
    }

    @Test
    void getRoleCodes_notSet_returnsEmptyList() {
        assertThat(AppContext.getRoleCodes()).isEmpty();
    }

    // ========================================
    // isSuperAdmin / isAnonymous
    // ========================================

    @Test
    void isSuperAdmin_superAdminSet_returnsTrue() {
        UserProfile profile = buildProfile("E001", "Alice");
        profile.setSuperAdmin(true);
        AppContext.setUserProfile(profile);
        assertThat(AppContext.isSuperAdmin()).isTrue();
    }

    @Test
    void isSuperAdmin_normalUser_returnsFalse() {
        UserProfile profile = buildProfile("E001", "Alice");
        AppContext.setUserProfile(profile);
        assertThat(AppContext.isSuperAdmin()).isFalse();
    }

    @Test
    void isSuperAdmin_notSet_returnsFalse() {
        assertThat(AppContext.isSuperAdmin()).isFalse();
    }

    @Test
    void isAnonymous_notSet_returnsTrue() {
        assertThat(AppContext.isAnonymous()).isTrue();
    }

    @Test
    void isAnonymous_set_returnsFalse() {
        AppContext.setUserProfile(buildProfile("E001", "Alice"));
        assertThat(AppContext.isAnonymous()).isFalse();
    }

    // ========================================
    // clear / removeUserProfile
    // ========================================

    @Test
    void clear_afterSet_thenGetReturnsNull() {
        AppContext.setUserProfile(buildProfile("E001", "Alice"));
        assertThat(AppContext.getUserProfile()).isNotNull();

        AppContext.clear();
        assertThat(AppContext.getUserProfile()).isNull();
    }

    @Test
    void removeUserProfile_afterSet_thenGetReturnsNull() {
        AppContext.setUserProfile(buildProfile("E001", "Alice"));
        assertThat(AppContext.getUserProfile()).isNotNull();

        AppContext.removeUserProfile();
        assertThat(AppContext.getUserProfile()).isNull();
    }

    // ========================================
    // ThreadLocal isolation
    // ========================================

    @Test
    void threadLocalIsolation_differentThreads_isolated() throws InterruptedException {
        AppContext.setUserProfile(buildProfile("main-user", "Main"));

        AtomicReference<String> otherThreadCode = new AtomicReference<>();
        AtomicReference<String> otherThreadName = new AtomicReference<>();

        Thread t = new Thread(() -> {
            // New thread sees nothing
            assertThat(AppContext.getUserProfile()).isNull();

            AppContext.setUserProfile(buildProfile("other-user", "Other"));
            otherThreadCode.set(AppContext.getEmployeeCode());
            otherThreadName.set(AppContext.getEmployeeName());
        });
        t.start();
        t.join();

        // Other thread has its own data
        assertThat(otherThreadCode.get()).isEqualTo("other-user");
        assertThat(otherThreadName.get()).isEqualTo("Other");

        // Main thread still has its own data
        assertThat(AppContext.getEmployeeCode()).isEqualTo("main-user");
        assertThat(AppContext.getEmployeeName()).isEqualTo("Main");
    }

    // ========================================
    // Helper
    // ========================================

    private static UserProfile buildProfile(String code, String name) {
        UserProfile profile = new UserProfile();
        profile.setEmployeeCode(code);
        profile.setEmployeeName(name);
        profile.setUserRolesCodes(Collections.<String>emptyList());
        return profile;
    }
}
