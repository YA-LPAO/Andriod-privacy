package com.example.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin(origins = "http://localhost:5173")
public class AiController {
    // 讯飞星火X1 API配置
    private static final String API_URL = "https://spark-api-open.xf-yun.com/x2/chat/completions";
    private static final String API_KEY = "IZcatMrUvChVqnuxiJSh:NdzmivVmkfTunZlxgRae";
    private static final String MODEL = "x1";

    @PostMapping("/api/ai/analyze")
    public ResponseEntity<Map<String, Object>> analyzePermissions(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 提取请求数据
            List<String> permissions = (List<String>) request.get("permissions");
            List<Map<String, Object>> permissionRisks = (List<Map<String, Object>>) request.get("permissionRisks");
            int overallRiskScore = (int) request.get("overallRiskScore");
            String overallRiskLevel = (String) request.get("overallRiskLevel");
            
            // 调用真实的AI API进行分析
            Map<String, Object> aiAnalysisResult = callSparkX1ApiForAnalysis(permissions, permissionRisks, overallRiskScore, overallRiskLevel);
            
            // 构建响应
            response.put("status", "success");
            response.put("message", "AI分析成功");
            response.put("suggestions", aiAnalysisResult.get("suggestions"));
            response.put("riskAssessment", aiAnalysisResult.get("riskAssessment"));
            response.put("recommendations", aiAnalysisResult.get("recommendations"));
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "AI分析失败: " + e.getMessage());
            response.put("suggestions", new ArrayList<>());
            response.put("riskAssessment", "无法获取AI分析结果");
            response.put("recommendations", new ArrayList<>());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @PostMapping("/api/ai/chat")
    public ResponseEntity<Map<String, Object>> chatWithAi(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 提取请求数据
            List<Map<String, Object>> messages = (List<Map<String, Object>>) request.get("messages");
            String userMessage = "";
            
            // 获取用户的最新消息
            if (messages != null && !messages.isEmpty()) {
                for (Map<String, Object> message : messages) {
                    if ("user".equals(message.get("role"))) {
                        userMessage = (String) message.get("content");
                    }
                }
            }
            
            // 生成AI回复
            String aiResponse = generateAiResponse(userMessage);
            
            // 构建响应
            Map<String, Object> choice = new HashMap<>();
            Map<String, Object> aiMessage = new HashMap<>();
            aiMessage.put("role", "assistant");
            aiMessage.put("content", aiResponse);
            choice.put("message", aiMessage);
            
            List<Map<String, Object>> choices = new ArrayList<>();
            choices.add(choice);
            
            response.put("choices", choices);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("error", "AI聊天失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * 生成AI回复
     */
    private String generateAiResponse(String userMessage) {
        try {
            // 调用讯飞星火X1 API
            return callSparkX1Api(userMessage);
        } catch (Exception e) {
            e.printStackTrace();
            // 失败时返回默认回复
            return "抱歉，AI服务暂时不可用，请稍后再试。\n\n您可以问我关于：\n- 应用权限的安全性\n- 上传速度优化\n- 应用风险分析\n- 安全最佳实践";
        }
    }
    
    /**
     * 调用讯飞星火X1 API进行权限分析
     */
    private Map<String, Object> callSparkX1ApiForAnalysis(List<String> permissions, List<Map<String, Object>> permissionRisks, int overallRiskScore, String overallRiskLevel) throws Exception {
        // 构建分析prompt
        StringBuilder prompt = new StringBuilder();
        prompt.append("请对以下Android应用的权限配置进行安全分析：\n\n");
        prompt.append("1. 权限列表：\n");
        for (String permission : permissions) {
            prompt.append("   - " + permission + "\n");
        }
        prompt.append("\n2. 风险评估：\n");
        prompt.append("   - 整体风险评分：" + overallRiskScore + "\n");
        prompt.append("   - 整体风险等级：" + overallRiskLevel + "\n");
        prompt.append("\n3. 权限风险详情：\n");
        for (Map<String, Object> risk : permissionRisks) {
            prompt.append("   - 权限：" + risk.get("permission") + "，风险等级：" + risk.get("riskLevel") + "，风险评分：" + risk.get("riskScore") + "\n");
        }
        prompt.append("\n请提供以下分析结果：\n");
        prompt.append("1. 风险评估：简要总结应用的整体风险状况\n");
        prompt.append("2. 建议：针对应用权限配置的具体建议\n");
        prompt.append("3. 推荐措施：基于风险等级的改进措施\n");
        prompt.append("\n请以JSON格式返回结果，包含以下字段：\n");
        prompt.append("{\n");
        prompt.append("  \"riskAssessment\": \"风险评估内容\",\n");
        prompt.append("  \"suggestions\": [\"建议1\", \"建议2\", ...],\n");
        prompt.append("  \"recommendations\": [\"推荐措施1\", \"推荐措施2\", ...]\n");
        prompt.append("}");
        
        // 创建请求数据
        Map<String, Object> requestData = new HashMap<>();
        requestData.put("user", "android-privacy-user");
        requestData.put("model", MODEL);
        
        // 创建messages数组
        List<Map<String, Object>> messages = new ArrayList<>();
        
        // 添加系统消息
        Map<String, Object> systemMessage = new HashMap<>();
        systemMessage.put("role", "system");
        systemMessage.put("content", "你是一个Android应用安全分析专家，专门分析应用的权限配置和安全风险。");
        messages.add(systemMessage);
        
        // 添加用户消息
        Map<String, Object> userMessageObj = new HashMap<>();
        userMessageObj.put("role", "user");
        userMessageObj.put("content", prompt.toString());
        messages.add(userMessageObj);
        
        requestData.put("messages", messages);
        requestData.put("stream", false);
        requestData.put("max_tokens", 4096);
        requestData.put("temperature", 0.7);
        
        // 转换为JSON字符串
        ObjectMapper objectMapper = new ObjectMapper();
        String jsonString = objectMapper.writeValueAsString(requestData);
        
        // 创建HTTP连接
        URL url = new URL(API_URL);
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setRequestMethod("POST");
        con.setRequestProperty("Content-Type", "application/json");
        con.setRequestProperty("Authorization", "Bearer " + API_KEY);
        con.setDoOutput(true);
        
        // 发送请求
        OutputStream os = con.getOutputStream();
        os.write(jsonString.getBytes());
        os.flush();
        os.close();
        
        // 读取响应
        int responseCode = con.getResponseCode();
        System.out.println("Response Code: " + responseCode);
        
        BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream()));
        String inputLine;
        StringBuilder response = new StringBuilder();
        
        while ((inputLine = in.readLine()) != null) {
            response.append(inputLine);
        }
        in.close();
        
        // 解析响应
        Map<String, Object> responseData = objectMapper.readValue(response.toString(), Map.class);
        List<Map<String, Object>> choices = (List<Map<String, Object>>) responseData.get("choices");
        if (choices != null && !choices.isEmpty()) {
            Map<String, Object> choice = choices.get(0);
            Map<String, Object> message = (Map<String, Object>) choice.get("message");
            String content = (String) message.get("content");
            
            // 提取JSON部分
            int startIndex = content.indexOf("{");
            int endIndex = content.lastIndexOf("}") + 1;
            if (startIndex != -1 && endIndex != -1) {
                String jsonPart = content.substring(startIndex, endIndex);
                return objectMapper.readValue(jsonPart, Map.class);
            }
        }
        
        // 失败时返回默认结果
        Map<String, Object> defaultResult = new HashMap<>();
        defaultResult.put("riskAssessment", "无法获取AI分析结果");
        defaultResult.put("suggestions", new ArrayList<>());
        defaultResult.put("recommendations", new ArrayList<>());
        return defaultResult;
    }
    
