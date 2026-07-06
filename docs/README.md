# 项目总览

这个项目已经整理成完全前后端分离结构。

## 结构

```text
C:\Users\Administrator\Desktop\huang001
├─ backend   后端 Spring Boot 项目
├─ frontend  前端 Vue 3 + Vite 项目
└─ docs      项目文档和接口文档
```

## 技术栈

后端：

- Java 17
- Spring Boot 2.7.18
- MyBatis-Plus 3.5.6
- MySQL
- Session + Cookie 登录态

前端：

- Vue 3
- Vite
- Fetch API
- Vite dev server proxy

## 推荐阅读顺序

1. `项目简介与页面说明.md`：项目整体介绍、前后端写法、每个页面标注。
2. `前后端分离学习说明.md`：理解为什么拆成 `backend` 和 `frontend`。
3. `接口文档.md`：查看后端接口地址和参数。
4. `后端说明.md`：查看后端启动、数据库和测试方式。
5. `前端说明.md`：查看前端启动、构建和代理方式。

## 开发时怎么跑

1. MySQL 导入 `backend\aa1.sql`。
2. 启动后端，端口 `8081`。
3. 启动前端，端口 `5173`。
4. 浏览器访问 `http://localhost:5173`。

如果默认端口已经被其他项目占用，可以把后端临时改成 `8083`，前端临时改成 `5174`：

```powershell
cd C:\Users\Administrator\Desktop\huang001\backend
mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8083
```

```powershell
cd C:\Users\Administrator\Desktop\huang001\frontend
$env:VITE_BACKEND_URL="http://localhost:8083"
npm run dev -- --port 5174
```

## 请求链路

```mermaid
flowchart LR
    A["浏览器 http://localhost:5173"] --> B["Vue 前端"]
    B --> C["fetch('/api/...')"]
    C --> D["Vite 代理"]
    D --> E["Spring Boot http://localhost:8081"]
    E --> F["MySQL campus_trade"]
```

## 为什么这叫完全前后端分离

因为后端不再返回页面，只返回 JSON；前端不再打包进后端，而是自己启动、自己构建、自己部署。

开发时两个服务：

- 前端服务：`5173`
- 后端服务：`8081`

生产时也可以两个服务：

- Nginx 托管 `frontend\dist`
- Spring Boot 运行后端接口
- Nginx 把 `/api` 和 `/uploads` 反向代理到后端
