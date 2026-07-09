# 使用指南

## Excel 导出

easy-web 基于 fastexcel 提供流式 Excel 导出，支持单线程分页和多线程批量模式。

### 最简导出

```java
QueryExport.build(data.doSimpleWrapper(this.entityClass))
        .out(response, "导出文件")
        .doExport();
```

只需传入 MyBatis-Plus 的 `AbstractWrapper` 查询条件即可自动完成分页查询与 Excel 写入。

### 带类型转换的导出

```java
QueryExport.build(data.doSimpleWrapper(this.entityClass), TestDataVO.class)
        .out(response, "测试导出")
        .query(this::list)                                  // 自定义分页查询
        .map(list -> BeanUtil.copyToList(list, TestDataVO.class)) // Entity → VO
        .apply(list -> {
            list.forEach(item -> item.setCodeAndName(
                String.format("%s-%s", item.getCode(), item.getName())));
            return list;
        })
        .doExport();
```

### 构建器 API

| 方法 | 说明 |
|------|------|
| `.out(response, fileName)` | 设置输出目标（HttpServletResponse + 文件名） |
| `.out(outputStream)` | 设置输出目标（OutputStream） |
| `.limit(N)` | 设置每页查询条数，默认 500 |
| `.query(function)` | 自定义分页查询逻辑 |
| `.total(function)` | 自定义总量查询（多线程模式必需） |
| `.map(function)` | 查询结果转换为导出类型 |
| `.apply(function)` | 导出前对数据进行后处理 |
| `.include(fields...)` | 指定仅导出这些列 |
| `.exclude(fields...)` | 排除不导出的列 |
| `.converter(converter)` | 注册自定义 fastexcel 转换器 |
| `.head(headList)` | 完全自定义表头 |
| `.addHead(row)` | 追加额外表头行 |

### 多线程批量导出

适用于大数据量（数万条以上）的场景：

```java
QueryExport.buildBatch(Wrappers.<Order>lambdaQuery().ge(Order::getCreateTime, start))
        .out(response, "订单列表")
        .parallel(8)                // 并发线程数，默认 8
        .timeout(5, TimeUnit.MINUTES) // 单页查询超时
        .doExport();
```

> `buildBatch` 会自动估算数据量，当总数小于 `limit * 8` 时自动退化为单线程模式。

### 导出样式自定义

通过 `CustomVerticalCellStyleStrategy` 自定义 Excel 单元格样式。继承 `AbstractVerticalCellStyleStrategy` 并重写两个方法：

```java
public class MyCellStyleStrategy extends AbstractVerticalCellStyleStrategy {

    @Override
    protected WriteCellStyle headCellStyle(Head head) {
        WriteCellStyle style = new WriteCellStyle();
        WriteFont font = new WriteFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 14);
        style.setWriteFont(font);
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPatternType(FillPatternType.SOLID_FOREGROUND);
        return style;
    }

    @Override
    protected WriteCellStyle contentCellStyle(Head head) {
        WriteCellStyle style = new WriteCellStyle();
        style.setHorizontalAlignment(HorizontalAlignment.CENTER);
        return style;
    }
}
```

将样式策略注入到 `QueryExport`：

```java
QueryExport.build(wrapper, OrderVO.class)
        .out(response, "订单列表")
        .doExport(); // 内部 SimpleExport 已支持注册自定义 CellStyleStrategy
```

---

## Excel 导入

基于 `SimpleImport` 实现流式 Excel 读取，避免大数据量 OOM。

### 顺序导入

```java
SimpleImport.build(file, OrderExcelModel.class)
        .limit(500)               // 每批行数，默认 1000
        .doImport(batch -> {
            // 每 batch 回调一次，在单线程中顺序执行
            orderService.saveBatch(batch);
        });
```

### 多线程批量导入

```java
SimpleImport.build(inputStream, OrderExcelModel.class)
        .limit(1000)
        .doBatchImport(batch -> {
            // 多线程并行消费每个 batch，默认 8 线程
            orderService.saveBatch(batch);
        });
```

### 构建入口

