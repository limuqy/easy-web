---
name: easy-web-conventions
description: >-
  easy-web 框架的项目编码规范与架构约定。在 easy-web 仓库中编写或修改 Java 代码、新增模块/API、
  使用 MyBatis-Plus/Excel 导出/缓存时自动遵循。Use when working in easy-web, adding features
  to easy-web modules, or when the user mentions easy-web, limuqy, BaseEntity, QueryExport.
---

# easy-web 项目规范

## 项目定位

easy-web 是 Spring Boot 2.x 下的 Java 8 工具库（Maven 多模块），面向 CRUD、分页查询、Excel 导出、缓存等常见 Web 场景。优先复用框架已有抽象，避免重复造轮子。

## 模块职责

| 模块 | 职责 |
|------|------|
| `easy-web-model` | 公共模型、`BaseEntity`、缓存/核心注解 |
| `easy-web-core` | 工具类、异常、批处理、Spring 扩展 |
| `easy-web-mybatis` | MyBatis-Plus 封装：`BaseService`、`PageRequest`、`RestResponse` |
| `easy-web-poi` | Excel 导入导出、Word docx 模板填充 |
| `easy-web-cache` | Redis 缓存模板与序列化 |

**注意**：包名 `io.github.limuqy.easyweb.mybitis` 为历史拼写，**不要**改为 `mybatis`。Excel 相关代码使用 `easy-web-poi` 下的 `io.github.limuqy.easyweb.poi` 包，而非已废弃的 `easy-web-excel`。

## 编码基础

- Java 8，`groupId`: `io.github.limuqy`
- Lombok：`@Getter` `@Setter` `@RequiredArgsConstructor` `@Slf4j`
- 注释与业务异常消息使用**中文**
- 空值判断、Bean 拷贝优先用框架工具类，不要直接引入 Hutool 同名 API 绕过封装

## 工具类（优先使用）

| 场景 | 类 |
|------|-----|
| 空值/非空校验 | `ObjectUtil`（`isNull` / `isEmpty(object, message)` 抛 `BusinessException`） |
| Bean 拷贝 | `BeanUtil.toBean` / `BeanUtil.copyToList` |
| JSON | `JsonUtil.toJSONString` |
| 字符串 | `StringUtil`（继承 Apache `StringUtils`） |
| 日期 | `DateUtil` |
| Lambda 字段名 | `LambdaUtil` |

## 实体与分层

### 数据库表

标准审计字段见 README：`create_by`、`create_by_name`、`create_time`、`update_by`、`update_by_name`、`update_time`、`reversion`（乐观锁）、`deleted`（逻辑删除，0 未删）。

### Java 模型

```java
@Getter @Setter
@TableName("test_data")
public class TestDataEntity extends BaseEntity {
    @ExcelProperty("编码")
    private String code;
}

@Getter @Setter
public class TestDataVO extends TestDataEntity { /* 展示字段 */ }

@Getter @Setter
public class TestDataDTO extends TestDataEntity { /* 入参 */ }
```

- **Entity**：映射表，继承 `io.github.limuqy.easyweb.model.mybatis.BaseEntity`
- **VO**：返回/导出，可继承 Entity 并追加展示字段
- **DTO**：入参，通常继承 Entity
- Excel 列用 `@ExcelProperty`；API 文档用 `@Schema`

### Service 层

```java
public interface XxxService extends BaseService<XxxEntity> { }

@Service
@RequiredArgsConstructor
@Slf4j
public class XxxServiceImpl
        extends BaseServiceImpl<XxxMapper, XxxEntity>
        implements XxxService { }
```

- 业务校验失败：`throw new BusinessException("中文提示")`
- 参数校验：`ObjectUtil.isNull(id)` 后抛异常，或 `ObjectUtil.isEmpty(obj, "xxx不能为空！")`
- 调试日志：`log.debug("描述：{}", JsonUtil.toJSONString(data))`

### Controller 层

