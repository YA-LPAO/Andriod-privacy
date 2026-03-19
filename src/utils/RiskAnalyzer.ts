// 权限风险级别定义
export type RiskLevel = 'low' | 'medium' | 'high' | 'critical';

// 权限风险分析结果接口
export interface PermissionRisk {
  permission: string;
  translation: string;
  riskLevel: RiskLevel;
  riskScore: number;
  description: string;
}

// 权限风险映射表
const permissionRiskMap: Record<string, { level: RiskLevel; score: number; description: string }> = {
  // 高风险权限
  'android.permission.INTERNET': { 
    level: 'medium', 
    score: 60, 
    description: '允许应用访问互联网，可能导致数据泄露' 
  },
  'android.permission.ACCESS_FINE_LOCATION': { 
    level: 'high', 
    score: 80, 
    description: '允许应用获取精确位置信息，可能导致隐私泄露' 
  },
  'android.permission.ACCESS_COARSE_LOCATION': { 
    level: 'medium', 
    score: 60, 
    description: '允许应用获取粗略位置信息，可能导致隐私泄露' 
  },
  'android.permission.CAMERA': { 
    level: 'high', 
    score: 85, 
    description: '允许应用访问相机，可能导致隐私泄露' 
  },
  'android.permission.RECORD_AUDIO': { 
    level: 'high', 
    score: 85, 
    description: '允许应用录音，可能导致隐私泄露' 
  },
  'android.permission.READ_PHONE_STATE': { 
    level: 'critical', 
    score: 95, 
    description: '允许应用读取电话状态，可能导致个人信息泄露' 
  },
  'android.permission.CALL_PHONE': { 
    level: 'high', 
    score: 80, 
    description: '允许应用拨打电话，可能产生意外费用' 
  },
  'android.permission.SEND_SMS': { 
    level: 'high', 
    score: 80, 
    description: '允许应用发送短信，可能产生意外费用' 
  },
  'android.permission.READ_SMS': { 
    level: 'critical', 
    score: 90, 
    description: '允许应用读取短信，可能导致隐私泄露' 
  },
  'android.permission.READ_CONTACTS': { 
    level: 'high', 
    score: 75, 
    description: '允许应用读取联系人，可能导致隐私泄露' 
  },
  'android.permission.WRITE_CONTACTS': { 
    level: 'high', 
    score: 75, 
    description: '允许应用修改联系人，可能导致数据丢失' 
  },
  'android.permission.READ_EXTERNAL_STORAGE': { 
    level: 'medium', 
    score: 65, 
    description: '允许应用读取外部存储，可能导致隐私泄露' 
  },
  'android.permission.WRITE_EXTERNAL_STORAGE': { 
    level: 'medium', 
    score: 65, 
    description: '允许应用写入外部存储，可能导致数据丢失' 
  },
  'android.permission.MANAGE_EXTERNAL_STORAGE': { 
    level: 'high', 
    score: 80, 
    description: '允许应用管理外部存储，可能导致数据丢失' 
  },
  'android.permission.INSTALL_PACKAGES': { 
    level: 'critical', 
    score: 95, 
    description: '允许应用安装应用，可能导致恶意软件安装' 
  },
  'android.permission.DELETE_PACKAGES': { 
    level: 'critical', 
    score: 95, 
    description: '允许应用删除应用，可能导致应用被恶意删除' 
  },
  'android.permission.SYSTEM_ALERT_WINDOW': { 
    level: 'high', 
    score: 75, 
    description: '允许应用显示系统级警报窗口，可能导致钓鱼攻击' 
  },
  'android.permission.BIND_ACCESSIBILITY_SERVICE': { 
    level: 'critical', 
    score: 90, 
    description: '允许应用绑定辅助功能服务，可能导致隐私泄露' 
  },
  'android.permission.BODY_SENSORS': { 
    level: 'high', 
    score: 80, 
    description: '允许应用访问身体传感器，可能导致隐私泄露' 
  },
  'android.permission.ACTIVITY_RECOGNITION': { 
    level: 'medium', 
    score: 60, 
    description: '允许应用识别用户活动，可能导致隐私泄露' 
  },
  'android.permission.NFC': { 
    level: 'medium', 
    score: 55, 
    description: '允许应用使用NFC，可能导致安全风险' 
  },
  'android.permission.USE_FINGERPRINT': { 
    level: 'high', 
    score: 75, 
    description: '允许应用使用指纹，可能导致生物信息泄露' 
  },
  'android.permission.USE_BIOMETRIC': { 
    level: 'high', 
    score: 75, 
    description: '允许应用使用生物识别，可能导致生物信息泄露' 
  },
  'android.permission.REQUEST_INSTALL_PACKAGES': { 
    level: 'high', 
    score: 80, 
    description: '允许应用请求安装应用，可能导致恶意软件安装' 
  },
  'android.permission.QUERY_ALL_PACKAGES': { 
    level: 'high', 
    score: 70, 
    description: '允许应用查询所有应用，可能导致隐私泄露' 
  },
  'android.permission.PACKAGE_USAGE_STATS': { 
    level: 'medium', 
    score: 60, 
    description: '允许应用获取应用使用统计，可能导致隐私泄露' 
  },
  'android.permission.RECEIVE_BOOT_COMPLETED': { 
    level: 'low', 
    score: 40, 
    description: '允许应用在开机时启动，可能影响设备性能' 
  },
  'android.permission.VIBRATE': { 
    level: 'low', 
    score: 20, 
    description: '允许应用振动设备，影响较小' 
  },
  'android.permission.SET_ALARM': { 
    level: 'low', 
    score: 30, 
    description: '允许应用设置闹钟，影响较小' 
  },
  'android.permission.ACCESS_NETWORK_STATE': { 
    level: 'low', 
    score: 25, 
    description: '允许应用访问网络状态，影响较小' 
  },
  'android.permission.ACCESS_WIFI_STATE': { 
    level: 'low', 
    score: 25, 
    description: '允许应用访问WiFi状态，影响较小' 
  },
  'android.permission.CHANGE_NETWORK_STATE': { 
    level: 'low', 
    score: 35, 
    description: '允许应用更改网络状态，影响较小' 
  },
  'android.permission.CHANGE_WIFI_STATE': { 
    level: 'low', 
    score: 35, 
    description: '允许应用更改WiFi状态，影响较小' 
  },
  'android.permission.MODIFY_AUDIO_SETTINGS': { 
    level: 'low', 
    score: 30, 
    description: '允许应用修改音频设置，影响较小' 
  },
  'android.permission.WAKE_LOCK': { 
    level: 'low', 
    score: 35, 
    description: '允许应用保持屏幕唤醒，可能影响电池寿命' 
  }
};