| 方法 | 说明 |
|------|------|
| `SimpleImport.build(InputStream, Class<T>)` | 从输入流构建 |
| `SimpleImport.build(MultipartFile, Class<T>)` | 从 Spring 上传文件构建 |
| `SimpleImport.build(File, Class<T>)` | 从本地文件构建 |

---

## Word 模板导出

基于 poi-tl 实现 `.docx` 模板填充，支持文本、表格、图片、附件。

### 最简用法

```java
// 准备数据
Map<String, Object> data = WordFillBuilder.create()
        .put("title", "项目报告")
        .put("date", new Date())
        .build();

// 填充模板并写入响应
WordFillUtil.fillToResponse(
        ResourceUtil.getStream("templates/report.docx"),
        data,
        response,
        "项目报告.docx"
);
```

### 表格循环

模板中表头使用 `#` 前缀（行循环）或 `|` 前缀（列循环）：

```java
List<Map<String, Object>> items = new ArrayList<>();
// ... 填充列表数据

Map<String, Object> data = WordFillBuilder.create()
        .putList("items", items)    // 对应模板中 {{#items}}
        .build();
```

### 嵌套数据

```java
WordFillBuilder.create()
        .putNested("header", header -> {
            header.put("projectName", "某某项目");
            header.put("date", new Date());
        })
        .build();
```

### 图片与附件

```java
// 图片 — 从流读取
WordImageSpec image = WordImageSpec.of(
        inputStream, "logo.png", 120, 60);

// 图片 — 从字节数组
WordImageSpec image2 = WordImageSpec.ofBytes(
        logoBytes, "logo.png", 120, 60);

// 图片 — 延迟加载（通过资源 key 查找）
WordImageSpec image3 = WordImageSpec.ofResource(
        "LOGO_KEY", "logo.png", 120, 60);

// 附件
WordAttachmentSpec attachment = WordAttachmentSpec.of(
        fileStream, "附件.xlsx");

Map<String, Object> data = WordFillBuilder.create()
        .putImage("logo", image)
        .putAttachment("attachment", attachment)
        .build();
```

### WordFillUtil API 一览

| 方法 | 说明 |
|------|------|
| `fill(InputStream, Map, OutputStream)` | 模板流 → 输出流 |
| `fill(File, Map, File)` | 模板文件 → 目标文件 |
| `fill(String, Map, String)` | 模板路径 → 目标路径 |
| `fillToBytes(InputStream, Map)` | 模板流 → byte[] |
| `fillToResponse(InputStream, Map, servletResponse, fileName)` | 模板流 → HttpServletResponse（自动设 Content-Disposition） |

### 内置 poi-tl 插件

| 前缀 | 插件 | 说明 |
|------|------|------|
| `#` | `LoopRowTableRenderPolicy` | 表格行循环 |
| `\|` | `LoopColumnTableRenderPolicy` | 表格列循环 |
| `%` | `AttachmentRenderPolicy` | 附件渲染 |
| `>` | `HtmlRenderPolicy` | HTML 片段渲染 |
| `infinity` | `DocumentRenderPolicy` | 嵌套文档合并 |

### 高级选项（WordFillOptions）

```java
WordFillOptions options = WordFillOptions.builder()
        .replacePageCount(true)               // 自动替换页码占位符
        .pageCountPlaceholder("${count}")     // 自定义占位符
        .afterRender(doc -> {                  // 渲染后回调
            // 对 XWPFDocument 做自定义处理
        })
        .build();

WordFillUtil.fillToResponse(templateStream, data, response, "output.docx", options);
```

---

## 分页查询

`PageRequest` 支持前端传入动态查询条件，无需手写 SQL。

### 请求格式

```json
{
  "page": 1,
  "limit": 10,
  "params": [
    { "name": "name", "value": "张三", "op": "like" },
    { "name": "status", "value": "1", "op": "eq" },
    { "name": "createTime", "values": ["2024-01-01", "2024-12-31"], "op": "between" }
  ],
  "sorts": [
    { "name": "createTime", "desc": true }
  ]
}
```

### 操作符说明

