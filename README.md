## 简介

`easy-web` 是一个 Spring Boot 扩展库，集成 MyBatis-Plus 常用操作与 fastexcel 流式导出，
帮你绕过重复的 CRUD 样板代码，专注业务本身。

### 核心能力

- **增删改查** — 继承 `BaseService` 即可获得通用分页、保存、批量删除
- **Excel 导出** — 基于 fastexcel 的流式导出，支持单线程/多线程，大数据量不 OOM
- **动态查询** — 前端传参即可拼装复杂查询条件，无需手写 SQL
- **审计自动填充** — 创建人、更新人、版本号等字段自动维护
- **统一异常处理** — 全局异常拦截，统一 JSON 响应格式
- **缓存工具** — 数据字典翻译、Redis 缓存模板
- **双版本支持** — 同时发布 Spring Boot 2 和 Spring Boot 3 starter

### 安装

```xml
<!-- Spring Boot 2 -->
<dependency>
    <groupId>io.github.limuqy</groupId>
    <artifactId>easy-web-spring-boot2-starter</artifactId>
    <version>1.2.0</version>
</dependency>

<!-- Spring Boot 3 -->
<dependency>
    <groupId>io.github.limuqy</groupId>
    <artifactId>easy-web-spring-boot3-starter</artifactId>
    <version>1.2.0</version>
</dependency>
```

### 文档

- [快速开始](./docs/quick-start.md) — 从零搭建完整 CRUD 接口
- [使用指南](./docs/guide.md) — Excel 导出、分页查询、缓存、异常处理等详细用法

### 技术栈

| 组件 | 版本 |
|------|------|
| Java | 8 / 21 |
| Spring Boot | 2.7.18 / 3.5.14 |
| MyBatis Plus | 3.5.8 |
| Hutool | 5.8.46 |
| fastexcel | 1.2.0 |
| poi-tl | 1.12.2 |


