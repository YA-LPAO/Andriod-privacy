import axios from 'axios';
import { PermissionRisk } from '../utils/RiskAnalyzer';

// AI分析请求接口
interface AiAnalysisRequest {
  permissions: string[];
  permissionRisks: PermissionRisk[];
  overallRiskScore: number;
  overallRiskLevel: string;
}

// AI分析响应接口
interface AiAnalysisResponse {
  status: string;
  message: string;
  suggestions: string[];
  riskAssessment: string;
  recommendations: string[];
}

/**
 * 调用后端AI分析接口
 * @param data 风险分析数据
 * @returns AI分析结果
 */
export const getAiAnalysis = async (data: AiAnalysisRequest): Promise<AiAnalysisResponse> => {
  try {
    const response = await axios.post<AiAnalysisResponse>('http://localhost:8080/api/ai/analyze', data, {
      headers: {
        'Content-Type': 'application/json'
      }
    });
    return response.data;
  } catch (error) {
    console.error('AI分析失败:', error);
    // 返回默认响应，避免前端崩溃
    return {
      status: 'error',
      message: 'AI分析失败，请稍后重试',
      suggestions: [],
      riskAssessment: '无法获取AI分析结果',
      recommendations: []
    };
  }
};