| 操作符 | 说明 | 示例 |
|--------|------|------|
| `eq` | 等于 | `status = 1` |
| `ne` | 不等于 | `status <> 0` |
| `like` | 模糊查询 | `name LIKE '%张三%'` |
| `in` | 多值匹配 | `id IN (1,2,3)` |
| `notIn` | 不包含 | `id NOT IN (1,2,3)` |
| `gt` | 大于 | `age > 18` |
| `ge` | 大于等于 | `age >= 18` |
| `lt` | 小于 | `age < 60` |
| `le` | 小于等于 | `age <= 60` |
| `between` | 区间 | `createTime BETWEEN a AND b` |
| `isNull` | 为空 | `name IS NULL` |
| `isNotNull` | 不为空 | `name IS NOT NULL` |

### Service 层用法

```java
// 分页查询 — 不转换类型
Page<TestDataEntity> page = baseService.pageQuery(request);

// 分页查询 — 转换为 VO
Page<TestDataVO> page = baseService.pageQuery(request, TestDataVO.class);

// 不分页查询 — 不转换类型
List<TestDataEntity> list = baseService.query(request);

// 不分页查询 — 转换为 VO
List<TestDataVO> voList = baseService.query(request, TestDataVO.class);

// 仅获取 QueryWrapper（不执行查询）
QueryWrapper<TestDataEntity> wrapper = baseService.queryWrapper(request);

// Page 转 PageResult
PageResult<TestDataVO> result = PageResult.build(page);
```

---

## 动态查询注解

用于控制哪些字段可以参与前端动态查询，防止恶意传入不存在的字段。

### @QueryField — 字段白名单

```java
@Getter
@Setter
@QueryField("userCode")
@QueryField("userName")
// 未标注 @QueryField 和 Entity的字段不会参与动态查询
@TableName("test_data")
public class TestDataEntity extends BaseEntity {

    private String code;

    private String name;
}
```

配置后，`doSimpleWrapper` 仅会对标注了 `@QueryField` 的字段构建查询条件。

### @QueryFieldsFrom — 批量引入白名单

适用于关联查询返回额外字段的场景：

```java
@QueryFieldsFrom(UserInfo.class)
@QueryFieldsFrom(Department.class)     // @Repeatable，可多次使用
public class UserVO {
    private String userName;
    private String deptName;
}
```

将 `UserInfo` 和 `Department` 的所有字段引入当前查询的字段白名单，自定义 SQL 中 JOIN 了这些表时可直接按它们的字段过滤。

---

## BaseEntity

继承 `BaseEntity` 后自动获得以下字段及能力：

| 字段 | 类型 | 说明 | 自动行为 |
|------|------|------|----------|
| `id` | `Long` | 主键，自增 | `@TableId(type = AUTO)` |
| `createBy` | `String` | 创建人工号 | 插入时自动填充，永不更新 |
| `createByName` | `String` | 创建人姓名 | 插入时自动填充 |
| `createTime` | `Timestamp` | 创建时间 | 插入时自动填充 |
| `updateBy` | `String` | 更新人工号 | 插入和更新时自动填充 |
| `updateByName` | `String` | 更新人姓名 | 插入和更新时自动填充 |
| `updateTime` | `Timestamp` | 更新时间 | 插入和更新时自动填充 |
| `reversion` | `Long` | 乐观锁版本号 | 更新时自动 +1 |
| `deleted` | `Long` | 逻辑删除 | 删除时标记为 1，查询时自动过滤 |

> 审计字段由 `AutoFillHandler` 自动填充，会从 `AppContext` 中获取当前登录用户信息。

---

## RowId ID 加密

对外暴露的 ID 统一加密隐藏真实主键值，基于 SM4 国密加密 + 64 进制编码，每张表独立密钥。

### 配置

```yaml
easy-web:
  row-id:
    secret: "your-secret-key"   # 加密密钥，未配置则加密禁用
    decrypt-number: false        # 是否启用纯数字解密模式
```

### 注解标记

```java
@TableName("test_data")
public class TestDataEntity extends BaseEntity {
    // @RowId 已标注在 BaseEntity.id 上
    // 也可自定义表名：@RowId(tableName = "custom_table")
   @RowId(UserInfo.class)
   private Long userId;
}
```

### 手动加解密