// 风险级别颜色映射
const riskLevelColors = {
  low: '#4CAF50',      // 绿色
  medium: '#FFC107',    // 黄色
  high: '#FF9800',      // 橙色
  critical: '#F44336'    // 红色
};

// 风险级别标签映射
const riskLevelLabels = {
  low: '低风险',
  medium: '中风险',
  high: '高风险',
  critical: '严重风险'
};

/**
 * 分析权限风险
 * @param permissions 权限列表
 * @returns 权限风险分析结果
 */
export const analyzePermissionsRisk = (permissions: string[]): PermissionRisk[] => {
  return permissions.map(permission => {
    const riskInfo = permissionRiskMap[permission] || {
      level: 'low' as RiskLevel,
      score: 10,
      description: '未知权限，风险较低'
    };

    return {
      permission,
      translation: '', // 稍后会通过PermissionTranslator填充
      riskLevel: riskInfo.level,
      riskScore: riskInfo.score,
      description: riskInfo.description
    };
  });
};

/**
 * 计算整体风险评分
 * @param permissionRisks 权限风险分析结果
 * @returns 整体风险评分
 */
export const calculateOverallRiskScore = (permissionRisks: PermissionRisk[]): number => {
  if (permissionRisks.length === 0) return 0;
  
  const totalScore = permissionRisks.reduce((sum, risk) => sum + risk.riskScore, 0);
  return Math.round(totalScore / permissionRisks.length);
};

/**
 * 获取整体风险级别
 * @param overallScore 整体风险评分
 * @returns 整体风险级别
 */
export const getOverallRiskLevel = (overallScore: number): RiskLevel => {
  if (overallScore >= 80) return 'critical';
  if (overallScore >= 60) return 'high';
  if (overallScore >= 40) return 'medium';
  return 'low';
};

/**
 * 获取风险级别颜色
 * @param riskLevel 风险级别
 * @returns 颜色代码
 */
export const getRiskLevelColor = (riskLevel: RiskLevel): string => {
  return riskLevelColors[riskLevel];
};

/**
 * 获取风险级别标签
 * @param riskLevel 风险级别
 * @returns 风险级别标签
 */
export const getRiskLevelLabel = (riskLevel: RiskLevel): string => {
  return riskLevelLabels[riskLevel];
};

/**
 * 生成风险分析图表数据
 * @param permissionRisks 权限风险分析结果
 * @returns 图表数据
 */
export const generateRiskChartData = (permissionRisks: PermissionRisk[]) => {
  // 按风险级别分组
  const riskLevelCounts = {
    low: 0,
    medium: 0,
    high: 0,
    critical: 0
  };

  permissionRisks.forEach(risk => {
    riskLevelCounts[risk.riskLevel]++;
  });

  return {
    labels: Object.values(riskLevelLabels),
    datasets: [{
      label: '权限数量',
      data: [
        riskLevelCounts.low,
        riskLevelCounts.medium,
        riskLevelCounts.high,
        riskLevelCounts.critical
      ],
      backgroundColor: [
        riskLevelColors.low,
        riskLevelColors.medium,
        riskLevelColors.high,
        riskLevelColors.critical
      ],
      borderColor: [
        riskLevelColors.low,
        riskLevelColors.medium,
        riskLevelColors.high,
        riskLevelColors.critical
      ],
      borderWidth: 1
    }]
  };
};
