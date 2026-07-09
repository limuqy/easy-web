package io.github.limuqy.easyweb.core.util;

import cn.hutool.core.util.CharsetUtil;
import cn.hutool.crypto.SmUtil;
import cn.hutool.crypto.digest.MD5;
import cn.hutool.crypto.symmetric.SymmetricCrypto;
import com.baomidou.mybatisplus.annotation.TableName;
import io.github.limuqy.easyweb.core.annotation.RowId;
import io.github.limuqy.easyweb.core.annotation.RowIdEntity;
import io.github.limuqy.easyweb.core.config.EasyWebProperties;
import io.github.limuqy.easyweb.core.config.RowIdProperties;
import io.github.limuqy.easyweb.core.exception.RowIdException;
import io.github.limuqy.easyweb.model.mybatis.BaseEntity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 行ID加密工具类，用于对数据库主键ID进行加密和解密。
 *
 * <h3>加密算法</h3>
 * <p>采用 SM4（国密对称加密）算法，密钥由 MD5(secret + 表名) 派生，
 * 密文以 64 进制编码输出，每张表使用独立密钥（由表名区分）。</p>
 *
 * <h3>使用场景</h3>
 * <ul>
 *   <li><b>ID 加密输出</b>：通过 {@link #encryptRowId(Number)} 或 {@link #encryptRowId(Number, String)} 将数据库自增ID加密为字符串，返回给前端，防止暴露真实ID</li>
 *   <li><b>ID 解密</b>：通过 {@link #decryptRowId(String)} 或 {@link #decryptRowId(String, String)} 将前端传入的加密rowId还原为原始Long型ID</li>
 *   <li><b>批量解密</b>：通过 {@link #decryptRowIdList(List, Class)} 批量解密rowId列表</li>
 * </ul>
 *
 * <h3>配置方式</h3>
 * <pre>
 * easy-web:
 *   row-id:
 *     secret: "your-secret-key"   # 必填，加密密钥
 *     decrypt-number: false       # 可选，是否启用纯数字解密模式
 * </pre>
 * 未配置 secret 时，{@link #isDisable()} 返回 true，加密功能不生效，ID 将明文传输。
 *
 * <h3>线程安全</h3>
 * <p>使用 volatile + synchronized 双重检查锁保证 secret 和 decryptNumber 的懒加载线程安全，
 * SM4 实例缓存使用 ConcurrentHashMap。</p>
 *
 * @author limuqy
 * @see io.github.limuqy.easyweb.core.annotation.RowId
 * @see io.github.limuqy.easyweb.core.annotation.RowIdEntity
 * @since 1.0.0
 */
@Slf4j
public class RowIdUtil {
    private static final Map<String, SymmetricCrypto> sm4Map = new ConcurrentHashMap<>();
    private static volatile String secret;
    private static volatile Boolean decryptNumber;
    private static final Object LOCK = new Object();

    private static String getSecret() {
        if (Objects.isNull(secret)) {
            synchronized (LOCK) {
                if (Objects.isNull(secret)) {
                    try {
                        EasyWebProperties easyWebProperties = SpringUtil.getBean(EasyWebProperties.class);
                        if (Objects.nonNull(easyWebProperties) && Objects.nonNull(easyWebProperties.getRowId())) {
                            RowIdProperties rowId = easyWebProperties.getRowId();
                            secret = rowId.getSecret();
                        }
                    } catch (Exception e) {
                        // Not in a Spring context, secret stays null
                        log.debug("Failed to get EasyWebProperties from Spring context", e);
                    }
                }
            }
        }
        return secret;
    }

    /**
     * 检查 RowId 加密是否已禁用。
     *
     * @return true 表示加密已禁用（secret 未配置），调用方应跳过加密/解密，直接传递原始ID
     */
    public static boolean isDisable() {
        boolean disabled = StringUtil.isEmpty(getSecret());
        if (disabled) {
            log.warn("RowId 加密密钥未配置 (easy-web.row-id.secret)，ID 将以明文传输。"
                    + "生产环境请务必配置密钥以保护数据安全。");
        }
        return disabled;
    }

    /**
     * 检查是否启用了纯数字解密模式。
     * <p>开启后，对于长度 ≤ 13 的纯数字 rowId 直接解析为 Long 而不进行 SM4 解密。</p>
     *
     * @return true 表示启用了纯数字解密模式
     */
    public static boolean isDecryptNumber() {
        if (Objects.isNull(decryptNumber)) {
            synchronized (LOCK) {
                if (Objects.isNull(decryptNumber)) {
                    try {
                        EasyWebProperties easyWebProperties = SpringUtil.getBean(EasyWebProperties.class);
                        if (Objects.nonNull(easyWebProperties) && Objects.nonNull(easyWebProperties.getRowId())) {
                            RowIdProperties rowId = easyWebProperties.getRowId();
                            Boolean configValue = rowId.getDecryptNumber();
                            decryptNumber = configValue != null ? configValue : false;
                        } else {
                            decryptNumber = false;
                        }
                    } catch (Exception e) {
                        decryptNumber = false;
                    }
                }
            }
        }
        return decryptNumber;
    }

    private static SymmetricCrypto getSm4(String tableName) {
        tableName = tableName.toUpperCase();
        SymmetricCrypto symmetricCrypto = sm4Map.get(tableName);
        if (symmetricCrypto == null) {
            byte[] key = MD5.create().digest(getSecret() + tableName, CharsetUtil.CHARSET_UTF_8);
            symmetricCrypto = SmUtil.sm4(key);
            sm4Map.put(tableName, symmetricCrypto);
        }
        return symmetricCrypto;
    }

    private static String getTableName(Class<?> clazz) {
        String tableName = "";
        if (clazz != null && !clazz.equals(Object.class)) {
            TableName clazzAnnotation = clazz.getAnnotation(TableName.class);
            if (Objects.isNull(clazzAnnotation)) {
                RowIdEntity rowIdEntityAnnotation = clazz.getAnnotation(RowIdEntity.class);
                if (Objects.nonNull(rowIdEntityAnnotation)) {
                    tableName = rowIdEntityAnnotation.tableName();
                }
            } else {
                tableName = clazzAnnotation.value();
            }
            if (StringUtil.isEmpty(tableName) && clazz.getSuperclass() != Object.class && clazz.getSuperclass() != BaseEntity.class) {
                tableName = getTableName(clazz.getSuperclass());
            }
            if (StringUtil.isEmpty(tableName)) {
                tableName = clazz.getName();
            }
            return tableName;
        }
        return tableName;
    }

    /**
     * 使用空表名加密数字ID（便捷方法）。
     *
     * @param id 原始数字ID
     * @return 加密后的 64 进制字符串，id 为 null 时返回 null
     */
    public static String encryptRowId(Number id) {
        return encryptRowId(id, "");
    }

    /**
     * 根据实体 Class 自动解析表名后加密数字ID。
     * <p>表名解析优先级：{@code @RowIdEntity.tableName()} > {@code @TableName.value()} > 类名。</p>
     *
     * @param id    原始数字ID
     * @param clazz 实体类，通过 {@link com.baomidou.mybatisplus.annotation.TableName} 或
     *              {@link io.github.limuqy.easyweb.core.annotation.RowIdEntity} 注解获取表名
     * @return 加密后的字符串
     */
    public static String encryptRowId(Number id, Class<?> clazz) {
        return encryptRowId(id, getTableName(clazz));
    }

    /**
     * 使用指定表名对数字ID进行 SM4 + 64 进制编码加密。
     * <p>每张表使用独立密钥（由 MD5(secret + 表名) 派生），避免一张表密钥泄漏后影响其他表。</p>
     *
     * @param id        原始数字ID
     * @param tableName 表名，用于派生该表专属的 SM4 密钥
     * @return 加密后的 64 进制字符串，id 为 null 时返回 null
     */
    public static String encryptRowId(Number id, String tableName) {
        if (id == null || isDisable()) {
            return null;
        }
        // 64进制加密
        String text = ConversionUtil.encode(id.longValue());
        String encrypted = getSm4(tableName).encryptHex(text, CharsetUtil.CHARSET_UTF_8);
        log.debug("RowId 加密成功, id={}, tableName={}", id, tableName);
        return encrypted;
    }

    /**
     * 使用空表名解密 rowId（便捷方法）。
     *
     * @param value 加密的 rowId 字符串
     * @return 解密后的原始 Long 型 ID，value 为空时返回 null
     * @throws RowIdException 解密失败时抛出
     */
    public static Long decryptRowId(String value) {
        return decryptRowId(value, "");
    }

    /**
     * 批量解密 rowId 列表。
     *
     * @param rowIdList 加密的 rowId 列表
     * @param clazz     实体类，用于确定表名
     * @return 解密后的 Long 型 ID 列表（顺序与输入一致）
     */
    public static List<Long> decryptRowIdList(List<String> rowIdList, Class<?> clazz) {
        String tableName = getTableName(clazz);
        List<Long> idList = new ArrayList<>();
        rowIdList.forEach(item -> idList.add(decryptRowId(item, tableName)));
        return idList;
    }

    /**
     * 根据实体 Class 自动解析表名后解密 rowId。
     *
     * @param rowId 加密的 rowId 字符串
     * @param clazz 实体类，用于确定表名
     * @return 解密后的 Long 型 ID
     * @throws RowIdException 解密失败时抛出
     */
    public static Long decryptRowId(String rowId, Class<?> clazz) {
        return decryptRowId(rowId, getTableName(clazz));
    }

    /**
     * 使用指定表名进行 SM4 + 64 进制解码解密。
     * <p>解密过程：SM4 解密 → 64进制解码 → Long。</p>
     *
     * @param rowId     加密的 rowId 字符串
     * @param tableName 表名，用于获取该表专属的 SM4 密钥
     * @return 解密后的 Long 型 ID，rowId 为空时返回 null
     * @throws RowIdException SM4 解密失败（NOT_ACCEPTABLE）或解码异常（INTERNAL_SERVER_ERROR）
     */
    public static Long decryptRowId(String rowId, String tableName) {
        try {
            if (StringUtil.isBlank(rowId) || isDisable()) {
                return null;
            }
            // 这个会导致ID不安全
            if (rowId.length() <= 13 && NumberUtil.isNumber(rowId) && isDecryptNumber()) {
                log.info("RowId 纯数字解密模式, rowId={}, tableName={}", rowId, tableName);
                return Long.parseLong(rowId);
            }
            String decryptStr;
            try {
                decryptStr = getSm4(tableName).decryptStr(rowId, CharsetUtil.CHARSET_UTF_8);
            } catch (Exception e) {
                log.warn("RowId SM4 解密失败, rowId={}, tableName={}", rowId, tableName, e);
                throw new RowIdException(HttpStatus.NOT_ACCEPTABLE, "Id is illegal");
            }
            // 94进制解密
            return ConversionUtil.decode(decryptStr);
        } catch (Exception e) {
            if (e instanceof RowIdException) {
                throw e;
            }
            log.error("RowId 解码异常, rowId={}, tableName={}", rowId, tableName, e);
            throw new RowIdException(HttpStatus.INTERNAL_SERVER_ERROR, "ID decode fail！");
        }
    }

    /**
     * 根据注解解析实体对应的表名。
     * <p>优先级：{@code @RowId.tableName()} > {@code @RowIdEntity.tableName()} > {@code @TableName.value()} > 类名}。</p>
     *
     * @param rowId     {@link RowId} 注解实例
     * @param beanClazz 实体类
     * @return 解析出的表名
     */
    public static String getEntityTableName(RowId rowId, Class<?> beanClazz) {
        if (StringUtil.isNotEmpty(rowId.tableName())) {
            return rowId.tableName();
        }
        Class<?> clazz;
        if (rowId.value() == BaseEntity.class && beanClazz != null) {
            RowIdEntity annotation = beanClazz.getAnnotation(RowIdEntity.class);
            if (annotation != null && StringUtil.isNotEmpty(annotation.tableName())) {
                return annotation.tableName();
            }
            clazz = annotation != null ? annotation.value() : beanClazz;
        } else {
            clazz = rowId.value();
        }
        return getTableName(clazz);
    }

    /**
     * Test helper — resets all static state so tests don't interfere with each other.
     * Not for production use.
     */
    static void resetForTest() {
        sm4Map.clear();
        secret = null;
        decryptNumber = null;
    }
}
