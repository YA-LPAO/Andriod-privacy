# 安卓安装包上传前端项目

## 项目介绍

这是一个基于React + TypeScript的前端项目，用于上传安卓安装包（APK文件）到后端Spring Boot服务器。

## 项目结构

```
android-privacy-frontend/
├── src/
│   ├── App.tsx          # 主应用组件
│   ├── index.css        # 样式文件
│   └── main.tsx         # 应用入口
├── index.html           # HTML模板
├── package.json         # 项目配置和依赖
├── tsconfig.json        # TypeScript配置
├── tsconfig.node.json   # TypeScript Node配置
└── vite.config.ts       # Vite配置
```

## 功能特性

- 支持APK文件上传
- 上传进度显示
- 上传状态反馈
- 响应式设计，支持明暗主题

## 技术栈

- React 18
- TypeScript
- Vite
- Axios

## 运行项目

### 1. 安装依赖

```bash
npm install
```

### 2. 启动开发服务器

```bash
npm run dev
```

### 3. 构建生产版本

```bash
npm run build
```

## 后端配置

前端默认连接到 `http://localhost:8080/api/upload` 接口。请确保后端Spring Boot服务器已启动并提供此接口。

## 注意事项

- 仅支持APK格式文件上传
- 上传大小取决于后端服务器配置
- 请确保网络连接正常
