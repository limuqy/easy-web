package io.github.limuqy.easyweb.core.util;

import org.junit.jupiter.api.Test;

import java.util.*;

import static org.assertj.core.api.Assertions.*;

/**
 * Tests for {@link CollectionUtil}.
 */
class CollectionUtilTest {

    // ========================================
    // isAllEmpty / isAllNotEmpty
    // ========================================

    @Test
    void isAllEmpty_null_returnsTrue() {
        assertThat(CollectionUtil.isAllEmpty(null)).isTrue();
    }

    @Test
    void isAllEmpty_emptyCollection_returnsTrue() {
        assertThat(CollectionUtil.isAllEmpty(new ArrayList<>())).isTrue();
    }

    @Test
    void isAllEmpty_allNullElements_returnsTrue() {
        List<String> list = new ArrayList<>();
        list.add(null);
        list.add(null);
        assertThat(CollectionUtil.isAllEmpty(list)).isTrue();
    }

    @Test
    void isAllEmpty_withNonNullElement_returnsFalse() {
        List<String> list = new ArrayList<>();
        list.add(null);
        list.add("value");
        assertThat(CollectionUtil.isAllEmpty(list)).isFalse();
    }

    @Test
    void isAllNotEmpty_negatesIsAllEmpty() {
        assertThat(CollectionUtil.isAllNotEmpty(null)).isFalse();
        List<String> list = new ArrayList<>();
        list.add("value");
        assertThat(CollectionUtil.isAllNotEmpty(list)).isTrue();
    }

    // ========================================
    // isEmpty / isNotEmpty (String[])
    // ========================================

    @Test
    void isEmpty_stringArray_null_returnsTrue() {
        assertThat(CollectionUtil.isEmpty((String[]) null)).isTrue();
    }

    @Test
    void isEmpty_stringArray_empty_returnsTrue() {
        assertThat(CollectionUtil.isEmpty(new String[0])).isTrue();
    }

    @Test
    void isEmpty_stringArray_withElement_returnsFalse() {
        assertThat(CollectionUtil.isEmpty(new String[]{"a"})).isFalse();
    }

    @Test
    void isNotEmpty_stringArray_negatesIsEmpty() {
        assertThat(CollectionUtil.isNotEmpty(new String[]{"a"})).isTrue();
        assertThat(CollectionUtil.isNotEmpty(new String[0])).isFalse();
    }

    // ========================================
    // getRandomList
    // ========================================

    @Test
    void getRandomList_null_returnsEmptyList() {
        assertThat(CollectionUtil.getRandomList(null, 3)).isEmpty();
    }

    @Test
    void getRandomList_empty_returnsEmptyList() {
        assertThat(CollectionUtil.getRandomList(new ArrayList<String>(), 3)).isEmpty();
    }

    @Test
    void getRandomList_requireSizeZeroOrNegative_returnsEmptyList() {
        List<String> list = Arrays.asList("a", "b", "c");
        assertThat(CollectionUtil.getRandomList(list, 0)).isEmpty();
        assertThat(CollectionUtil.getRandomList(list, -1)).isEmpty();
    }

    @Test
    void getRandomList_requireSizeLargerThanSize_returnsShuffledCopy() {
        // After fix: returns a shuffled copy, not the original list
        List<String> list = new ArrayList<>(Arrays.asList("a", "b", "c"));
        List<String> result = CollectionUtil.getRandomList(list, 5);
        assertThat(result).isNotSameAs(list);
        assertThat(result).hasSize(3);
        assertThat(result).containsExactlyInAnyOrder("a", "b", "c");
    }

    @Test
    void getRandomList_requireSizeSmaller_returnsSubset() {
        List<Integer> list = Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
        List<Integer> result = CollectionUtil.getRandomList(list, 3);
        assertThat(result).hasSize(3);
        // All elements should be from the original list
        assertThat(list).containsAll(result);
    }

    // ========================================
    // combineNonNull
    // ========================================

    @Test
    void combineNonNull_withNulls_removesNulls() {
        List<String> result = CollectionUtil.combineNonNull("a", null, "b", null, "c");
        assertThat(result).containsExactly("a", "b", "c");
    }

    @Test
    void combineNonNull_allNull_returnsEmptyList() {
        List<String> result = CollectionUtil.combineNonNull(null, null);
        assertThat(result).isEmpty();
    }

    @Test
    void combineNonNull_empty_returnsEmptyList() {
        List<Object> result = CollectionUtil.combineNonNull();
        assertThat(result).isEmpty();
    }

    // ========================================
    // newEmptyArrayList
    // ========================================

    @Test
    void newEmptyArrayList_returnsEmptyMutableList() {
        List<Object> list = CollectionUtil.newEmptyArrayList();
        assertThat(list).isEmpty();
        // Must be mutable
        assertThatCode(() -> list.add("test")).doesNotThrowAnyException();
    }
}
