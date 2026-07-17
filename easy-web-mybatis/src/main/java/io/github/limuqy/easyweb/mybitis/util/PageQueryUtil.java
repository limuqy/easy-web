package io.github.limuqy.easyweb.mybitis.util;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.AbstractWrapper;
import io.github.limuqy.easyweb.core.annotation.RowId;
import io.github.limuqy.easyweb.core.exception.RowIdException;
import io.github.limuqy.easyweb.core.util.*;
import io.github.limuqy.easyweb.mybitis.annotation.QueryField;
import io.github.limuqy.easyweb.mybitis.annotation.QueryFieldsFrom;
import io.github.limuqy.easyweb.mybitis.base.QueryCondition;
import io.github.limuqy.easyweb.mybitis.base.QueryParam;
import io.github.limuqy.easyweb.mybitis.base.QueryRequest;
import io.github.limuqy.easyweb.mybitis.base.SortParam;
import io.github.limuqy.easyweb.mybitis.config.QueryProperties;
import io.github.limuqy.easyweb.mybitis.constant.ConditionConst;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 分页查询工具类，将前端查询请求转换为 MyBatis-Plus 查询条件。
 *
 * <h3>查询条件构建规则</h3>
 * <p>查询条件支持两种形式：</p>
 * <ul>
 *   <li><b>简单参数 (params)</b>：每个 {@link QueryParam} 指定字段名(name)、操作符(op)、值(value/values)，直接转换为 wrapper 条件</li>
 *   <li><b>复合条件 (conditions)</b>：支持 AND/OR 嵌套的 {@link QueryCondition} 树，实现复杂的条件组合</li>
 * </ul>
 *
 * <h3>支持的操作符</h3>
 * <table border="1">
 *   <tr><th>操作符</th><th>常量</th><th>含义</th></tr>
 *   <tr><td>eq</td><td>{@link ConditionConst#EQ}</td><td>等于</td></tr>
 *   <tr><td>ne</td><td>{@link ConditionConst#NE}</td><td>不等于</td></tr>
 *   <tr><td>lk</td><td>{@link ConditionConst#LK}</td><td>模糊匹配 (LIKE %value%)</td></tr>
 *   <tr><td>llk</td><td>{@link ConditionConst#LLK}</td><td>左模糊 (%value)</td></tr>
 *   <tr><td>rlk</td><td>{@link ConditionConst#RLK}</td><td>右模糊 (value%)</td></tr>
 *   <tr><td>nc</td><td>{@link ConditionConst#NC}</td><td>不包含 (NOT LIKE)</td></tr>
 *   <tr><td>in</td><td>{@link ConditionConst#IN}</td><td>在集合中</td></tr>
 *   <tr><td>nin</td><td>{@link ConditionConst#NIN}</td><td>不在集合中</td></tr>
 *   <tr><td>gt/ge/lt/le</td><td>{@link ConditionConst#GT}/{@link ConditionConst#GE}/{@link ConditionConst#LT}/{@link ConditionConst#LE}</td><td>大于/大于等于/小于/小于等于</td></tr>
 *   <tr><td>bt/nbt</td><td>{@link ConditionConst#BT}/{@link ConditionConst#NBT}</td><td>区间/不在区间</td></tr>
 *   <tr><td>nu/nn</td><td>{@link ConditionConst#NU}/{@link ConditionConst#NN}</td><td>IS NULL / IS NOT NULL</td></tr>
 *   <tr><td>or_rlk</td><td>{@link ConditionConst#OR_RLK}</td><td>多路径 OR LIKE（树形结构路径匹配）</td></tr>
 *   <tr><td>or_lk</td><td>{@link ConditionConst#OR_LK}</td><td>多值 OR LIKE</td></tr>
 * </table>
 *
 * <h3>字段名校验</h3>
 * <p>默认进行正则校验（只允许 [a-zA-Z0-9_]）。开启严格模式后，字段必须在 entity 字段
 * + {@link QueryField} / {@link QueryFieldsFrom} 注解白名单内。</p>
 * <pre>
 * easy-web:
 *   query:
 *     strict-field-check: true
 * </pre>
 *
 * <h3>RowId 自动解密</h3>
 * <p>标记了 {@link RowId} 注解的字段，查询时会自动调用 {@link RowIdUtil#decryptRowId} 解密。</p>
 *
 * @author limuqy
 * @see QueryParam
 * @see QueryCondition
 * @see QueryRequest
 * @since 1.0.0
 */
public class PageQueryUtil {

    private static final Logger logger = LoggerFactory.getLogger(PageQueryUtil.class);

    private static final String QUERY_PARAM_MESSAGE = "queryParam ==> {} {} {}";

    private static final Pattern FIELD_NAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_]+$");

    private static volatile QueryProperties queryProperties;

    private static final ConcurrentHashMap<Class<?>, Set<String>> EXTRA_FIELDS_CACHE = new ConcurrentHashMap<>();

    private PageQueryUtil() {
    }

    /**
     * 设置查询配置（由 {@code MybatisPlusConfiguration} 注入）。
     *
     * @param queryProperties 查询配置，含 strict-field-check 等
     */
    public static void setQueryProperties(QueryProperties queryProperties) {
        PageQueryUtil.queryProperties = queryProperties;
    }

    /**
     * 将 QueryRequest 的 params 和 conditions 转换为 wrapper 查询条件。
     *
     * @param queryRequest 查询请求，含 params（简单参数）和 conditions（复合条件）
     * @param wrapper      MyBatis-Plus 条件构造器
     */
    public static void doSimpleWrapper(QueryRequest queryRequest, AbstractWrapper<?, String, ?> wrapper) {
        Class<?> clazz = wrapper.getEntityClass();
        List<Field> list = BeanUtil.getEntityClassField(clazz);
        doParamsWrapper(queryRequest.getParams(), wrapper, list, clazz);
        if (CollectionUtil.isNotEmpty(queryRequest.getConditions())) {
            String log = doConditionsWrapper(queryRequest.getConditions(), wrapper, list, clazz, false);
            logger.debug(log);
        }
    }

    private static void doParamsWrapper(List<QueryParam> params, AbstractWrapper<?, String, ?> wrapper, List<Field> list, Class<?> clazz) {
        for (QueryParam queryParam : params) {
            paramLogger(queryParam);
            parseParamWrapper(queryParam, wrapper, list, clazz);
        }
    }

    private static void parseParamWrapper(QueryParam queryParam, AbstractWrapper<?, String, ?> wrapper, List<Field> list, Class<?> clazz) {
        String fieldName = StringUtil.upper2Underline(queryParam.getName());
        Field field = list.stream()
                .filter(f -> StringUtil.upper2Underline(f.getName()).equals(fieldName))
                .findFirst()
                .orElse(null);
        // 正则校验数据库字段规范：字段名只能包含字母、数字和下划线
        if (!FIELD_NAME_PATTERN.matcher(fieldName).matches()) {
            throw new IllegalArgumentException("字段不规范：" + queryParam.getName());
        }
        // 严格模式：校验字段是否在白名单中
        validateFieldName(fieldName, field, queryParam.getName(), clazz);
        String value1 = queryParam.getValue();
        boolean value1NoneBlank = StringUtil.isNotBlank(value1);
        if (StringUtil.isBlank(queryParam.getOp())) {
            queryParam.setOp(ConditionConst.EQ);
        }
        switch (queryParam.getOp()) {
            case ConditionConst.EQ:
                wrapper.eq(value1NoneBlank, fieldName, getValue(value1, field, clazz));
                break;
            case ConditionConst.NE:
                wrapper.ne(value1NoneBlank, fieldName, getValue(value1, field, clazz));
                break;
            case ConditionConst.LK:
                wrapper.like(value1NoneBlank, fieldName, getValue(escapeSpecialChar(value1), field, clazz));
                break;
            case ConditionConst.LLK:
                wrapper.likeLeft(value1NoneBlank, fieldName, getValue(escapeSpecialChar(value1), field, clazz));
                break;
            case ConditionConst.RLK:
                wrapper.likeRight(value1NoneBlank, fieldName, getValue(escapeSpecialChar(value1), field, clazz));
                break;
            case ConditionConst.NC:
                wrapper.notLike(value1NoneBlank, fieldName, getValue(escapeSpecialChar(value1), field, clazz));
                break;
            case ConditionConst.NEL:
                wrapper.notLikeLeft(value1NoneBlank, fieldName, getValue(value1, field, clazz));
                break;
            case ConditionConst.NBL:
                wrapper.notLikeRight(value1NoneBlank, fieldName, getValue(value1, field, clazz));
                break;
            case ConditionConst.IN:
                wrapper.in(CollectionUtil.isAllNotEmpty(queryParam.getValues()), fieldName, queryParam.getValues().stream().map(v -> getValue(v, field, clazz)).collect(Collectors.toList()));
                break;
            case ConditionConst.NIN:
                wrapper.notIn(CollectionUtil.isAllNotEmpty(queryParam.getValues()), fieldName, queryParam.getValues().stream().map(v -> getValue(v, field, clazz)).collect(Collectors.toList()));
                break;
            case ConditionConst.GT:
                wrapper.gt(value1NoneBlank, fieldName, getValue(value1, field, clazz));
                break;
            case ConditionConst.GE:
                wrapper.ge(value1NoneBlank, fieldName, getValue(value1, field, clazz));
                break;
            case ConditionConst.LT:
                wrapper.lt(value1NoneBlank, fieldName, getValue(value1, field, clazz));
                break;
            case ConditionConst.LE:
                wrapper.le(value1NoneBlank, fieldName, getValue(value1, field, clazz));
                break;
            case ConditionConst.BT:
                if (CollectionUtil.isAllNotEmpty(queryParam.getValues()) && queryParam.getValues().size() == 2) {
                    wrapper.between(fieldName,
                            getValue(queryParam.getValues().get(0), field, clazz),
                            getValue(queryParam.getValues().get(1), field, clazz));
                }
                break;
            case ConditionConst.NBT:
                if (CollectionUtil.isAllNotEmpty(queryParam.getValues()) && queryParam.getValues().size() == 2) {
                    wrapper.notBetween(fieldName,
                            getValue(queryParam.getValues().get(0), field, clazz),
                            getValue(queryParam.getValues().get(1), field, clazz));
                }
                break;
            case ConditionConst.NU:
                wrapper.isNull(fieldName);
                break;
            case ConditionConst.NN:
                wrapper.isNotNull(fieldName);
                break;
            case ConditionConst.OR_RLK:
                // 查询全路径下的子类数据时，做特殊处理，进行或查询
                List<String> orLikeRightList = getValue(queryParam.getValues(), field, clazz);
                if (CollUtil.isNotEmpty(orLikeRightList)) {
                    wrapper.and(consumer -> orLikeRightList.forEach(fullCodes -> consumer.or().likeRight(fieldName, fullCodes)));
                }
                break;
            case ConditionConst.OR_LK:
                // 查询全路径下的子类数据时，做特殊处理，进行或查询
                List<String> roLikeList = getValue(queryParam.getValues(), field, clazz);
                if (CollUtil.isNotEmpty(roLikeList)) {
                    wrapper.and(consumer -> roLikeList.forEach(fullCodes -> consumer.or().like(fieldName, fullCodes)));
                }
                break;
            default:
                break;
        }
    }

    private static String doConditionsWrapper(List<QueryCondition> conditions, AbstractWrapper<?, String, ?> wrapper, List<Field> list, Class<?> clazz, boolean isOr) {
        List<String> logs = new ArrayList<>();
        for (QueryCondition condition : conditions) {
            if (!condition.isCollection()) {
                if (isOr) {
                    wrapper.or();
                }
                boolean isValues = ConditionConst.IN.equals(condition.getOp()) || ConditionConst.BT.equals(condition.getOp()) || ConditionConst.NBT.equals(condition.getOp());
                logs.add(String.format("{%s %s %s}", condition.getName(), condition.getOp(), isValues ? condition.getValues() : condition.getValue()));
                parseParamWrapper(condition, wrapper, list, clazz);
                continue;
            }
            if (isOr) {
                wrapper.or(consumer -> {
                    String log = doConditionsWrapper(condition.getConditions(), consumer, list, clazz, condition.isOr());
                    logs.add(log);
                });
            } else {
                wrapper.and(consumer -> {
                    String log = doConditionsWrapper(condition.getConditions(), consumer, list, clazz, condition.isOr());
                    logs.add(log);
                });
            }
        }
        return String.join(String.format(" %s ", isOr ? "OR" : "AND"), logs);
    }

    private static void paramLogger(QueryParam queryParam) {
        boolean isValues = ConditionConst.IN.equals(queryParam.getOp()) || ConditionConst.BT.equals(queryParam.getOp()) || ConditionConst.NBT.equals(queryParam.getOp());
        logger.debug(QUERY_PARAM_MESSAGE, queryParam.getName(), queryParam.getOp(), isValues ? queryParam.getValues() : queryParam.getValue());
    }

    /**
     * 将 QueryRequest 的排序参数转换为 wrapper 的 orderBy 条件。
     *
     * @param queryRequest 查询请求，含 sorts 排序参数
     * @param wrapper      MyBatis-Plus 条件构造器
     */
    public static void doSortWrapper(QueryRequest queryRequest, AbstractWrapper<?, String, ?> wrapper) {
        if (CollectionUtil.isAllEmpty(queryRequest.getSorts())) {
            return;
        }
        Class<?> clazz = wrapper.getEntityClass();
        List<Field> list = BeanUtil.getEntityClassField(clazz);
        for (SortParam sort : queryRequest.getSorts()) {
            String fieldName = StringUtil.upper2Underline(sort.getName());
            Field field = list.stream()
                    .filter(f -> StringUtil.upper2Underline(f.getName()).equals(fieldName))
                    .findFirst()
                    .orElse(null);
            if (field == null) {
                validateFieldName(fieldName, null, sort.getName(), clazz);
            }
            wrapper.orderBy(true, sort.isAsc(), fieldName);
        }
    }

    /**
     * 将字符串值转换为字段对应类型，自动处理 {@link RowId} 注解的解密。
     * <p>转换逻辑：</p>
     * <ol>
     *   <li>value 为空 → 返回 null</li>
     *   <li>field 为 null → 返回原始字符串</li>
     *   <li>field 有 @RowId 注解且未禁用 → 调用 {@link RowIdUtil#decryptRowId} 解密</li>
     *   <li>field 是集合类型 → 转换泛型参数</li>
     *   <li>其他 → 调用 {@link TypeUtil#convert} 按字段类型转换</li>
     * </ol>
     *
     * @param value 原始字符串值
     * @param field 目标字段（可为 null）
     * @param clazz 实体类
     * @return 转换/解密后的值，value 为空返回 null
     */
    public static Object getValue(String value, Field field, Class<?> clazz) {
        if (StringUtil.isBlank(value)) {
            return null;
        }
        if (field == null) {
            return value;
        }
        if (!RowIdUtil.isDisable()) {
            RowId rowId = field.getAnnotation(RowId.class);
            if (rowId != null) {
                try {
                    return RowIdUtil.decryptRowId(value, RowIdUtil.getEntityTableName(rowId, clazz));
                } catch (RowIdException e) {
                    e.mappingErr(String.format("QueryRequest.param.%s", field.getName()), clazz, field.getName());
                    throw e;
                }
            }
        }
        if (Collection.class.isAssignableFrom(field.getType())) {
            return TypeUtil.convert(value, cn.hutool.core.util.TypeUtil.getClass(cn.hutool.core.util.TypeUtil.getTypeArgument(field.getGenericType(), 0)));
        }
        return TypeUtil.convert(value, field.getType());
    }

    private static List<String> getValue(List<String> values, Field field, Class<?> clazz) {
        List<String> valueList = new ArrayList<>(10);
        for (String value1 : values) {
            Object value = getValue(value1, field, clazz);
            if (Objects.isNull(value)) {
                continue;
            }
            valueList.add(value1);
        }
        return valueList;
    }

    /**
     * 使用like时，进行value转义
     *
     * @param value like值
     * @return 转义后的值
     */
    public static String escapeSpecialChar(String value) {
        if (StringUtil.isBlank(value)) {
            return value;
        }
        value = value.replace("\\", "\\\\");
        value = value.replace("%", "\\%");
        value = value.replace("_", "\\_");
        value = value.replace("/", "\\/");
        return value;
    }

    /**
     * 严格模式下校验字段名是否在白名单中。
     * 白名单 = entity 自身字段 + @QueryField 额外字段 + @QueryFieldsFrom 引入类的字段。
     */
    private static void validateFieldName(String fieldName, Field field, String paramName, Class<?> clazz) {
        // entity 字段已匹配，直接通过
        if (field != null) {
            return;
        }
        // 未开启严格模式，宽松放行
        if (queryProperties == null || !queryProperties.isStrictFieldCheck()) {
            return;
        }
        // 检查额外白名单
        if (isExtraFieldAllowed(fieldName, clazz)) {
            return;
        }
        throw new IllegalArgumentException("字段不在查询白名单中：" + paramName);
    }

    /**
     * 检查字段名是否在 @QueryField 或 @QueryFieldsFrom 注解声明的额外白名单中。
     */
    private static boolean isExtraFieldAllowed(String fieldName, Class<?> clazz) {
        // 收集额外字段名（均为 snake_case）
        Set<String> extraFields = getExtraFieldNames(clazz);
        return extraFields.contains(fieldName);
    }

    /**
     * 从 @QueryField 和 @QueryFieldsFrom 注解中提取额外白名单字段（snake_case 形式）。
     */
    private static Set<String> getExtraFieldNames(Class<?> clazz) {
        return EXTRA_FIELDS_CACHE.computeIfAbsent(clazz, k -> {
            Set<String> extraFields = new LinkedHashSet<>();
            // @QueryField 额外字段（camelCase -> snake_case）
            QueryField[] queryFields = k.getAnnotationsByType(QueryField.class);
            for (QueryField qf : queryFields) {
                extraFields.add(StringUtil.upper2Underline(qf.value()));
            }
            // @QueryFieldsFrom 批量引入类字段
            QueryFieldsFrom[] fieldsFromList = k.getAnnotationsByType(QueryFieldsFrom.class);
            for (QueryFieldsFrom qff : fieldsFromList) {
                Class<?> fromClass = qff.value();
                Field[] fromFields = fromClass.getDeclaredFields();
                for (Field fromField : fromFields) {
                    extraFields.add(StringUtil.upper2Underline(fromField.getName()));
                }
            }
            return Collections.unmodifiableSet(extraFields);
        });
    }

}
