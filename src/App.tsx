import React, { useState } from 'react';
import axios from 'axios';
import { translatePermission } from './utils/PermissionTranslator';
import {
  Chart as ChartJS,
  CategoryScale,
  LinearScale,
  BarElement,
  Title,
  Tooltip,
  Legend
} from 'chart.js';
import { Bar } from 'react-chartjs-2';
import {
  analyzePermissionsRisk,
  calculateOverallRiskScore,
  getOverallRiskLevel,
  getRiskLevelColor,
  getRiskLevelLabel,
  generateRiskChartData,
  PermissionRisk
} from './utils/RiskAnalyzer';
import { getAiAnalysis } from './services/aiService';
import AiAssistant from './components/AiAssistant';

// 注册Chart.js组件
ChartJS.register(
  CategoryScale,
  LinearScale,
  BarElement,
  Title,
  Tooltip,
  Legend
);

interface PermissionResponse {
  status: string;
  message: string;
  fileName?: string;
  permissions?: string[];
  permissionCount?: number;
}

function App() {
  const [file, setFile] = useState<File | null>(null);
  const [uploading, setUploading] = useState(false);
  const [uploadStatus, setUploadStatus] = useState<string>('');
  const [progress, setProgress] = useState(0);
  const [parsing, setParsing] = useState(false);
  const [analyzing, setAnalyzing] = useState(false);
  const [deepAnalyzing, setDeepAnalyzing] = useState(false);
  const [permissions, setPermissions] = useState<string[]>([]);
  const [permissionCount, setPermissionCount] = useState(0);
  const [permissionRisks, setPermissionRisks] = useState<PermissionRisk[]>([]);
  const [overallRiskScore, setOverallRiskScore] = useState(0);
  const [overallRiskLevel, setOverallRiskLevel] = useState<string>('');
  const [riskChartData, setRiskChartData] = useState<any>(null);
  const [aiAnalysis, setAiAnalysis] = useState<any>(null);
  const [deepAnalysis, setDeepAnalysis] = useState<any>(null);
  const [startTime, setStartTime] = useState<number | null>(null);
  const [totalTime, setTotalTime] = useState<number | null>(null);

  const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    if (e.target.files && e.target.files[0]) {
      const selectedFile = e.target.files[0];
      // 检查文件类型是否为APK
      if (selectedFile.name.endsWith('.apk')) {
        setFile(selectedFile);
        setUploadStatus('');
        setUploading(false);
        setParsing(false);
        setAnalyzing(false);
        setDeepAnalyzing(false);
        setProgress(0);
        setPermissions([]);
        setPermissionCount(0);
        setPermissionRisks([]);
        setOverallRiskScore(0);
        setOverallRiskLevel('');
        setRiskChartData(null);
        setAiAnalysis(null);
        setDeepAnalysis(null);
        setStartTime(null);
        setTotalTime(null);
      } else {
        setUploadStatus('请上传APK格式的文件');
        setFile(null);
        setUploading(false);
        setParsing(false);
        setAnalyzing(false);
        setDeepAnalyzing(false);
        setProgress(0);
        setPermissions([]);
        setPermissionCount(0);
        setPermissionRisks([]);
        setOverallRiskScore(0);
        setOverallRiskLevel('');
        setRiskChartData(null);
        setAiAnalysis(null);
        setDeepAnalysis(null);
        setStartTime(null);
        setTotalTime(null);
      }
    }
  };

  const handleUpload = async () => {
    if (!file) {
      setUploadStatus('请先选择文件');
      return;
    }

    setStartTime(Date.now());
    setTotalTime(null);
    setUploading(true);
    setUploadStatus('上传中...');
    setProgress(0);
    setParsing(false);
    setPermissions([]);
    setPermissionCount(0);
    setPermissionRisks([]);
    setOverallRiskScore(0);
    setOverallRiskLevel('');
    setRiskChartData(null);

    const formData = new FormData();
    formData.append('file', file);

    try {
      const response = await axios.post<PermissionResponse>('http://localhost:8080/api/upload', formData, {
        headers: {
          'Content-Type': 'multipart/form-data'
        },
        onUploadProgress: (progressEvent) => {
          if (progressEvent.total) {
            const percentCompleted = Math.round((progressEvent.loaded * 100) / progressEvent.total);
            // 确保进度条从0开始，逐渐增加
            if (percentCompleted > 0 && percentCompleted < 100) {
              setProgress(percentCompleted);
            }
          }
        }
      });

      setUploading(false);
      setUploadStatus('上传完成，正在解析...');
      setParsing(true);
      
      // 模拟解析过程（实际解析在后端完成，这里只是为了展示状态）
      await new Promise(resolve => setTimeout(resolve, 1000));
      
      console.log('上传成功:', response.data);
      
      // 提取权限信息
      if (response.data.permissions) {
        setPermissions(response.data.permissions);
        setPermissionCount(response.data.permissionCount || 0);
        
        // 分析权限风险
        const risks = analyzePermissionsRisk(response.data.permissions);
        // 填充权限翻译
        const risksWithTranslation = risks.map(risk => ({
          ...risk,
          translation: translatePermission(risk.permission)
        }));
        setPermissionRisks(risksWithTranslation);
        
        // 计算整体风险
        const score = calculateOverallRiskScore(risksWithTranslation);
        setOverallRiskScore(score);
        const level = getOverallRiskLevel(score);
        setOverallRiskLevel(getRiskLevelLabel(level));
        
        // 生成图表数据
        const chartData = generateRiskChartData(risksWithTranslation);
        setRiskChartData(chartData);
        
        setUploadStatus('解析完成，正在进行AI分析...');
        setParsing(false);
        setAnalyzing(true);
        
        // 调用AI API进行风险分析
        const aiData = {
          permissions: response.data.permissions,
          permissionRisks: risksWithTranslation,
          overallRiskScore: score,
          overallRiskLevel: getRiskLevelLabel(level)
        };
        
        const aiResult = await getAiAnalysis(aiData);
        setAiAnalysis(aiResult);
        
        if (startTime) {
          setTotalTime(Date.now() - startTime);
        }
        
        setUploadStatus('分析完成，正在进行深度分析...');
        // 上传完成后自动进行深度分析
        setTimeout(() => {
          handleDeepAnalyze();
        }, 1000);
      } else {
        setUploadStatus('解析失败，未找到权限信息');
      }
    } catch (error) {
      setUploadStatus('上传失败，请重试');
      console.error('上传失败:', error);
      setPermissions([]);
      setPermissionCount(0);
      setPermissionRisks([]);
      setOverallRiskScore(0);
      setOverallRiskLevel('');
      setRiskChartData(null);
      setAiAnalysis(null);
    } finally {
      setUploading(false);
      setParsing(false);
      setAnalyzing(false);
    }
  };
  
  const handleDeepAnalyze = async () => {
    if (!file) {
      setUploadStatus('请先选择文件');
      return;
    }

    setStartTime(Date.now());
    setTotalTime(null);
    setDeepAnalyzing(true);
    setUploadStatus('正在进行深度分析...');
    setProgress(0);

    const formData = new FormData();
    formData.append('file', file);

    try {
      const response = await axios.post('http://localhost:8080/api/deep-analyze', formData, {
        headers: {
          'Content-Type': 'multipart/form-data'
        },
        onUploadProgress: (progressEvent) => {
          if (progressEvent.total) {
            const percentCompleted = Math.round((progressEvent.loaded * 100) / progressEvent.total);
            if (percentCompleted > 0 && percentCompleted < 100) {
              setProgress(percentCompleted);
            }
          }
        }
      });

      setDeepAnalyzing(false);
      setUploadStatus('深度分析完成！');
      
      console.log('深度分析成功:', response.data);
      
      if (response.data.analysis) {
        setDeepAnalysis(response.data.analysis);
      }
      
      if (startTime) {
        setTotalTime(Date.now() - startTime);
      }
    } catch (error) {
      setUploadStatus('深度分析失败，请重试');
      console.error('深度分析失败:', error);
      setDeepAnalysis(null);
    } finally {
      setDeepAnalyzing(false);
    }
  };

  return (
    <div className="app">
      <h1>Android Secure Analyzer Pro</h1>
      <div className="upload-container">
        <input
          type="file"
          accept=".apk"
          onChange={handleFileChange}
          disabled={uploading}
        />
        {file && (
          <div className="file-info">
            <p>文件名: {file.name}</p>
            <p>文件大小: {(file.size / 1024 / 1024).toFixed(2)} MB</p>
          </div>
        )}
        <button 
          onClick={handleUpload} 
          disabled={!file || uploading || parsing || analyzing || deepAnalyzing}
          className="upload-btn"
        >
          {uploading ? '上传中...' : parsing ? '解析中...' : analyzing ? '分析中...' : deepAnalyzing ? '深度分析中...' : '上传'}
        </button>
        {(uploading || parsing || analyzing || deepAnalyzing) && (
          <div className="progress-bar">
            <div 
              className="progress-fill" 
              style={{ width: `${(uploading || deepAnalyzing) ? progress : '100%'}` }}
            ></div>
          </div>
        )}
        {uploadStatus && (
          <p className={`status ${uploadStatus.includes('成功') ? 'success' : 'error'}`}>
            {uploadStatus}
            {totalTime && uploadStatus.includes('分析完成') && (
              <span className="total-time"> 总耗时: {(totalTime / 1000).toFixed(2)} 秒</span>
            )}
          </p>
        )}
        
        {/* 权限信息展示 */}
        {permissions.length > 0 && (
          <div className="permissions-container">
            <h2>权限列表</h2>
            <p className="permission-count">共 {permissionCount} 个权限</p>
            <ul className="permissions-list">
              {permissionRisks.map((risk, index) => (
                <li key={index} className="permission-item">
                  <span className="permission-name">{risk.translation}</span>
                  <span className="permission-original">{risk.permission}</span>
                  <span className={`risk-badge risk-${risk.riskLevel}`}>
                    {getRiskLevelLabel(risk.riskLevel)} ({risk.riskScore})
                  </span>
                  <span className="risk-description">{risk.description}</span>
                </li>
              ))}
            </ul>
          </div>
        )}
        
        {/* 风险分析结果 */}
        {permissionRisks.length > 0 && (
          <div className="risk-analysis-container">
            <h2>风险分析</h2>
            <div className="overall-risk">
              <h3>整体风险评估</h3>
              <div className="risk-score">
                <span className="score-value">{overallRiskScore}</span>
                <span className="score-level" style={{ color: getRiskLevelColor(getOverallRiskLevel(overallRiskScore)) }}>
                  {overallRiskLevel}
                </span>
              </div>
            </div>
            
            {/* 风险图表 */}
            <div className="risk-chart">
              <h3>风险分布</h3>
              {riskChartData && (
                <div className="chart-container">
                  <Bar data={riskChartData} options={{
                    responsive: true,
                    plugins: {
                      legend: {
                        position: 'top' as const,
                      },
                      title: {
                        display: true,
                        text: '权限风险分布'
                      }
                    }
                  }} />
                </div>
              )}
            </div>
          </div>
        )}
        
        {/* AI分析结果 */}
        {aiAnalysis && (
          <div className="ai-analysis-container">
            <h2>AI分析建议</h2>
            
            <div className="ai-risk-assessment">
              <h3>风险评估</h3>
              <p className="ai-assessment-text">{aiAnalysis.riskAssessment}</p>
            </div>
            
            <div className="ai-suggestions">
              <h3>建议</h3>
              {aiAnalysis.suggestions.length > 0 ? (
                <ul className="suggestions-list">
                  {aiAnalysis.suggestions.map((suggestion: string, index: number) => (
                    <li key={index} className="suggestion-item">{suggestion}</li>
                  ))}
                </ul>
              ) : (
                <p>暂无建议</p>
              )}
            </div>
            
            <div className="ai-recommendations">
              <h3>推荐措施</h3>
              {aiAnalysis.recommendations.length > 0 ? (
                <ul className="recommendations-list">
                  {aiAnalysis.recommendations.map((recommendation: string, index: number) => (
                    <li key={index} className="recommendation-item">{recommendation}</li>
                  ))}
                </ul>
              ) : (
                <p>暂无推荐措施</p>
              )}
            </div>
          </div>
        )}
        
        {/* 深度分析结果 */}
        {deepAnalysis && (
          <div className="deep-analysis-container">
            <h2>深度分析结果</h2>
            
            {deepAnalysis.manifest && (
              <div className="manifest-analysis">
                <h3>应用基本信息</h3>
                <div className="manifest-details">
                  {deepAnalysis.manifest.packageName && (
                    <p><strong>包名:</strong> {deepAnalysis.manifest.packageName}</p>
                  )}
                  {deepAnalysis.manifest.versionName && (
                    <p><strong>版本名称:</strong> {deepAnalysis.manifest.versionName}</p>
                  )}
                  {deepAnalysis.manifest.versionCode && (
                    <p><strong>版本代码:</strong> {deepAnalysis.manifest.versionCode}</p>
                  )}
                </div>
                
                <h3>组件信息</h3>
                <div className="components-analysis">
                  {deepAnalysis.manifest.components && (
                    <div>
                      {deepAnalysis.manifest.components.activities && deepAnalysis.manifest.components.activities.length > 0 && (
                        <div className="component-section">
                          <h4>Activities ({deepAnalysis.manifest.components.activities.length})</h4>
                          <ul className="component-list">
                            {deepAnalysis.manifest.components.activities.map((activity: any, index: number) => (
                              <li key={index}>
                                {activity.name}
                                {activity.exported && (
                                  <span className="exported-badge">{activity.exported}</span>
                                )}
                              </li>
                            ))}
                          </ul>
                        </div>
                      )}
                      
                      {deepAnalysis.manifest.components.services && deepAnalysis.manifest.components.services.length > 0 && (
                        <div className="component-section">
                          <h4>Services ({deepAnalysis.manifest.components.services.length})</h4>
                          <ul className="component-list">
                            {deepAnalysis.manifest.components.services.map((service: any, index: number) => (
                              <li key={index}>
                                {service.name}
                                {service.exported && (
                                  <span className="exported-badge">{service.exported}</span>
                                )}
                              </li>
                            ))}
                          </ul>
                        </div>
                      )}
                      
                      {deepAnalysis.manifest.components.receivers && deepAnalysis.manifest.components.receivers.length > 0 && (
                        <div className="component-section">
                          <h4>Broadcast Receivers ({deepAnalysis.manifest.components.receivers.length})</h4>
                          <ul className="component-list">
                            {deepAnalysis.manifest.components.receivers.map((receiver: any, index: number) => (
                              <li key={index}>
                                {receiver.name}
                                {receiver.exported && (
                                  <span className="exported-badge">{receiver.exported}</span>
                                )}
                              </li>
                            ))}
                          </ul>
                        </div>
                      )}
                      
                      {deepAnalysis.manifest.components.providers && deepAnalysis.manifest.components.providers.length > 0 && (
                        <div className="component-section">
                          <h4>Content Providers ({deepAnalysis.manifest.components.providers.length})</h4>
                          <ul className="component-list">
                            {deepAnalysis.manifest.components.providers.map((provider: any, index: number) => (
                              <li key={index}>
                                {provider.name}
                                {provider.exported && (
                                  <span className="exported-badge">{provider.exported}</span>
                                )}
                                {provider.authorities && (
                                  <span className="authority-badge">{provider.authorities}</span>
                                )}
                              </li>
                            ))}
                          </ul>
                        </div>
                      )}
                    </div>
                  )}
                </div>
                
                {deepAnalysis.manifest.customPermissions && deepAnalysis.manifest.customPermissions.length > 0 && (
                  <div className="custom-permissions">
                    <h3>自定义权限 ({deepAnalysis.manifest.customPermissions.length})</h3>
                    <ul className="permission-list">
                      {deepAnalysis.manifest.customPermissions.map((permission: string, index: number) => (
                        <li key={index}>{permission}</li>
                      ))}
                    </ul>
                  </div>
                )}
              </div>
            )}
            
            {/* 权限分析 */}
            {deepAnalysis.permissionAnalysis && (
              <div className="permission-analysis">
                <h3>权限分析</h3>
                <div className="permission-stats">
                  <p><strong>总权限数:</strong> {deepAnalysis.permissionAnalysis.totalCount}</p>
                  <p><strong>危险权限数:</strong> {deepAnalysis.permissionAnalysis.dangerousCount}</p>
                  <p><strong>普通权限数:</strong> {deepAnalysis.permissionAnalysis.normalCount}</p>
                  <p><strong>特殊权限数:</strong> {deepAnalysis.permissionAnalysis.specialCount}</p>
                  <p><strong>权限风险评分:</strong> {deepAnalysis.permissionAnalysis.riskScore}</p>
                  <p><strong>权限风险级别:</strong> <span className={`risk-badge risk-${deepAnalysis.permissionAnalysis.riskLevel === '高' ? 'critical' : deepAnalysis.permissionAnalysis.riskLevel === '中' ? 'high' : 'low'}`}>{deepAnalysis.permissionAnalysis.riskLevel}</span></p>
                </div>
                
                {deepAnalysis.permissionAnalysis.dangerousPermissions && deepAnalysis.permissionAnalysis.dangerousPermissions.length > 0 && (
                  <div className="dangerous-permissions">
                    <h4>危险权限</h4>
                    <ul className="permission-list">
                      {deepAnalysis.permissionAnalysis.dangerousPermissions.map((permission: string, index: number) => (
                        <li key={index}>{permission}</li>
                      ))}
                    </ul>
                  </div>
                )}
              </div>
            )}
            
            {/* 组件分析 */}
            {deepAnalysis.componentAnalysis && (
              <div className="component-analysis">
                <h3>组件分析</h3>
                <div className="component-stats">
                  <p><strong>导出组件数:</strong> {deepAnalysis.componentAnalysis.exportedComponentsCount}</p>
                  <p><strong>组件风险级别:</strong> <span className={`risk-badge risk-${deepAnalysis.componentAnalysis.riskLevel === '高' ? 'critical' : deepAnalysis.componentAnalysis.riskLevel === '中' ? 'high' : 'low'}`}>{deepAnalysis.componentAnalysis.riskLevel}</span></p>
                </div>
                
                {deepAnalysis.componentAnalysis.exportedComponents && deepAnalysis.componentAnalysis.exportedComponents.length > 0 && (
                  <div className="exported-components">
                    <h4>导出组件</h4>
                    <ul className="component-list">
                      {deepAnalysis.componentAnalysis.exportedComponents.map((component: any, index: number) => (
                        <li key={index}>
                          <strong>{component.type}:</strong> {component.name}
                        </li>
                      ))}
                    </ul>
                  </div>
                )}
              </div>
            )}
            
            {/* 代码分析 */}
            {deepAnalysis.codeAnalysis && (
              <div className="code-analysis">
                <h3>代码分析</h3>
                <div className="code-stats">
                  <p><strong>Smali文件数量:</strong> {deepAnalysis.codeAnalysis.smaliFileCount}</p>
                  <p><strong>代码复杂度:</strong> {deepAnalysis.codeAnalysis.complexityLevel}</p>
                  <p><strong>敏感API调用数:</strong> {deepAnalysis.codeAnalysis.totalSensitiveApiCalls}</p>
                </div>
                
                {deepAnalysis.codeAnalysis.sensitiveApiCalls && Object.keys(deepAnalysis.codeAnalysis.sensitiveApiCalls).length > 0 && (
                  <div className="sensitive-apis">
                    <h4>敏感API调用</h4>
                    <ul className="api-list">
                      {Object.entries(deepAnalysis.codeAnalysis.sensitiveApiCalls).map(([api, count]: [string, number], index: number) => (
                        <li key={index}>
                          <strong>{api}:</strong> {count} 次调用
                        </li>
                      ))}
                    </ul>
                  </div>
                )}
              </div>
            )}
            
            {/* 资源分析 */}
            {deepAnalysis.resourceAnalysis && (
              <div className="resource-analysis">
                <h3>资源分析</h3>
                <div className="resource-stats">
                  <p><strong>资源文件总数:</strong> {deepAnalysis.resourceAnalysis.resourceFileCount}</p>
                </div>
                
                {deepAnalysis.resourceAnalysis.resourceTypeCount && Object.keys(deepAnalysis.resourceAnalysis.resourceTypeCount).length > 0 && (
                  <div className="resource-types">
                    <h4>资源类型分布</h4>
                    <ul className="resource-list">
                      {Object.entries(deepAnalysis.resourceAnalysis.resourceTypeCount).map(([type, count]: [string, number], index: number) => (
                        <li key={index}>
                          <strong>{type}:</strong> {count} 个文件
                        </li>
                      ))}
                    </ul>
                  </div>
                )}
              </div>
            )}
            
            {/* 安全报告 */}
            {deepAnalysis.securityReport && (
              <div className="security-report">
                <h3>安全报告</h3>
                <div className="security-stats">
                  <p><strong>总体风险评分:</strong> {deepAnalysis.securityReport.overallRiskScore}</p>
                  <p><strong>总体风险级别:</strong> <span className={`risk-badge risk-${deepAnalysis.securityReport.overallRiskLevel === '高' ? 'critical' : deepAnalysis.securityReport.overallRiskLevel === '中' ? 'high' : 'low'}`}>{deepAnalysis.securityReport.overallRiskLevel}</span></p>
                </div>
                
                {deepAnalysis.securityReport.recommendations && deepAnalysis.securityReport.recommendations.length > 0 && (
                  <div className="recommendations">
                    <h4>安全建议</h4>
                    <ul className="recommendation-list">
                      {deepAnalysis.securityReport.recommendations.map((recommendation: string, index: number) => (
                        <li key={index}>{recommendation}</li>
                      ))}
                    </ul>
                  </div>
                )}
              </div>
            )}
          </div>
        )}
      </div>
      <AiAssistant />
    </div>
  );
}

export default App;