    /**
     * 调用讯飞星火X1 API
     */
    private String callSparkX1Api(String userMessage) throws Exception {
        // 创建请求数据
        Map<String, Object> requestData = new HashMap<>();
        requestData.put("user", "android-privacy-user");
        requestData.put("model", MODEL);
        
        // 创建messages数组
        List<Map<String, Object>> messages = new ArrayList<>();
        
        // 添加用户消息
        Map<String, Object> userMessageObj = new HashMap<>();
        userMessageObj.put("role", "user");
        userMessageObj.put("content", userMessage);
        messages.add(userMessageObj);
        
        requestData.put("messages", messages);
        requestData.put("stream", false);
        requestData.put("max_tokens", 4096);
        requestData.put("temperature", 0.7);
        
        // 转换为JSON字符串
        ObjectMapper objectMapper = new ObjectMapper();
        String jsonString = objectMapper.writeValueAsString(requestData);
        
        // 创建HTTP连接
        URL url = new URL(API_URL);
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setRequestMethod("POST");
        con.setRequestProperty("Content-Type", "application/json");
        con.setRequestProperty("Authorization", "Bearer " + API_KEY);
        con.setDoOutput(true);
        
        // 发送请求
        OutputStream os = con.getOutputStream();
        os.write(jsonString.getBytes());
        os.flush();
        os.close();
        
        // 读取响应
        int responseCode = con.getResponseCode();
        System.out.println("Response Code: " + responseCode);
        
        BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream()));
        String inputLine;
        StringBuilder response = new StringBuilder();
        
        while ((inputLine = in.readLine()) != null) {
            response.append(inputLine);
        }
        in.close();
        
        // 解析响应
        Map<String, Object> responseData = objectMapper.readValue(response.toString(), Map.class);
        List<Map<String, Object>> choices = (List<Map<String, Object>>) responseData.get("choices");
        if (choices != null && !choices.isEmpty()) {
            Map<String, Object> choice = choices.get(0);
            Map<String, Object> message = (Map<String, Object>) choice.get("message");
            return (String) message.get("content");
        }
        
        return "抱歉，无法获取AI回复，请稍后再试。";
    }

    /**
     * 生成风险评估
     */
    private String generateRiskAssessment(List<String> permissions, List<Map<String, Object>> permissionRisks, int overallRiskScore, String overallRiskLevel) {
        StringBuilder assessment = new StringBuilder();
        
        assessment.append("基于对应用权限的分析，该应用的整体风险等级为").append(overallRiskLevel).append("，风险评分为").append(overallRiskScore).append("。");
        
        // 分析高风险权限
        long highRiskCount = permissionRisks.stream()
                .filter(risk -> "high".equals(risk.get("riskLevel")) || "critical".equals(risk.get("riskLevel")))
                .count();
        
        if (highRiskCount > 0) {
            assessment.append(" 应用包含").append(highRiskCount).append("个高风险权限，需要特别关注。");
        } else {
            assessment.append(" 应用的权限配置相对安全，没有高风险权限。");
        }
        
        return assessment.toString();
    }

    /**
     * 生成建议
     */
    private List<String> generateSuggestions(List<String> permissions, List<Map<String, Object>> permissionRisks, int overallRiskScore, String overallRiskLevel) {
        List<String> suggestions = new ArrayList<>();
        
        // 检查是否包含敏感权限
        if (permissions.contains("android.permission.ACCESS_FINE_LOCATION")) {
            suggestions.add("应用请求了精确位置权限，建议仅在必要时使用，并提供位置权限的使用说明。");
        }
        
        if (permissions.contains("android.permission.CAMERA")) {
            suggestions.add("应用请求了相机权限，建议仅在必要时使用，并确保用户知情同意。");
        }
        
        if (permissions.contains("android.permission.RECORD_AUDIO")) {
            suggestions.add("应用请求了录音权限，建议仅在必要时使用，并确保用户知情同意。");
        }
        
        if (permissions.contains("android.permission.READ_CONTACTS")) {
            suggestions.add("应用请求了读取联系人权限，建议仅在必要时使用，并提供隐私政策说明。");
        }
        
        if (permissions.contains("android.permission.READ_SMS")) {
            suggestions.add("应用请求了读取短信权限，这是高风险权限，建议评估是否真的需要此权限。");
        }
        
        if (permissions.contains("android.permission.CALL_PHONE")) {
            suggestions.add("应用请求了拨打电话权限，建议仅在必要时使用，并确保用户知情同意。");
        }
        
        if (permissions.contains("android.permission.SEND_SMS")) {
            suggestions.add("应用请求了发送短信权限，建议仅在必要时使用，并确保用户知情同意。");
        }
        
        if (permissions.contains("android.permission.INSTALL_PACKAGES")) {
            suggestions.add("应用请求了安装应用权限，这是严重风险权限，建议评估是否真的需要此权限。");
        }
        
        if (suggestions.isEmpty()) {
            suggestions.add("应用的权限配置相对合理，没有发现明显的风险点。");
        }
        
        return suggestions;
    }

    /**
     * 生成推荐措施
     */
    private List<String> generateRecommendations(List<String> permissions, List<Map<String, Object>> permissionRisks, int overallRiskScore, String overallRiskLevel) {
        List<String> recommendations = new ArrayList<>();
        
        // 基于风险等级提供不同的建议
        if (overallRiskScore >= 80) {
            recommendations.add("建议全面审查应用权限，移除不必要的高风险权限。");
            recommendations.add("考虑使用权限组或运行时权限，仅在必要时请求权限。");
            recommendations.add("添加详细的隐私政策，说明权限的使用目的。");
            recommendations.add("考虑使用替代方案，减少对敏感权限的依赖。");
        } else if (overallRiskScore >= 60) {
            recommendations.add("建议审查高风险权限的使用必要性。");
            recommendations.add("添加权限使用说明，提高用户信任度。");
            recommendations.add("考虑使用运行时权限，仅在必要时请求权限。");
        } else if (overallRiskScore >= 40) {
            recommendations.add("建议定期审查权限使用情况，确保权限使用合理。");
            recommendations.add("考虑添加权限使用说明，提高用户信任度。");
        } else {
            recommendations.add("保持当前的权限配置，定期审查权限使用情况。");
        }
        
        return recommendations;
    }

}