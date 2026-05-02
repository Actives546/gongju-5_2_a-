<template>
  <div class="qa-container">
    <el-card class="qa-card">
      <template #header>
        <div class="card-header">
          <span>智能问答助手</span>
          <el-tag type="info" size="small">基于本地MD知识库</el-tag>
        </div>
      </template>
      
      <div class="chat-area" ref="chatAreaRef">
        <div v-if="chatHistory.length === 0" class="empty-state">
          <el-empty description="请输入您的问题，我将基于本地知识库为您解答">
            <template #image>
              <el-icon :size="80" color="#c0c4cc"><ChatDotRound /></el-icon>
            </template>
          </el-empty>
        </div>
        
        <div v-else class="chat-messages">
          <div
            v-for="(msg, index) in chatHistory"
            :key="index"
            class="message-item"
            :class="{ 'user-message': msg.role === 'user', 'assistant-message': msg.role === 'assistant' }"
          >
            <div class="message-avatar">
              <el-avatar :size="40" :class="msg.role === 'user' ? 'user-avatar' : 'assistant-avatar'">
                <el-icon v-if="msg.role === 'user'"><User /></el-icon>
                <el-icon v-else><Cpu /></el-icon>
              </el-avatar>
            </div>
            <div class="message-content">
              <div class="message-text">
                <p v-html="formatMarkdown(msg.content)"></p>
              </div>
              
              <div v-if="msg.role === 'assistant' && msg.sources && msg.sources.length > 0" class="message-sources">
                <span class="sources-label">参考来源：</span>
                <el-tag
                  v-for="(source, idx) in msg.sources"
                  :key="idx"
                  size="small"
                  type="info"
                  class="source-tag"
                >
                  {{ source.filename }}
                </el-tag>
              </div>
              
              <div v-if="msg.loading" class="message-loading">
                <el-icon class="is-loading"><Loading /></el-icon>
                <span>正在思考中...</span>
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <el-divider />
      
      <div class="input-area">
        <div class="input-row">
          <el-input
            v-model="question"
            type="textarea"
            :rows="3"
            placeholder="请输入您的问题..."
            @keydown.ctrl.enter="handleAsk"
          />
        </div>
        <div class="action-row">
          <div class="settings">
            <el-tooltip content="检索相关文档数量" placement="top">
              <span class="setting-label">topK:</span>
            </el-tooltip>
            <el-input-number
              v-model="topK"
              :min="1"
              :max="10"
              size="small"
            />
          </div>
          <el-button
            type="primary"
            :loading="loading"
            @click="handleAsk"
            :disabled="!question.trim()"
          >
            <el-icon><Promotion /></el-icon>
            发送 (Ctrl+Enter)
          </el-button>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { qaApi, QaResponse } from '@/api'
import { ChatDotRound, User, Cpu, Loading, Promotion } from '@element-plus/icons-vue'

interface ChatMessage {
  role: 'user' | 'assistant'
  content: string
  sources?: Array<{ filename: string; source: string }>
  loading?: boolean
}

const chatAreaRef = ref<HTMLElement | null>(null)
const question = ref('')
const topK = ref(3)
const loading = ref(false)
const chatHistory = ref<ChatMessage[]>([])

const formatMarkdown = (text: string) => {
  return text
    .replace(/\n/g, '<br/>')
    .replace(/`([^`]+)`/g, '<code>$1</code>')
    .replace(/\*\*([^*]+)\*\*/g, '<strong>$1</strong>')
    .replace(/\*([^*]+)\*/g, '<em>$1</em>')
}

const scrollToBottom = () => {
  nextTick(() => {
    if (chatAreaRef.value) {
      chatAreaRef.value.scrollTop = chatAreaRef.value.scrollHeight
    }
  })
}

const handleAsk = async () => {
  if (!question.value.trim() || loading.value) return

  const userQuestion = question.value.trim()
  question.value = ''
  
  chatHistory.value.push({
    role: 'user',
    content: userQuestion
  })
  
  const loadingIndex = chatHistory.value.push({
    role: 'assistant',
    content: '',
    loading: true
  }) - 1
  
  loading.value = true
  scrollToBottom()

  try {
    const response = await qaApi.ask({
      question: userQuestion,
      topK: topK.value
    })
    
    const data: QaResponse = response.data
    
    if (data.code === 200) {
      chatHistory.value[loadingIndex] = {
        role: 'assistant',
        content: data.data.answer,
        sources: data.data.sources
      }
    } else {
      chatHistory.value[loadingIndex] = {
        role: 'assistant',
        content: `抱歉，处理您的问题时出现错误：${data.message}`
      }
      ElMessage.error(data.message)
    }
  } catch (error: any) {
    console.error('问答请求失败:', error)
    chatHistory.value[loadingIndex] = {
      role: 'assistant',
      content: '抱歉，与服务器连接失败，请稍后重试。'
    }
    ElMessage.error('网络请求失败')
  } finally {
    loading.value = false
    scrollToBottom()
  }
}
</script>

<style scoped>
.qa-container {
  height: 100%;
  display: flex;
}

.qa-card {
  flex: 1;
  display: flex;
  flex-direction: column;
}

:deep(.el-card__body) {
  flex: 1;
  display: flex;
  flex-direction: column;
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 16px;
  font-weight: 600;
}

.chat-area {
  flex: 1;
  overflow-y: auto;
  min-height: 400px;
  max-height: calc(100vh - 350px);
  padding: 10px 0;
}

.empty-state {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100%;
}

.chat-messages {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.message-item {
  display: flex;
  gap: 12px;
}

.user-message {
  flex-direction: row-reverse;
}

.assistant-message {
  flex-direction: row;
}

.message-avatar {
  flex-shrink: 0;
}

.user-avatar {
  background-color: #409eff;
}

.assistant-avatar {
  background-color: #67c23a;
}

.message-content {
  max-width: 70%;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.user-message .message-content {
  align-items: flex-end;
}

.assistant-message .message-content {
  align-items: flex-start;
}

.message-text {
  padding: 12px 16px;
  border-radius: 8px;
  line-height: 1.6;
  white-space: pre-wrap;
  word-break: break-word;
}

.user-message .message-text {
  background-color: #409eff;
  color: white;
}

.assistant-message .message-text {
  background-color: #f5f7fa;
  color: #303133;
}

.message-text code {
  background-color: rgba(0, 0, 0, 0.1);
  padding: 2px 6px;
  border-radius: 4px;
  font-family: 'Consolas', 'Monaco', monospace;
}

.message-sources {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  color: #909399;
}

.source-tag {
  margin-right: 4px;
}

.message-loading {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 16px;
  color: #909399;
}

.is-loading {
  animation: rotating 1.5s linear infinite;
}

@keyframes rotating {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.input-area {
  margin-top: auto;
}

.input-row {
  margin-bottom: 12px;
}

.action-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.settings {
  display: flex;
  align-items: center;
  gap: 8px;
}

.setting-label {
  font-size: 13px;
  color: #606266;
}
</style>
