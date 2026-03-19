package com.example.controller;

import com.example.utils.ApkParser;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin(origins = "http://localhost:5173")
public class UploadController {

    @PostMapping("/api/upload")
    public ResponseEntity<Map<String, Object>> uploadFile(@RequestParam("file") MultipartFile file) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 检查文件类型
            if (!file.getOriginalFilename().endsWith(".apk")) {
                response.put("status", "error");
                response.put("message", "请上传APK格式的文件");
                return ResponseEntity.badRequest().body(response);
            }
            
            // 保存文件到临时目录
            File tempFile = File.createTempFile("temp", ".apk");
            file.transferTo(tempFile);
            
            try {
                // 解析APK文件，提取权限
                List<String> permissions = ApkParser.extractPermissions(tempFile);
                
                // 构建响应
                response.put("status", "success");
                response.put("message", "文件上传成功");
                response.put("fileName", file.getOriginalFilename());
                response.put("permissions", permissions);
                response.put("permissionCount", permissions.size());
                
                return ResponseEntity.ok(response);
            } finally {
                // 清理临时文件
                tempFile.delete();
            }
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "文件上传失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    @PostMapping("/api/deep-analyze")
    public ResponseEntity<Map<String, Object>> deepAnalyze(@RequestParam("file") MultipartFile file) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 检查文件类型
            if (!file.getOriginalFilename().endsWith(".apk")) {
                response.put("status", "error");
                response.put("message", "请上传APK格式的文件");
                return ResponseEntity.badRequest().body(response);
            }
            
            // 保存文件到临时目录
            File tempFile = File.createTempFile("temp", ".apk");
            file.transferTo(tempFile);
            
            try {
                // 深度分析APK文件
                Map<String, Object> analysisResult = ApkParser.deepAnalyze(tempFile);
                
                // 构建响应
                response.put("status", "success");
                response.put("message", "深度分析成功");
                response.put("fileName", file.getOriginalFilename());
                response.put("analysis", analysisResult);
                
                return ResponseEntity.ok(response);
            } finally {
                // 清理临时文件
                tempFile.delete();
            }
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "深度分析失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

}