```java
// 加密
String encryptedId = RowIdUtil.encryptRowId(1L, TestDataEntity.class);

// 解密
Long rawId = RowIdUtil.decryptRowId("encrypted_value", TestDataEntity.class);

// 批量解密
List<Long> ids = RowIdUtil.decryptRowIdList(encryptedList, TestDataEntity.class);
```

### 自动序列化

实体中标注了 `@RowId` 的 Long 字段在 Jackson 序列化时自动加密，反序列化时自动解密（通过 `RowIdSerializerHandler` / `RowIdDeserializeHandler`）。

Controller 参数中的 RowId 也会被 `RowIdArgumentResolver` 自动解密为 Long：

```java
@GetMapping("/details")
public RestResponse<UserVO> details(@RowId(UserInfo.class) Long id) {
    // id 已自动从加密后的前端参数解密为 Long
    return RestResponse.ok(userService.details(id));
}
```

---

## 请求过滤器

starter 自动注册 `EasyWebFilter`（`OncePerRequestFilter`），每个请求执行一次。

### 功能

1. **TraceId 传递**：从请求头读取 `traceId`，不存在则随机生成一个，写入响应头
2. **上下文清理**（finally 块）：
   - `MDC.clear()` — 清除日志诊断上下文
   - `DictUtil.clear()` — 清除字典 ThreadLocal 缓存
   - `AppContext.clear()` — 清除用户上下文

无需手动配置，引入 starter 即生效。

---

## TraceId 链路追踪

`TraceIdUtil` 基于 SLF4J MDC 实现，与 `EasyWebFilter`、`FeignConfig` 协作形成完整分布式链路追踪。

### API

```java
// 随机生成 traceId 写入 MDC
TraceIdUtil.randomTraceId();

// 手动设置
TraceIdUtil.setTraceId("custom_trace_id");

// 获取当前 traceId
String traceId = TraceIdUtil.getTraceId();

// MDC key 常量
String key = TraceIdUtil.TRACE_ID; // = "traceId"
```

### 日志自动携带

配置 logback / log4j2 的 pattern 包含 `%X{traceId}`，即可在全链路日志中看到统一的 traceId：

```xml
<!-- logback 示例 -->
<Pattern>%d{yyyy-MM-dd HH:mm:ss} [%thread] [%X{traceId}] %-5level %logger - %msg%n</Pattern>
```

---

## 线程工具

`ThreadUtil` 继承 Hutool 的 `cn.hutool.core.thread.ThreadUtil`，增强上下文传播能力。

### 异步执行

```java
// 异步 fire-and-forget
ThreadUtil.startAsync(() -> {
    // 自动传播 MDC + UserProfile 上下文
    doSomething();
});

// 同步阻塞执行
ThreadUtil.start(() -> {
    doSomething();
});
```

### 用户上下文包装

```java
// 包装 Runnable — 自动传播上下文
executorService.submit(ThreadUtil.wrap(() -> {
    // 子线程中可访问 AppContext、MDC
    log.info("当前用户: {}", AppContext.getEmployeeCode());
}));

// 包装 Callable
Future<String> future = executorService.submit(ThreadUtil.wrap(() -> {
    return doQuery();
}));
```

### 线程池

```java
// 创建上下文感知线程池（core = CPU 核数）
ExecutorService executor = ThreadUtil.virtualExecutor();

// 自定义参数
ExecutorService custom = ThreadUtil.blockingVirtualService(16, 32);

// 优雅关闭
ThreadUtil.closeExecutor(executor);
ThreadUtil.closeExecutor(executor, 30L, TimeUnit.SECONDS);
```

### 虚拟线程（Spring Boot 3 专属）

Boot 3 starter 自动通过 `ThreadFactoryConfiguration` 注入 `VirtualEasyThreadFactory` 替换默认平台线程工厂，所有 `ThreadUtil` 创建的线程自动使用虚拟线程，无需额外配置。

---

## Feign 调用链路透传

`FeignConfig` 自动为所有 Feign 请求注入 TraceId 和 Token，实现微服务间上下文传递。

### 配置

```yaml
easy-web:
  feign:
    enabled: true                    # 是否启用 Feign 透传，默认 true
    token-propagation-uris:          # Token 透传 URI 白名单（Ant 风格），空 = 全部透传
      - "/api/**"
    token-propagation-exclude-uris:  # Token 透传排除 URI
      - "/api/public/**"
```

