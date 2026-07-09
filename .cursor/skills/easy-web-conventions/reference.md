# easy-web 参考

## Maven 模块依赖关系

```
easy-web (parent pom)
├── easy-web-model      ← 被 core / mybatis / cache 依赖
├── easy-web-core       ← 被 mybatis / poi / cache 依赖
├── easy-web-mybatis
├── easy-web-poi        ← 依赖 core
└── easy-web-cache      ← 依赖 core + model
```

版本号在父 POM `revision` 属性中统一管理（当前 1.1.1）。

## BaseEntity 字段说明

| 字段 | 说明 |
|------|------|
| `id` | 主键，`@RowId` + `IdType.AUTO` |
| `createBy` / `createByName` | 创建人及冗余姓名，INSERT 填充且不可更新 |
| `createTime` | 创建时间，INSERT 填充 |
| `updateBy` / `updateByName` | 更新人及冗余姓名 |
| `updateTime` | 更新时间 |
| `reversion` | 乐观锁版本号 |
| `deleted` | 逻辑删除，默认 0 |

## RestResponse 约定

- 成功：`code = 200`，数据在 `data`
- 失败：`RestResponse.fail(message)` 或 `fail(code, message)`
- 分页：`RestResponse.ok(page)` 或 Service 的 `pageQuery` 直接返回

## PageRequest 示例

```json
{
  "page": 1,
  "limit": 10,
  "params": [
    { "name": "name", "value": "关键字", "op": "like" }
  ]
}
```

`between` 使用 `values` 数组；`in` / `notIn` 使用 `values`。

## poi 模块主要类

| 类 | 用途 |
|----|------|
| `QueryExport` | 按条件查询并导出 |
| `SimpleExport` | 简单列表导出 |
| `BatchExport` | 大批量导出 |
| `SimpleImport` | 简单导入 |
| `BatchImportListener` | 批量导入监听器 |
| `TimestampStringConverter` | 时间戳与字符串转换 |
| `WordFillUtil` | Word docx 模板填充（`poi.word`） |
| `WordFillBuilder` | 显式构建填充 Map（`poi.word`） |
| `WordImageSpec` / `WordAttachmentSpec` | 图片/附件规格（`poi.word.model`） |
| `WordFillOptions` / `WordResourceResolver` | 填充配置（`poi.word.config`） |

## 异常体系

- `BusinessException`：业务异常，带格式化消息
- `ErrorException`：系统/错误级异常

业务层统一抛 `BusinessException`，消息对用户可读且为中文。

## 对外 Starter（使用者项目）

使用者引入：

```xml
<dependency>
    <groupId>io.github.limuqy</groupId>
    <artifactId>easy-web-spring-boot2-starter</artifactId>
    <version>${version}</version>
</dependency>
```

本仓库为框架源码；示例 Controller/Service 代码结构以 README 为准。
