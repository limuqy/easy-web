# 快速开始

## 添加依赖

引入对应 Spring Boot 版本的 starter，同时需要自行添加数据库驱动（如 MySQL）。

### Maven

```xml
<!-- Spring Boot 2 -->
<dependency>
    <groupId>io.github.limuqy</groupId>
    <artifactId>easy-web-spring-boot2-starter</artifactId>
    <version>${latest version}</version>
</dependency>

<!-- Spring Boot 3 -->
<dependency>
    <groupId>io.github.limuqy</groupId>
    <artifactId>easy-web-spring-boot3-starter</artifactId>
    <version>${latest version}</version>
</dependency>
```

### Gradle

```gradle
// Spring Boot 2
implementation 'io.github.limuqy:easy-web-spring-boot2-starter:${latest version}'

// Spring Boot 3
implementation 'io.github.limuqy:easy-web-spring-boot3-starter:${latest version}'
```

---

## 第 1 步：创建数据表

```sql
CREATE TABLE test_data
(
    id             BIGINT AUTO_INCREMENT,
    create_by      VARCHAR(255)   NULL COMMENT '创建人',
    create_by_name VARCHAR(255)   NULL COMMENT '创建人姓名',
    create_time    TIMESTAMP      NULL COMMENT '创建时间',
    update_by      VARCHAR(255)   NULL COMMENT '更新人',
    update_by_name VARCHAR(255)   NULL COMMENT '更新人姓名',
    update_time    TIMESTAMP      NULL COMMENT '更新时间',
    reversion      BIGINT         NULL COMMENT '版本号',
    deleted        BIGINT DEFAULT 0 NULL COMMENT '是否删除（>0 为删除）',
    code           VARCHAR(255)   NULL COMMENT '编码',
    name           VARCHAR(255)   NULL COMMENT '名称',
    CONSTRAINT t_test_data_pk PRIMARY KEY (id)
);
```

> 提示：审计字段（`create_by`、`update_time`、`deleted` 等）由 `BaseEntity` 自动填充，建表时保持一致即可。

---

## 第 2 步：创建实体类

```java
@Getter
@Setter
@TableName("test_data")
public class TestDataEntity extends BaseEntity {
    @ExcelProperty("编码")
    private String code;

    @ExcelProperty("姓名")
    private String name;
}
```

```java
@Getter
@Setter
public class TestDataVO extends TestDataEntity {
    @ExcelProperty("姓名(编码)")
    private String codeAndName;
}
```

```java
@Getter
@Setter
public class TestDataDTO extends TestDataEntity {
}
```

> `BaseEntity` 内置了 `id`、`createBy`、`updateBy`、`reversion`、`deleted` 等通用字段，无需重复定义。

---

## 第 3 步：创建 Mapper

```java
package io.github.limuqy.demo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.github.limuqy.demo.model.entity.TestDataEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TestDataMapper extends BaseMapper<TestDataEntity> {
}
```

---

## 第 4 步：创建 Service

```java
public interface TestDataService extends BaseService<TestDataEntity> {

    void export(PageRequest data, HttpServletResponse response);

    TestDataVO details(Long id);

    void saveData(TestDataDTO data);
}
```

```java
@Service
@RequiredArgsConstructor
@Slf4j
public class TestDataServiceImpl
        extends BaseServiceImpl<TestDataMapper, TestDataEntity>
        implements TestDataService {

    @Override
    public void export(PageRequest data, HttpServletResponse response) {
        QueryExport.build(data.doSimpleWrapper(this.entityClass), TestDataVO.class)
                .out(response, "测试导出")
                .query(this::list)
                .map(list -> BeanUtil.copyToList(list, TestDataVO.class))
                .apply(list -> {
                    list.forEach(item ->
                        item.setCodeAndName(String.format("%s-%s", item.getCode(), item.getName())));
                    return list;
                })
                .doExport();
    }

    @Override
    public TestDataVO details(Long id) {
        if (ObjectUtil.isNull(id)) {
            throw new BusinessException("Id 不能为空！");
        }
        TestDataVO data = BeanUtil.toBean(getById(id), TestDataVO.class);
        data.setCodeAndName(String.format("%s-%s", data.getCode(), data.getName()));
        log.debug("查询详情：{}", JsonUtil.toJSONString(data));
        return data;
    }

    @Override
    public void saveData(TestDataDTO data) {
        log.debug("保存数据：{}", JsonUtil.toJSONString(data));
        saveOrUpdate(data);
    }
}
```

---

## 第 5 步：创建 Controller

```java
@Slf4j
@RestController
@RequestMapping("/test")
@RequiredArgsConstructor
public class TestDataController {
    private final TestDataService testDataService;

    @PostMapping("/page")
    public RestResponse<PageResult<TestDataVO>> pageQuery(@RequestBody PageRequest data) {
        return RestResponse.ok(testDataService.pageQuery(data, TestDataVO.class));
    }

    @PostMapping("/export")
    public void export(@RequestBody PageRequest data, HttpServletResponse response) {
        testDataService.export(data, response);
    }

    @PostMapping("/save")
    public RestResponse<?> saveData(@RequestBody TestDataDTO data) {
        testDataService.saveData(data);
        return RestResponse.ok(data);
    }

    @GetMapping("/details")
    public RestResponse<TestDataVO> details(@RequestParam Long id) {
        return RestResponse.ok(testDataService.details(id));
    }

    @PostMapping("/batch/delete")
    public RestResponse<?> batchDelete(@RequestBody List<Long> ids) {
        testDataService.removeBatchByIds(ids);
        return RestResponse.ok();
    }
}
```

---

## 第 6 步：调用接口

### 分页查询

```http
POST http://localhost:8080/test/page
Content-Type: application/json
```

请求体：

```json
{
  "page": 1,
  "limit": 10,
  "params": [
    {
      "name": "name",
      "value": "巴拉",
      "op": "like"
    }
  ]
}
```

响应示例：

```json
{
  "code": 200,
  "data": {
    "total": 1,
    "table": [
      {
        "id": 2,
        "code": "test2",
        "name": "巴拉2",
        "createTime": 1754470948000
      }
    ]
  }
}
```

### 查询条件（`params[].op`）

| 操作符 | 说明 | 备注 |
|--------|------|------|
| `eq` | 等于 | |
| `ne` | 不等于 | |
| `like` | 模糊查询 | |
| `in` | 多值匹配 | 使用 `values` 字段 |
| `notIn` | 不包含 | 使用 `values` 字段 |
| `gt` | 大于 | |
| `ge` | 大于等于 | |
| `lt` | 小于 | |
| `le` | 小于等于 | |
| `between` | 区间查询 | `values[0]` 和 `values[1]` |
| `isNull` | 为空 | |
| `isNotNull` | 不为空 | |

---

## 更多功能

- Excel 导出高级用法（多线程、自定义列、流式写入）→ [使用指南](./guide.md)
- 缓存工具（字典缓存、Redis 集成）→ [使用指南](./guide.md)
- 异常处理与统一响应 → [使用指南](./guide.md)
