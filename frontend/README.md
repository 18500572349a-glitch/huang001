# 前端说明

这个目录是完全前后端分离后的 Vue 3 前端。

前端只负责页面、交互和调用接口；后端接口默认地址是 `http://localhost:8081`。

## 运行

```powershell
cd C:\Users\Administrator\Desktop\huang001\frontend
npm install
npm run dev
```

浏览器打开：

```text
http://localhost:5173
```

如果 `5173` 已经被占用，可以临时换成：

```powershell
npm run dev -- --port 5174
```

## 构建

```powershell
npm run build
```

构建产物会输出到：

```text
C:\Users\Administrator\Desktop\huang001\frontend\dist
```

这个 `dist` 目录可以交给 Nginx、宝塔、静态资源站点或前端服务器部署，不再放进 Spring Boot 的 `resources/static`。

## 接口代理

开发环境下，Vite 会把这些请求代理给后端：

- `/api/**` -> `http://localhost:8081`
- `/uploads/**` -> `http://localhost:8081`

配置位置：

```text
C:\Users\Administrator\Desktop\huang001\frontend\vite.config.js
```

如果后端端口改了，可以这样启动：

```powershell
$env:VITE_BACKEND_URL="http://localhost:8080"
npm run dev
```
