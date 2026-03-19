# 安卓安装包权限解析后端项目

## 项目介绍

这是一个基于Spring Boot的后端项目，用于接收前端上传的安卓安装包（APK文件），使用Apktool工具解析AndroidManifest.xml文件，提取其中的权限列表。

## 项目结构

```
android-privacy-backend/
├── src/
│   └── main/
│       ├── java/com/example/
│       │   ├── AndroidPrivacyBackendApplication.java  # 应用主类
│       │   ├── config/
│       │   │   └── FileUploadConfig.java             # 文件上传配置
│       │   ├── controller/
│       │   │   └── UploadController.java             # 上传控制器
│       │   └── utils/
│       │       └── ApkParser.java                    # APK解析工具
│       └── resources/
│           └── application.properties                # 应用配置
├── pom.xml                                           # Maven配置
└── README.md                                         # 项目说明
```

## 技术栈

- Spring Boot 3.2.3
- Java 17
- Apktool

## 功能特性

- 接收APK文件上传
- 使用Apktool解析APK文件
- 提取AndroidManifest.xml中的权限列表
- 返回权限信息给前端

## 运行项目

### 1. 准备工作

- 确保安装了Java 17或更高版本
- 下载Apktool工具：
  1. 下载apktool.jar文件
  2. 将apktool.jar文件放在项目根目录

### 2. 构建项目

```bash
mvn clean package
```

### 3. 运行项目

```bash
java -jar target/android-privacy-backend-1.0.0.jar
```

## API接口

### POST /api/upload

**功能**：上传APK文件并解析权限

**请求参数**：
- file: APK文件（multipart/form-data）

**响应格式**：

成功响应：
```json
{
  "status": "success",
  "message": "文件上传成功",
  "fileName": "app.apk",
  "permissions": [
    "android.permission.INTERNET",
    "android.permission.ACCESS_NETWORK_STATE"
  ],
  "permissionCount": 2
}
```

失败响应：
```json
{
  "status": "error",
  "message": "错误信息"
}
```

## 注意事项

- 请确保Apktool工具已正确安装并放在项目根目录
- 上传的APK文件大小不能超过100MB
- 解析APK文件可能需要一些时间，请耐心等待
