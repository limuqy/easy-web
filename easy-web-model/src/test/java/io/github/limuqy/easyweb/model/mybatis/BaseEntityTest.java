package io.github.limuqy.easyweb.model.mybatis;

import org.junit.jupiter.api.Test;

import java.sql.Timestamp;

import static org.assertj.core.api.Assertions.*;

class BaseEntityTest {

    @Test
    void getter_setter_id_works() {
        BaseEntity entity = new BaseEntity();
        entity.setId(100L);
        assertThat(entity.getId()).isEqualTo(100L);
    }

    @Test
    void getter_setter_createBy_works() {
        BaseEntity entity = new BaseEntity();
        entity.setCreateBy("user001");
        assertThat(entity.getCreateBy()).isEqualTo("user001");
    }

    @Test
    void getter_setter_createByName_works() {
        BaseEntity entity = new BaseEntity();
        entity.setCreateByName("张三");
        assertThat(entity.getCreateByName()).isEqualTo("张三");
    }

    @Test
    void getter_setter_createTime_works() {
        BaseEntity entity = new BaseEntity();
        Timestamp now = new Timestamp(System.currentTimeMillis());
        entity.setCreateTime(now);
        assertThat(entity.getCreateTime()).isEqualTo(now);
    }

    @Test
    void getter_setter_updateBy_works() {
        BaseEntity entity = new BaseEntity();
        entity.setUpdateBy("user002");
        assertThat(entity.getUpdateBy()).isEqualTo("user002");
    }

    @Test
    void getter_setter_updateByName_works() {
        BaseEntity entity = new BaseEntity();
        entity.setUpdateByName("李四");
        assertThat(entity.getUpdateByName()).isEqualTo("李四");
    }

    @Test
    void getter_setter_updateTime_works() {
        BaseEntity entity = new BaseEntity();
        Timestamp now = new Timestamp(System.currentTimeMillis());
        entity.setUpdateTime(now);
        assertThat(entity.getUpdateTime()).isEqualTo(now);
    }

    @Test
    void getter_setter_reversion_works() {
        BaseEntity entity = new BaseEntity();
        entity.setReversion(5L);
        assertThat(entity.getReversion()).isEqualTo(5L);
    }

    @Test
    void deleted_defaultValue_isZero() {
        BaseEntity entity = new BaseEntity();
        assertThat(entity.getDeleted()).isZero();
    }

    @Test
    void getter_setter_deleted_works() {
        BaseEntity entity = new BaseEntity();
        entity.setDeleted(1L);
        assertThat(entity.getDeleted()).isEqualTo(1L);
    }

    @Test
    void allFields_writableAndReadable() {
        BaseEntity entity = new BaseEntity();
        Timestamp ts = new Timestamp(1700000000000L);

        entity.setId(1L);
        entity.setCreateBy("creator");
        entity.setCreateByName("Creator Name");
        entity.setCreateTime(ts);
        entity.setUpdateBy("updater");
        entity.setUpdateByName("Updater Name");
        entity.setUpdateTime(ts);
        entity.setReversion(3L);
        entity.setDeleted(1L);

        assertThat(entity.getId()).isEqualTo(1L);
        assertThat(entity.getCreateBy()).isEqualTo("creator");
        assertThat(entity.getCreateByName()).isEqualTo("Creator Name");
        assertThat(entity.getCreateTime()).isEqualTo(ts);
        assertThat(entity.getUpdateBy()).isEqualTo("updater");
        assertThat(entity.getUpdateByName()).isEqualTo("Updater Name");
        assertThat(entity.getUpdateTime()).isEqualTo(ts);
        assertThat(entity.getReversion()).isEqualTo(3L);
        assertThat(entity.getDeleted()).isEqualTo(1L);
    }
}
