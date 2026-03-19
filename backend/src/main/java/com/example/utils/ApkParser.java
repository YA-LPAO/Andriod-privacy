package com.example.utils;

import org.apache.commons.io.FileUtils;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ApkParser {

    private static final String APKTOOL_PATH = "apktool.jar";

    /**
     * 解析APK文件，提取权限列表
     * @param apkFile APK文件
     * @return 权限列表
     * @throws Exception 解析异常
     */
    public static List<String> extractPermissions(File apkFile) throws Exception {
        // 创建临时目录
        File tempDir = Files.createTempDirectory("apktool").toFile();
        try {
            // 执行Apktool命令解析APK
            executeApktool(apkFile, tempDir);
            
            // 读取AndroidManifest.xml文件
            File manifestFile = new File(tempDir, "AndroidManifest.xml");
            if (!manifestFile.exists()) {
                throw new IOException("AndroidManifest.xml not found");
            }
            
            // 解析XML文件，提取权限
            return parseManifest(manifestFile);
        } finally {
            // 清理临时目录
            FileUtils.deleteDirectory(tempDir);
        }
    }

    /**
     * 执行Apktool命令
     * @param apkFile APK文件
     * @param outputDir 输出目录
     * @throws Exception 执行异常
     */
    private static void executeApktool(File apkFile, File outputDir) throws Exception {
        // 构建命令
        String[] command = {
                "java", "-jar", APKTOOL_PATH,
                "d",
                "-f", "-o", outputDir.getAbsolutePath(),
                apkFile.getAbsolutePath()
        };
        
        // 执行命令
        Process process = Runtime.getRuntime().exec(command);
        int exitCode = process.waitFor();
        
        if (exitCode != 0) {
            throw new Exception("Apktool execution failed with exit code: " + exitCode);
        }
    }

    /**
     * 解析AndroidManifest.xml文件，提取权限列表
     * @param manifestFile AndroidManifest.xml文件
     * @return 权限列表
     * @throws Exception 解析异常
     */
    private static List<String> parseManifest(File manifestFile) throws Exception {
        List<String> permissions = new ArrayList<>();
        
        // 创建DocumentBuilder
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        
        // 解析XML文件
        Document document = builder.parse(manifestFile);
        Element root = document.getDocumentElement();
        
        // 获取所有uses-permission标签
        NodeList permissionNodes = root.getElementsByTagName("uses-permission");
        
        // 提取权限
        for (int i = 0; i < permissionNodes.getLength(); i++) {
            Element permissionElement = (Element) permissionNodes.item(i);
            String permission = permissionElement.getAttribute("android:name");
            if (!permission.isEmpty()) {
                permissions.add(permission);
            }
        }
        
        return permissions;
    }
    
    /**
     * 深度分析APK文件
     * @param apkFile APK文件
     * @return 分析结果
     * @throws Exception 分析异常
     */
    public static Map<String, Object> deepAnalyze(File apkFile) throws Exception {
        Map<String, Object> analysisResult = new HashMap<>();
        
        // 创建临时目录
        File tempDir = Files.createTempDirectory("apktool").toFile();
        try {
            // 执行Apktool命令解析APK
            executeApktool(apkFile, tempDir);
            
            // 读取AndroidManifest.xml文件
            File manifestFile = new File(tempDir, "AndroidManifest.xml");
            if (!manifestFile.exists()) {
                throw new IOException("AndroidManifest.xml not found");
            }
            
            // 解析XML文件，提取详细信息
            Map<String, Object> manifestInfo = parseManifestDetails(manifestFile);
            analysisResult.put("manifest", manifestInfo);
            
            // 分析权限风险
            List<String> permissions = (List<String>) manifestInfo.get("permissions");
            if (permissions != null) {
                Map<String, Object> permissionAnalysis = analyzePermissions(permissions);
                analysisResult.put("permissionAnalysis", permissionAnalysis);
            }
            
            // 分析组件风险
            Map<String, List<Map<String, String>>> components = (Map<String, List<Map<String, String>>>) manifestInfo.get("components");
            if (components != null) {
                Map<String, Object> componentAnalysis = analyzeComponents(components);
                analysisResult.put("componentAnalysis", componentAnalysis);
            }
            
            // 分析Smali代码
            Map<String, Object> codeAnalysis = analyzeSmaliCode(tempDir);
            analysisResult.put("codeAnalysis", codeAnalysis);
            
            // 分析资源文件
            Map<String, Object> resourceAnalysis = analyzeResourceFiles(tempDir);
            analysisResult.put("resourceAnalysis", resourceAnalysis);
            
            // 生成安全报告
            Map<String, Object> securityReport = generateSecurityReport(analysisResult);
            analysisResult.put("securityReport", securityReport);
            
        } finally {
            // 清理临时目录
            FileUtils.deleteDirectory(tempDir);
        }
        
        return analysisResult;
    }
    
    /**
     * 解析AndroidManifest.xml文件，提取详细信息
     * @param manifestFile AndroidManifest.xml文件
     * @return 详细信息
     * @throws Exception 解析异常
     */
    private static Map<String, Object> parseManifestDetails(File manifestFile) throws Exception {
        Map<String, Object> details = new HashMap<>();
        
        // 创建DocumentBuilder
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        
        // 解析XML文件
        Document document = builder.parse(manifestFile);
        Element root = document.getDocumentElement();
        
        // 提取应用基本信息
        String packageName = root.getAttribute("package");
        details.put("packageName", packageName);
        
        String versionName = root.getAttribute("android:versionName");
        details.put("versionName", versionName);
        
        String versionCode = root.getAttribute("android:versionCode");
        details.put("versionCode", versionCode);
        
        // 提取权限列表
        List<String> permissions = new ArrayList<>();
        NodeList permissionNodes = root.getElementsByTagName("uses-permission");
        for (int i = 0; i < permissionNodes.getLength(); i++) {
            Element permissionElement = (Element) permissionNodes.item(i);
            String permission = permissionElement.getAttribute("android:name");
            if (!permission.isEmpty()) {
                permissions.add(permission);
            }
        }
        details.put("permissions", permissions);
        
        // 提取组件信息
        Map<String, List<Map<String, String>>> components = new HashMap<>();
        
        // 提取Activity
        List<Map<String, String>> activities = new ArrayList<>();
        NodeList activityNodes = root.getElementsByTagName("activity");
        for (int i = 0; i < activityNodes.getLength(); i++) {
            Element activityElement = (Element) activityNodes.item(i);
            Map<String, String> activityInfo = new HashMap<>();
            activityInfo.put("name", activityElement.getAttribute("android:name"));
            activityInfo.put("exported", activityElement.getAttribute("android:exported"));
            activities.add(activityInfo);
        }
        components.put("activities", activities);
        
        // 提取Service
        List<Map<String, String>> services = new ArrayList<>();
        NodeList serviceNodes = root.getElementsByTagName("service");
        for (int i = 0; i < serviceNodes.getLength(); i++) {
            Element serviceElement = (Element) serviceNodes.item(i);
            Map<String, String> serviceInfo = new HashMap<>();
            serviceInfo.put("name", serviceElement.getAttribute("android:name"));
            serviceInfo.put("exported", serviceElement.getAttribute("android:exported"));
            services.add(serviceInfo);
        }
        components.put("services", services);
        
        // 提取BroadcastReceiver
        List<Map<String, String>> receivers = new ArrayList<>();
        NodeList receiverNodes = root.getElementsByTagName("receiver");
        for (int i = 0; i < receiverNodes.getLength(); i++) {
            Element receiverElement = (Element) receiverNodes.item(i);
            Map<String, String> receiverInfo = new HashMap<>();
            receiverInfo.put("name", receiverElement.getAttribute("android:name"));
            receiverInfo.put("exported", receiverElement.getAttribute("android:exported"));
            receivers.add(receiverInfo);
        }
        components.put("receivers", receivers);
        
        // 提取ContentProvider
        List<Map<String, String>> providers = new ArrayList<>();
        NodeList providerNodes = root.getElementsByTagName("provider");
        for (int i = 0; i < providerNodes.getLength(); i++) {
            Element providerElement = (Element) providerNodes.item(i);
            Map<String, String> providerInfo = new HashMap<>();
            providerInfo.put("name", providerElement.getAttribute("android:name"));
            providerInfo.put("exported", providerElement.getAttribute("android:exported"));
            providerInfo.put("authorities", providerElement.getAttribute("android:authorities"));
            providers.add(providerInfo);
        }
        components.put("providers", providers);
        
        details.put("components", components);
        
        // 提取权限组
        List<String> permissionGroups = new ArrayList<>();
        NodeList permissionGroupNodes = root.getElementsByTagName("permission-group");
        for (int i = 0; i < permissionGroupNodes.getLength(); i++) {
            Element permissionGroupElement = (Element) permissionGroupNodes.item(i);
            String permissionGroup = permissionGroupElement.getAttribute("android:name");
            if (!permissionGroup.isEmpty()) {
                permissionGroups.add(permissionGroup);
            }
        }
        details.put("permissionGroups", permissionGroups);
        
        // 提取自定义权限
        List<String> customPermissions = new ArrayList<>();
        NodeList customPermissionNodes = root.getElementsByTagName("permission");
        for (int i = 0; i < customPermissionNodes.getLength(); i++) {
            Element customPermissionElement = (Element) customPermissionNodes.item(i);
            String customPermission = customPermissionElement.getAttribute("android:name");
            if (!customPermission.isEmpty()) {
                customPermissions.add(customPermission);
            }
        }
        details.put("customPermissions", customPermissions);
        
        return details;
    }
    
    /**
     * 统计Smali文件数量
     * @param directory 目录
     * @return Smali文件数量
     */
    private static int countSmaliFiles(File directory) {
        int count = 0;
        File[] files = directory.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isDirectory()) {
                    count += countSmaliFiles(file);
                } else if (file.getName().endsWith(".smali")) {
                    count++;
                }
            }
        }
        return count;
    }
    
    /**
     * 统计资源文件数量
     * @param directory 目录
     * @return 资源文件数量
     */
    private static int countResourceFiles(File directory) {
        int count = 0;
        File[] files = directory.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isDirectory()) {
                    count += countResourceFiles(file);
                } else if (file.getName().endsWith(".xml") || file.getName().endsWith(".png") || file.getName().endsWith(".jpg") || file.getName().endsWith(".jpeg") || file.getName().endsWith(".gif") || file.getName().endsWith(".mp3") || file.getName().endsWith(".mp4")) {
                    count++;
                }
            }
        }
        return count;
    }
    
    /**
     * 分析权限风险
     * @param permissions 权限列表
     * @return 权限分析结果
     */
    private static Map<String, Object> analyzePermissions(List<String> permissions) {
        Map<String, Object> result = new HashMap<>();
        
        // 分类权限
        List<String> dangerousPermissions = new ArrayList<>();
        List<String> normalPermissions = new ArrayList<>();
        List<String> specialPermissions = new ArrayList<>();
        
        // 危险权限列表（示例）
        List<String> dangerousPermissionList = Arrays.asList(
            "android.permission.CAMERA",
            "android.permission.READ_EXTERNAL_STORAGE",
            "android.permission.WRITE_EXTERNAL_STORAGE",
            "android.permission.ACCESS_FINE_LOCATION",
            "android.permission.ACCESS_COARSE_LOCATION",
            "android.permission.READ_CONTACTS",
            "android.permission.WRITE_CONTACTS",
            "android.permission.READ_PHONE_STATE",
            "android.permission.CALL_PHONE",
            "android.permission.SEND_SMS",
            "android.permission.RECEIVE_SMS",
            "android.permission.READ_SMS",
            "android.permission.RECORD_AUDIO"
        );
        
        // 特殊权限列表（示例）
        List<String> specialPermissionList = Arrays.asList(
            "android.permission.SYSTEM_ALERT_WINDOW",
            "android.permission.WRITE_SETTINGS"
        );
        
        for (String permission : permissions) {
            if (dangerousPermissionList.contains(permission)) {
                dangerousPermissions.add(permission);
            } else if (specialPermissionList.contains(permission)) {
                specialPermissions.add(permission);
            } else {
                normalPermissions.add(permission);
            }
        }
        
        result.put("totalCount", permissions.size());
        result.put("dangerousPermissions", dangerousPermissions);
        result.put("dangerousCount", dangerousPermissions.size());
        result.put("normalPermissions", normalPermissions);
        result.put("normalCount", normalPermissions.size());
        result.put("specialPermissions", specialPermissions);
        result.put("specialCount", specialPermissions.size());
        
        // 权限风险评估
        int riskScore = 0;
        riskScore += dangerousPermissions.size() * 3; // 危险权限每个3分
        riskScore += specialPermissions.size() * 2;  // 特殊权限每个2分
        riskScore += normalPermissions.size() * 1;   // 普通权限每个1分
        
        String riskLevel = "低";
        if (riskScore > 20) {
            riskLevel = "高";
        } else if (riskScore > 10) {
            riskLevel = "中";
        }
        
        result.put("riskScore", riskScore);
        result.put("riskLevel", riskLevel);
        
        return result;
    }
    
    /**
     * 分析组件风险
     * @param components 组件列表
     * @return 组件分析结果
     */
    private static Map<String, Object> analyzeComponents(Map<String, List<Map<String, String>>> components) {
        Map<String, Object> result = new HashMap<>();
        
        int exportedComponentsCount = 0;
        List<Map<String, String>> exportedComponents = new ArrayList<>();
        
        // 检查每个组件是否导出
        for (Map.Entry<String, List<Map<String, String>>> entry : components.entrySet()) {
            String componentType = entry.getKey();
            List<Map<String, String>> componentList = entry.getValue();
            
            for (Map<String, String> component : componentList) {
                String exported = component.get("exported");
                if ("true".equals(exported)) {
                    exportedComponentsCount++;
                    Map<String, String> exportedComponent = new HashMap<>(component);
                    exportedComponent.put("type", componentType);
                    exportedComponents.add(exportedComponent);
                }
            }
        }
        
        result.put("exportedComponentsCount", exportedComponentsCount);
        result.put("exportedComponents", exportedComponents);
        
        // 组件风险评估
        String riskLevel = "低";
        if (exportedComponentsCount > 5) {
            riskLevel = "高";
        } else if (exportedComponentsCount > 2) {
            riskLevel = "中";
        }
        
        result.put("riskLevel", riskLevel);
        
        return result;
    }
    
    /**
     * 分析Smali代码
     * @param directory 目录
     * @return 代码分析结果
     */
    private static Map<String, Object> analyzeSmaliCode(File directory) {
        Map<String, Object> result = new HashMap<>();
        
        int smaliFileCount = countSmaliFiles(directory);
        result.put("smaliFileCount", smaliFileCount);
        
        // 检查敏感API调用（示例）
        List<String> sensitiveApis = Arrays.asList(
            "Landroid/telephony/SmsManager;",
            "Landroid/telephony/TelephonyManager;",
            "Landroid/location/LocationManager;",
            "Landroid/content/pm/PackageManager;",
            "Landroid/net/wifi/WifiManager;",
            "Landroid/bluetooth/BluetoothAdapter;",
            "Landroid/os/System;",
            "Ljava/lang/Runtime;",
            "Ljava/io/File;",
            "Landroid/content/Intent;",
            "Landroid/app/NotificationManager;"
        );
        
        Map<String, Integer> sensitiveApiCalls = new HashMap<>();
        searchSensitiveApiCalls(directory, sensitiveApis, sensitiveApiCalls);
        
        result.put("sensitiveApiCalls", sensitiveApiCalls);
        result.put("totalSensitiveApiCalls", sensitiveApiCalls.values().stream().mapToInt(Integer::intValue).sum());
        
        // 代码复杂度评估
        String complexityLevel = "低";
        if (smaliFileCount > 1000) {
            complexityLevel = "高";
        } else if (smaliFileCount > 500) {
            complexityLevel = "中";
        }
        
        result.put("complexityLevel", complexityLevel);
        
        return result;
    }
    
    /**
     * 搜索敏感API调用
     * @param directory 目录
     * @param sensitiveApis 敏感API列表
     * @param sensitiveApiCalls 敏感API调用计数
     */
    private static void searchSensitiveApiCalls(File directory, List<String> sensitiveApis, Map<String, Integer> sensitiveApiCalls) {
        File[] files = directory.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isDirectory()) {
                    searchSensitiveApiCalls(file, sensitiveApis, sensitiveApiCalls);
                } else if (file.getName().endsWith(".smali")) {
                    try {
                        String content = FileUtils.readFileToString(file, "UTF-8");
                        for (String api : sensitiveApis) {
                            if (content.contains(api)) {
                                sensitiveApiCalls.put(api, sensitiveApiCalls.getOrDefault(api, 0) + 1);
                            }
                        }
                    } catch (IOException e) {
                        // 忽略文件读取错误
                    }
                }
            }
        }
    }
    
    /**
     * 分析资源文件
     * @param directory 目录
     * @return 资源分析结果
     */
    private static Map<String, Object> analyzeResourceFiles(File directory) {
        Map<String, Object> result = new HashMap<>();
        
        int resourceFileCount = countResourceFiles(directory);
        result.put("resourceFileCount", resourceFileCount);
        
        // 统计不同类型的资源文件
        Map<String, Integer> resourceTypeCount = new HashMap<>();
        countResourceTypes(directory, resourceTypeCount);
        
        result.put("resourceTypeCount", resourceTypeCount);
        
        return result;
    }
    
    /**
     * 统计资源文件类型
     * @param directory 目录
     * @param resourceTypeCount 资源类型计数
     */
    private static void countResourceTypes(File directory, Map<String, Integer> resourceTypeCount) {
        File[] files = directory.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isDirectory()) {
                    countResourceTypes(file, resourceTypeCount);
                } else {
                    String extension = getFileExtension(file.getName());
                    if (!extension.isEmpty()) {
                        resourceTypeCount.put(extension, resourceTypeCount.getOrDefault(extension, 0) + 1);
                    }
                }
            }
        }
    }
    
    /**
     * 获取文件扩展名
     * @param fileName 文件名
     * @return 扩展名
     */
    private static String getFileExtension(String fileName) {
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex > 0 && dotIndex < fileName.length() - 1) {
            return fileName.substring(dotIndex + 1).toLowerCase();
        }
        return "";
    }
    
    /**
     * 生成安全报告
     * @param analysisResult 分析结果
     * @return 安全报告
     */
    private static Map<String, Object> generateSecurityReport(Map<String, Object> analysisResult) {
        Map<String, Object> report = new HashMap<>();
        
        // 总体风险评估
        int totalRiskScore = 0;
        
        // 权限风险
        Map<String, Object> permissionAnalysis = (Map<String, Object>) analysisResult.get("permissionAnalysis");
        if (permissionAnalysis != null) {
            totalRiskScore += (int) permissionAnalysis.getOrDefault("riskScore", 0);
        }
        
        // 组件风险
        Map<String, Object> componentAnalysis = (Map<String, Object>) analysisResult.get("componentAnalysis");
        if (componentAnalysis != null) {
            int exportedComponentsCount = (int) componentAnalysis.getOrDefault("exportedComponentsCount", 0);
            totalRiskScore += exportedComponentsCount * 2;
        }
        
        // 代码风险
        Map<String, Object> codeAnalysis = (Map<String, Object>) analysisResult.get("codeAnalysis");
        if (codeAnalysis != null) {
            int totalSensitiveApiCalls = (int) codeAnalysis.getOrDefault("totalSensitiveApiCalls", 0);
            totalRiskScore += totalSensitiveApiCalls;
        }
        
        // 总体风险级别
        String overallRiskLevel = "低";
        if (totalRiskScore > 50) {
            overallRiskLevel = "高";
        } else if (totalRiskScore > 20) {
            overallRiskLevel = "中";
        }
        
        report.put("overallRiskScore", totalRiskScore);
        report.put("overallRiskLevel", overallRiskLevel);
        
        // 安全建议
        List<String> recommendations = new ArrayList<>();
        
        if (permissionAnalysis != null) {
            int dangerousCount = (int) permissionAnalysis.getOrDefault("dangerousCount", 0);
            if (dangerousCount > 5) {
                recommendations.add("减少危险权限的使用，只申请必要的权限");
            }
        }
        
        if (componentAnalysis != null) {
            int exportedComponentsCount = (int) componentAnalysis.getOrDefault("exportedComponentsCount", 0);
            if (exportedComponentsCount > 3) {
                recommendations.add("减少导出组件的数量，只导出必要的组件");
            }
        }
        
        if (codeAnalysis != null) {
            int totalSensitiveApiCalls = (int) codeAnalysis.getOrDefault("totalSensitiveApiCalls", 0);
            if (totalSensitiveApiCalls > 10) {
                recommendations.add("审查敏感API的使用，确保安全调用");
            }
        }
        
        if (recommendations.isEmpty()) {
            recommendations.add("应用安全性良好，建议定期进行安全检查");
        }
        
        report.put("recommendations", recommendations);
        
        return report;
    }

}