### 透传行为

1. **TraceId 透传**：从 `TraceIdUtil.getTraceId()` 获取当前链路 ID，写入下游请求头 `traceId`
2. **Token 透传**：从 `AppContext` 获取当前用户 Token，仅当目标请求未携带 Token 且 URI 匹配规则时才透传

### 匹配规则

优先排除后包含：先检查 `exclude-uris`，命中则不透传；`include-uris` 为空则全透传，否则仅匹配到的 URI 透传。

> 启动条件：仅在 classpath 中存在 `feign.RequestInterceptor` 时才生效（`@ConditionalOnClass`）。

---

## 异常处理

starter 自带了 `ExceptionHandlerAdvice` 全局异常处理。

### 业务异常

```java
throw new BusinessException("用户名已存在");
```

前端响应：

```json
{
  "code": 500,
  "message": "用户名已存在"
}
```

`BusinessException` 支持 `String.format` 语法：

```java
throw new BusinessException("用户[%s]不存在", username);
```

### 统一响应格式

通过 `RestResponse` 包装：

```java
// 成功 — 无数据
return RestResponse.ok();

// 成功 — 带数据
return RestResponse.ok(data);

// 成功 — 分页数据
return RestResponse.ok(page);

// 失败
return RestResponse.fail("错误信息");
```

---

## 工具类

### BeanUtil

```java
// Entity → VO
TestDataVO vo = BeanUtil.toBean(entity, TestDataVO.class);

// 列表转换
List<TestDataVO> vos = BeanUtil.copyToList(entities, TestDataVO.class);
```

### JsonUtil

```java
String json = JsonUtil.toJSONString(obj);

TestDataEntity entity = JsonUtil.toBean(json, TestDataEntity.class);
```

### ObjectUtil

```java
if (ObjectUtil.isNull(value)) { ... }
if (ObjectUtil.isNotEmpty(value)) { ... }
```

### AppContext

```java
// 获取当前登录用户
String employeeCode = AppContext.getEmployeeCode();
String employeeName = AppContext.getEmployeeName();
UserProfile user = AppContext.getUser();
```

### DateUtil

继承 Hutool `cn.hutool.core.date.DateUtil`，增加便捷常量与方法：

```java
// 常量
DateUtil.DATE_TIME_FORMAT   // "yyyy-MM-dd HH:mm:ss"
DateUtil.DATE_FORMAT        // "yyyy-MM-dd"

// 当前时间 Timestamp
Timestamp now = DateUtil.timestamp();

// 浏览器时区当天凌晨时间戳
long ts = DateUtil.currentBrowserTimeMillis();
```

### CollectionUtil

继承 Hutool `CollUtil`，增加空值判断与随机取样：

```java
// 判断集合所有元素是否均为 null
boolean empty = CollectionUtil.isAllEmpty(list);

// 随机取 N 个元素
List<String> random = CollectionUtil.getRandomList(list, 5);

// 合并为 ArrayList 并过滤 null
ArrayList<String> combined = CollectionUtil.combineNonNull(a, b, c);
```

### ServletUtil

仅在 Starter 中可用（Boot2 使用 `javax.servlet`，Boot3 使用 `jakarta.servlet`）：

```java
// 获取当前请求/响应
HttpServletRequest request = ServletUtil.getHttpServletRequest();
HttpServletResponse response = ServletUtil.getHttpServletResponse();

// 判断是否移动端
boolean mobile = ServletUtil.isMobileDevice();

// 获取本机 IP
String ip = ServletUtil.getLocalIp();
```

### LambdaUtil

```java
// 从方法引用提取字段名
String fieldName = LambdaUtil.getFieldName(UserEntity::getName);
// 返回 "name"
```

### SpringUtil

继承 Hutool `SpringUtil`，统一引用路径：

```java
UserService service = SpringUtil.getBean(UserService.class);
```

---

## 缓存

### 数据字典

使用 `@DataDictionary` 注解自动为 VO 字段注入字典翻译值（如 `status: 1 → "启用"`）。
填充字段后缀默认为：Meaning，可自定义后缀

