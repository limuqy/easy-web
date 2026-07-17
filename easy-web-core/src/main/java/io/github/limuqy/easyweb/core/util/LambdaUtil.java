package io.github.limuqy.easyweb.core.util;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandleProxies;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.SerializedLambda;
import java.lang.reflect.Executable;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Lambda 工具类，扩展自 Hutool 的 LambdaUtil，提供从 Lambda 表达式/方法引用中提取字段名的能力。
 *
 * <h3>SFunction 原理</h3>
 * <p>Java 8+ 的 Lambda 表达式和方法引用（如 {@code Entity::getField}）在编译时，
 * 会在字节码中生成 {@code writeReplace} / {@code getImplMethodName} 等方法，
 * 通过 Java 的 {@link java.lang.invoke.SerializedLambda} 机制可以反序列化出原始的方法名。
 * 本类利用这一机制，将 getter/setter 方法名转换为 JavaBean 属性名（首字母小写）。</p>
 *
 * <h3>支持两种代理模式</h3>
 * <ul>
 *   <li><b>JDK Proxy</b>：MyBatis-Plus 默认模式，通过 {@link java.lang.invoke.MethodHandleProxies} 包装</li>
 *   <li><b>SerializedLambda</b>：通过 {@code writeReplace} 方法获取序列化的 Lambda 元信息</li>
 * </ul>
 *
 * <h3>使用示例</h3>
 * <pre>
 * // 获取字段名
 * String fieldName = LambdaUtil.getFieldName((SFunction&lt;UserEntity, Long&gt;) UserEntity::getId);
 * // fieldName = "id"
 * </pre>
 *
 * @author limuqy
 * @see cn.hutool.core.lang.func.LambdaUtil
 * @since 1.0.0
 */
public class LambdaUtil extends cn.hutool.core.lang.func.LambdaUtil {
    private static final Logger log = LoggerFactory.getLogger(LambdaUtil.class);

    private static final ConcurrentHashMap<Class<?>, Method> WRITE_REPLACE_CACHE = new ConcurrentHashMap<>();

    /**
     * 从 Lambda 表达式或 JDK Proxy 对象中提取字段名。
     * <p>支持两种输入：</p>
     * <ul>
     *   <li>{@link Proxy} — 通过 {@link MethodHandleProxies} 反射获取方法名</li>
     *   <li>普通 Lambda — 通过 {@code writeReplace} → {@link SerializedLambda} 获取方法名</li>
     * </ul>
     *
     * @param column Lambda 表达式对象或 Proxy
     * @return 字段名（camelCase），解析失败返回 null
     */
    public static String getFieldName(Object column) {
        if (column == null) {
            return null;
        }
        if (column instanceof Proxy) {
            MethodHandle dmh = MethodHandleProxies.wrapperInstanceTarget(column);
            Executable executable = MethodHandles.reflectAs(Executable.class, dmh);
            return methodToProperty(executable.getName());
        } else {
            try {
                Method method = WRITE_REPLACE_CACHE.computeIfAbsent(column.getClass(), k -> {
                    try {
                        Method m = k.getDeclaredMethod("writeReplace");
                        m.setAccessible(true);
                        return m;
                    } catch (NoSuchMethodException e) {
                        return null;
                    }
                });
                if (method == null) {
                    return null;
                }
                return methodToProperty(((SerializedLambda) method.invoke(column)).getImplMethodName());
            } catch (Throwable e) {
                log.warn("LambdaUtil getFieldName failed", e);
            }
        }
        return null;
    }

    /**
     * 将 getter/setter/is 方法名转换为 JavaBean 属性名（首字母小写）。
     * <p>例如：{@code getName} → {@code name}，{@code isAdmin} → {@code admin}。</p>
     *
     * @param name getter/setter 方法名
     * @return 首字母小写的属性名
     * @throws RuntimeException 方法名不以 get/set/is 开头时抛出
     */
    public static String methodToProperty(String name) {
        if (name.startsWith("is")) {
            name = name.substring(2);
        } else {
            if (!name.startsWith("get") && !name.startsWith("set")) {
                throw new RuntimeException("Error parsing property name '" + name + "'.  Didn't start with 'is', 'get' or 'set'.");
            }
            name = name.substring(3);
        }
        return StringUtil.getFirstLowerCaseString(name);
    }
}
