package io.github.limuqy.easyweb.mybitis.util;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.AbstractWrapper;
import io.github.limuqy.easyweb.core.annotation.RowId;
import io.github.limuqy.easyweb.core.exception.RowIdException;
import io.github.limuqy.easyweb.core.util.*;
import io.github.limuqy.easyweb.mybitis.base.QueryCondition;
import io.github.limuqy.easyweb.mybitis.base.QueryParam;
import io.github.limuqy.easyweb.mybitis.base.QueryRequest;
import io.github.limuqy.easyweb.mybitis.base.SortParam;
import io.github.limuqy.easyweb.mybitis.constant.ConditionConst;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class PageQueryUtil {

    private static final Logger logger = LoggerFactory.getLogger(PageQueryUtil.class);

    private static final String QUERY_PARAM_MESSAGE = "queryParam ==> {} {} {}";

    private PageQueryUtil() {
    }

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
        if (!Pattern.matches("^[a-zA-Z0-9_]+$", fieldName)) {
            throw new IllegalArgumentException("字段不规范：" + queryParam.getName());
        }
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

    public static void doSortWrapper(QueryRequest queryRequest, AbstractWrapper<?, String, ?> wrapper) {
        if (CollectionUtil.isAllEmpty(queryRequest.getSorts())) {
            return;
        }
        List<Field> list = BeanUtil.getEntityClassField(wrapper.getEntityClass());
        for (SortParam sort : queryRequest.getSorts()) {
            String fieldName = StringUtil.upper2Underline(sort.getName());
            Field field = list.stream()
                    .filter(f -> StringUtil.upper2Underline(f.getName()).equals(fieldName))
                    .findFirst()
                    .orElse(null);
            if (field == null) {
                continue;
            }
            wrapper.orderBy(true, sort.isAsc(), fieldName);
        }
    }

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

}