```java
public class UserVO {
    @DataDictionary(code = "USER_STATUS")
    private String status;
   // 自动填充 statusMeaning 字段为字典翻译值

    @DataDictionary(code = "USER_STATUS", suffix = "Name")
    private String status;
    // 自动填充 statusName 字段为字典翻译值
}
```

### DictUtil — 编程式字典操作

```java
// 获取字典含义
String meaning = DictUtil.getMeaning("USER_STATUS", "1");

// 按分隔符拆分后逐项翻译
String meanings = DictUtil.getMeaning("DEPT", "A,B,C", ",");

// 根据含义反查代码
String code = DictUtil.getMeaningCode("USER_STATUS", "启用");

// 获取完整字典映射
Map<String, String> valueMap = DictUtil.getDictionaryValueMap("USER_STATUS");
Map<String, DictValueEntity> fullMap = DictUtil.getDictionaryMap("USER_STATUS");

// 批量注入字典翻译值到类中（@DataDictionary标记字段）
DictUtil.setMeaningValue(data);

// 清除当前线程字典缓存
DictUtil.clear();

// 需要主动维护字典缓存，在字典管理中更新时同步更新缓存
dictCacheService.putDictionaryMap(map);
```

> DictUtil 内部使用 ThreadLocal 做线程级缓存，同一线程同一 dictCode 不会重复查询 Redis。

### CacheTemplate

#### String 类型

```java
@Autowired
private CacheTemplate cacheTemplate;

// 获取
String value = cacheTemplate.getString("module", "key");
Long longVal = cacheTemplate.getLong("counter", "visits");
Integer intVal = cacheTemplate.getInt("counter", "count");

// 泛型获取（自动判断基本类型 / JSON 反序列化）
UserDTO dto = cacheTemplate.get("user", "123", UserDTO.class);
List<UserDTO> list = cacheTemplate.get("user", "list",
        new TypeReference<List<UserDTO>>() {});

// 写入
cacheTemplate.set("module", "key", value);
cacheTemplate.set("module", "key", value, 3600);                // 过期秒数
cacheTemplate.set("module", "key", value, 30, TimeUnit.MINUTES); // 自定义单位

// 删除
cacheTemplate.delete("module", "key1", "key2", "key3");
```

#### Hash 类型

```java
// 获取
String val = cacheTemplate.getMapString("module", "hashKey");
UserDTO dto = cacheTemplate.getMap("module", "hashKey", UserDTO.class);

// 写入
cacheTemplate.put("module", "hashKey", data);

// 删除 field
cacheTemplate.deleteMap("module", "field1", "field2");
```

#### 分布式锁

```java
// setnx + 过期时间
boolean locked = cacheTemplate.setIfAbsent("lock", "order_123", "locked", 30);
if (locked) {
    try {
        // 执行业务
    } finally {
        cacheTemplate.delete("lock", "order_123");
    }
}
```

#### Key 生成

```java
String modulePrefix = cacheTemplate.cacheModule("order");     // "app:order"
String fullKey = cacheTemplate.cacheKey("order", "123");       // "app:order:123"
```

所有缓存 key 统一前缀 `app:{module}:{key}`，`RedisConfiguration` 自动配置 `Jackson2JsonRedisSerializer`。

---

## 完整配置总览

```yaml
easy-web:
  # RowId ID 加密
  row-id:
    secret: ""                  # SM4 加密密钥，未配置则加密功能禁用
    decrypt-number: false       # 纯数字解密模式（长度 <=13 的纯数字直接解析为 Long）

  # 跨域配置
  cors:
    allowed-origins: []          # 允许的跨域来源列表，空则不启用
    allowed-headers: "*"         # 允许的请求头
    allow-credentials: false     # 是否允许携带 Cookie
    allowed-methods: "*"         # 允许的请求方法
    exposed-headers: "*"         # 暴露的响应头
    max-age: 1800                # 预检请求缓存时间（秒）

  # Feign 调用链路透传
  feign:
    enabled: true                # 是否启用 Feign 拦截器
    token-propagation-uris: []   # Token 透传 URI 白名单（Ant 风格），空 = 全部透传
    token-propagation-exclude-uris: []  # Token 透传排除 URI
```
