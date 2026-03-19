import React, { useState, useEffect, useRef } from 'react';
import axios from 'axios';

interface Message {
  id: string;
  content: string;
  role: 'user' | 'assistant';
}

const AiAssistant: React.FC = () => {
  const [isOpen, setIsOpen] = useState(false);
  const [messages, setMessages] = useState<Message[]>([]);
  const [input, setInput] = useState('');
  const [loading, setLoading] = useState(false);
  const messagesEndRef = useRef<HTMLDivElement>(null);
  const chatRef = useRef<HTMLDivElement>(null);
  const toggleRef = useRef<HTMLButtonElement>(null);

  // 滚动到最新消息
  const scrollToBottom = () => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  };

  useEffect(() => {
    scrollToBottom();
  }, [messages]);

  // 监听点击事件，点击外部关闭聊天框
  useEffect(() => {
    const handleClickOutside = (event: MouseEvent) => {
      if (isOpen && chatRef.current && toggleRef.current) {
        const target = event.target as HTMLElement;
        if (!chatRef.current.contains(target) && !toggleRef.current.contains(target)) {
          setIsOpen(false);
        }
      }
    };

    document.addEventListener('mousedown', handleClickOutside);
    return () => {
      document.removeEventListener('mousedown', handleClickOutside);
    };
  }, [isOpen]);

  // 发送消息到AI模型
  const sendMessage = async () => {
    if (!input.trim() || loading) return;

    const userMessage: Message = {
      id: Date.now().toString(),
      content: input,
      role: 'user'
    };

    setMessages(prev => [...prev, userMessage]);
    setInput('');
    setLoading(true);

    try {
      console.log('AI API request:', {
        url: 'http://localhost:8080/api/ai/chat',
        messageCount: messages.length + 2 // 系统消息 + 用户消息 + 新消息
      });
      
      // 使用后端AI聊天接口
      const response = await axios.post('http://localhost:8080/api/ai/chat', {
        messages: [
          {
            role: 'system',
            content: '你是一个Android应用安全分析助手，专门帮助用户分析应用的安全风险和权限使用情况。'
          },
          ...messages.map(msg => ({
            role: msg.role,
            content: msg.content
          })),
          {
            role: 'user',
            content: input
          }
        ]
      }, {
        headers: {
          'Content-Type': 'application/json'
        },
        timeout: 30000 // 设置30秒超时
      });

      console.log('AI API response status:', response.status);
      console.log('AI API response data:', response.data);

      const assistantMessage: Message = {
        id: (Date.now() + 1).toString(),
        content: response.data.choices[0].message.content,
        role: 'assistant'
      };

      setMessages(prev => [...prev, assistantMessage]);
    } catch (error: any) {
      console.error('AI API error:', error);
      console.error('Error message:', error.message);
      console.error('Error response:', error.response);
      
      let errorContent = '抱歉，AI服务暂时不可用，请稍后再试。';
      
      if (error.response) {
        // 服务器返回错误
        errorContent = `AI服务错误: ${error.response.status} - ${error.response.data?.error || '未知错误'}`;
      } else if (error.request) {
        // 请求已发送但没有收到响应
        errorContent = '无法连接到AI服务，请检查网络连接。';
      } else {
        // 请求配置出错
        errorContent = `请求错误: ${error.message}`;
      }
      
      const errorMessage: Message = {
        id: (Date.now() + 1).toString(),
        content: errorContent,
        role: 'assistant'
      };
      setMessages(prev => [...prev, errorMessage]);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="ai-assistant-container">
      {/* 悬浮按钮 */}
      <button 
        ref={toggleRef}
        className="ai-assistant-toggle"
        onClick={() => setIsOpen(!isOpen)}
        aria-label={isOpen ? '关闭AI助手' : '打开AI助手'}
      >
        🤩
      </button>

      {/* 聊天窗口 */}
      {isOpen && (
        <div ref={chatRef} className="ai-assistant-chat">
          <div className="ai-assistant-header">
            <h3>AI安全助手</h3>
            <button 
              className="ai-assistant-close"
              onClick={() => setIsOpen(false)}
              aria-label="关闭"
            >
              ×
            </button>
          </div>
          <div className="ai-assistant-messages">
            {messages.length === 0 ? (
              <div className="ai-assistant-welcome">
                <p>你好！我是你的AI安全助手，有什么可以帮助你的吗？</p>
                <p>例如：</p>
                <ul>
                  <li>这个应用的权限是否安全？</li>
                  <li>如何保护我的应用免受攻击？</li>
                  <li>哪些权限是危险的？</li>
                </ul>
              </div>
            ) : (
              messages.map(message => (
                <div 
                  key={message.id} 
                  className={`ai-assistant-message ${message.role}`}
                >
                  <div className="message-content">
                    {message.content}
                  </div>
                </div>
              ))
            )}
            {loading && (
              <div className="ai-assistant-message assistant">
                <div className="message-content loading">
                  <span className="loading-dot"></span>
                  <span className="loading-dot"></span>
                  <span className="loading-dot"></span>
                </div>
              </div>
            )}
            <div ref={messagesEndRef} />
          </div>
          <div className="ai-assistant-input">
            <input
              type="text"
              value={input}
              onChange={(e) => setInput(e.target.value)}
              onKeyPress={(e) => e.key === 'Enter' && sendMessage()}
              placeholder="输入你的问题..."
              disabled={loading}
            />
            <button 
              onClick={sendMessage}
              disabled={loading || !input.trim()}
            >
              发送
            </button>
          </div>
        </div>
      )}
    </div>
  );
};

export default AiAssistant;