```java
@Slf4j
@RestController
@RequestMapping("/xxx")
@RequiredArgsConstructor
public class XxxController {
    private final XxxService xxxService;

    @PostMapping("/page")
    public RestResponse<PageResult<Collection<XxxVO>>> pageQuery(@RequestBody PageRequest data) {
        return RestResponse.ok(xxxService.pageQuery(data, XxxVO.class));
    }
}
```

- 统一返回 `RestResponse`；分页用 `PageRequest` + `pageQuery(entityClass, voClass)`
- 导出接口：`void export(@RequestBody PageRequest data, HttpServletResponse response)`

## 分页查询

`PageRequest.params` 中 `op` 支持：`eq` `ne` `like` `in` `notIn` `gt` `ge` `lt` `le` `between` `isNull` `isNotNull`。

构建条件：`data.doSimpleWrapper(this.entityClass)`。

## Excel 导出（easy-web-poi）

```java
QueryExport.build(data.doSimpleWrapper(this.entityClass), TestDataVO.class)
        .out(response, "文件名")
        .query(this::list)
        .map(list -> BeanUtil.copyToList(list, TestDataVO.class))
        .apply(list -> { /* 可选业务处理 */ return list; })
        .doExport();
```

链式 API：`build` → `out` → `query`（可选 `map` / `apply`）→ `doExport`。

## Word docx 填充（easy-web-poi）

基于 poi-tl，主入口为 `WordFillUtil` 静态 IO 方法。

包结构：

| 包 | 类 |
|---|---|
| `poi.word` | `WordFillUtil`、`WordFillBuilder`（对外 API） |
| `poi.word.model` | `WordImageSpec`、`WordAttachmentSpec` |
| `poi.word.config` | `WordFillOptions`、`WordFillConfigure`、`WordResourceResolver` |
| `poi.word.support` | `WordFillConverter`、`WordFillSupport`（内部实现） |

```java
import io.github.limuqy.easyweb.poi.word.WordFillUtil;
import io.github.limuqy.easyweb.poi.word.WordFillBuilder;
import io.github.limuqy.easyweb.poi.word.config.WordFillOptions;
import io.github.limuqy.easyweb.poi.word.model.WordImageSpec;
import io.github.limuqy.easyweb.poi.word.model.WordAttachmentSpec;
// 流 → 流
WordFillUtil.fill(templateIn, data, outputStream);

// 文件 → 文件
WordFillUtil.fill("template/report.docx", data, "out/report.docx");

// 文件 → 流
WordFillUtil.fill(templateFile, data, outputStream);

// 结构化数据
Map<String, Object> data = WordFillBuilder.create()
        .put("报告编号", reportNo)
        .putList("明细", rowList)
        .putImage("签章", WordImageSpec.ofResource(fileId, "seal.png", 100, 100))
        .putAttachment("附件", WordAttachmentSpec.ofResource(fileId, "data.xlsx"))
        .build();

WordFillOptions options = WordFillOptions.builder()
        .resourceResolver(key -> fileService.getInputStream(Long.valueOf(key)))
        .pageCountPlaceholder("${总页数}")  // 默认 ${count}，可自定义
        .build();
WordFillUtil.fill(templateIn, data, out, options);
```

填充值支持：基本类型、`Map` 嵌套、`List` 表格循环、`WordImageSpec` 图片、`WordAttachmentSpec` 附件。

## 新增代码检查清单

- [ ] 包路径符合模块职责，未混用 `excel` 旧包
- [ ] Entity 继承 `BaseEntity`，表字段与审计列一致
- [ ] 使用 `BusinessException` 而非裸 `RuntimeException`
- [ ] 使用框架 `*Util`，未重复实现已有能力
- [ ] Controller 返回 `RestResponse`，分页/导出沿用 `PageRequest`
- [ ] 注释与异常消息为中文

## 参考

模块依赖与完整示例见 [reference.md](reference.md) 与项目根目录 [README.md](../../../README.md)。
