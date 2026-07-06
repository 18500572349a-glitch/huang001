# huang001 项目说明 详细说明在docs里面

这是从原 Spring Boot 项目拆出来的完全前后端分离版本。

## 目录

```text
huang001
├─ backend   Spring Boot REST API 后端
├─ frontend  Vue 3 + Vite 前端
└─ docs      项目说明、学习说明、接口文档
```

## 先看哪些文档

1. `docs\README.md`：项目总览和运行顺序
2. `docs\后端说明.md`：后端怎么启动、数据库怎么导入
3. `docs\前端说明.md`：前端怎么启动、代理怎么理解
4. `docs\接口文档.md`：接口地址、参数、登录要求
5. `docs\前后端分离学习说明.md`：传统做法和现阶段主流做法的区别

## 一句话理解

现在的结构是：

- 后端：只提供 JSON 接口和上传文件访问，不负责页面。
- 前端：自己启动、自己构建、自己部署，通过 HTTP 调用后端接口。
- 开发时：Vue 跑 `5173`，Spring Boot 跑 `8081`。

## 快速启动

先启动后端：

```powershell
cd C:\Users\Administrator\Desktop\huang001\backend
mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8081
```

再启动前端：

```powershell
cd C:\Users\Administrator\Desktop\huang001\frontend
npm install
npm run dev
```

浏览器打开：

```text
http://localhost:5173
```

如果 `8081` 或 `5173` 已经被原项目占用，可以临时这样跑：

```powershell
cd C:\Users\Administrator\Desktop\huang001\backend
mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8083
```

```powershell
cd C:\Users\Administrator\Desktop\huang001\frontend
$env:VITE_BACKEND_URL="http://localhost:8083"
npm run dev -- --port 5174
```
