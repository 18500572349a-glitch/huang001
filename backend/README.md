# 后端说明

这个目录是 Spring Boot 后端，只提供 REST API。

## 运行

```powershell
cd C:\Users\Administrator\Desktop\huang001\backend
mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8081
```

## 数据库

默认连接配置在：

```text
src\main\resources\application.yaml
```

默认数据库：

```text
campus_trade
```

初始化 SQL：

```text
aa1.sql
```

已有旧库只补新增功能表：

```text
sql\upgrade_features.sql
```

MySQL 默认账号密码：

```yaml
username: root
password: root
```

如果你的 MySQL 密码不是 `root`，改 `application.yaml` 里的 `spring.datasource.password`。

## 默认测试账号

普通用户：

```text
学号：20260001
密码：123456
```

```text
学号：20260002
密码：123456
```

管理员：

```text
账号：admin
密码：123456
```

## 现在后端负责什么

- `/api/**`：业务接口，返回 JSON。
- `/uploads/**`：访问上传图片。
- CORS：允许前端开发地址 `http://localhost:5173` 和 `http://127.0.0.1:5173` 携带 Cookie 调接口。

后端不再负责：

- Thymeleaf 页面
- `templates` 模板
- `static` 前端构建产物
- Vue 路由转发到 `index.html`
