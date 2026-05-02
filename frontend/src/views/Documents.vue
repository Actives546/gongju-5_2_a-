<template>
  <div class="documents-container">
    <el-row :gutter="20">
      <el-col :span="24">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>文档管理</span>
              <div class="header-actions">
                <el-button type="primary" @click="refreshDocuments">
                  <el-icon><Refresh /></el-icon>
                  刷新列表
                </el-button>
                <el-button 
                  type="success" 
                  :loading="loadingAll"
                  @click="loadAllDocuments"
                >
                  <el-icon><Upload /></el-icon>
                  全部加载到向量库
                </el-button>
              </div>
            </div>
          </template>
          
          <div class="info-panel">
            <el-alert
              title="本地MD文档存放位置"
              type="info"
              :closable="false"
              show-icon
            >
              <template #default>
                <p><strong>文档目录：</strong><code>{{ docPath }}</code></p>
                <p><strong>支持格式：</strong>md、markdown、txt</p>
                <p><strong>说明：</strong>请将您的 Markdown 文档放入上述目录，然后点击加载按钮将文档内容向量化存储到本地向量数据库中，即可进行智能问答。</p>
              </template>
            </el-alert>
          </div>
          
          <el-table
            :data="documents"
            style="width: 100%"
            v-loading="loading"
            stripe
          >
            <el-table-column
              prop="name"
              label="文件名"
              min-width="300"
            >
              <template #default="{ row }">
                <div class="file-info">
                  <el-icon v-if="isMarkdownFile(row)" color="#409eff"><Document /></el-icon>
                  <el-icon v-else color="#67c23a"><Reading /></el-icon>
                  <span class="file-name">{{ row }}</span>
                </div>
              </template>
            </el-table-column>
            
            <el-table-column
              prop="type"
              label="类型"
              width="120"
            >
              <template #default="{ row }">
                <el-tag :type="isMarkdownFile(row) ? 'primary' : 'success'" size="small">
                  {{ getFileExtension(row).toUpperCase() }}
                </el-tag>
              </template>
            </el-table-column>
            
            <el-table-column
              label="状态"
              width="120"
            >
              <template #default="{ row }">
                <el-tag 
                  :type="loadedDocuments.includes(row) ? 'success' : 'info'" 
                  size="small"
                >
                  {{ loadedDocuments.includes(row) ? '已加载' : '未加载' }}
                </el-tag>
              </template>
            </el-table-column>
            
            <el-table-column
              label="操作"
              width="200"
              fixed="right"
            >
              <template #default="{ row }">
                <el-button
                  type="primary"
                  size="small"
                  :loading="loadingDocument === row"
                  @click="loadDocument(row)"
                >
                  <el-icon><Upload /></el-icon>
                  加载
                </el-button>
              </template>
            </el-table-column>
          </el-table>
          
          <el-empty v-if="documents.length === 0 && !loading" description="暂无文档，请将MD文件放入指定目录后刷新">
            <template #image>
              <el-icon :size="60" color="#c0c4cc"><FolderOpened /></el-icon>
            </template>
          </el-empty>
        </el-card>
      </el-col>
    </el-row>
    
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="24">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>加载日志</span>
            </div>
          </template>
          
          <div class="log-area" ref="logAreaRef">
            <div v-if="logs.length === 0" class="no-logs">
              <el-text type="info">暂无加载记录</el-text>
            </div>
            <div v-else class="log-list">
              <div
                v-for="(log, index) in logs"
                :key="index"
                class="log-item"
                :class="`log-${log.type}`"
              >
                <span class="log-time">[{{ log.time }}]</span>
                <span class="log-content">{{ log.message }}</span>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { documentApi } from '@/api'
import { 
  Refresh, 
  Upload, 
  Document, 
  Reading, 
  FolderOpened 
} from '@element-plus/icons-vue'

const docPath = './data/knowledge'
const documents = ref<string[]>([])
const loadedDocuments = ref<string[]>([])
const loading = ref(false)
const loadingAll = ref(false)
const loadingDocument = ref<string | null>(null)
const logAreaRef = ref<HTMLElement | null>(null)

interface LogItem {
  time: string
  type: 'info' | 'success' | 'error'
  message: string
}

const logs = reactive<LogItem[]>([])

const formatTime = () => {
  const now = new Date()
  return `${now.getHours().toString().padStart(2, '0')}:${now.getMinutes().toString().padStart(2, '0')}:${now.getSeconds().toString().padStart(2, '0')}`
}

const addLog = (type: 'info' | 'success' | 'error', message: string) => {
  logs.push({
    time: formatTime(),
    type,
    message
  })
  scrollToBottom()
}

const scrollToBottom = () => {
  nextTick(() => {
    if (logAreaRef.value) {
      logAreaRef.value.scrollTop = logAreaRef.value.scrollHeight
    }
  })
}

const getFileExtension = (fileName: string): string => {
  const parts = fileName.split('.')
  return parts.length > 1 ? parts[parts.length - 1] : ''
}

const isMarkdownFile = (fileName: string): boolean => {
  const ext = getFileExtension(fileName).toLowerCase()
  return ext === 'md' || ext === 'markdown'
}

const refreshDocuments = async () => {
  loading.value = true
  addLog('info', '正在刷新文档列表...')
  
  try {
    const response = await documentApi.list()
    if (response.data.code === 200) {
      documents.value = response.data.data || []
      addLog('success', `获取到 ${documents.value.length} 个文档`)
    } else {
      addLog('error', `获取文档列表失败: ${response.data.message}`)
      ElMessage.error('获取文档列表失败')
    }
  } catch (error: any) {
    console.error('获取文档列表失败:', error)
    addLog('error', '网络请求失败')
    ElMessage.error('获取文档列表失败')
  } finally {
    loading.value = false
  }
}

const loadDocument = async (filePath: string) => {
  loadingDocument.value = filePath
  addLog('info', `正在加载文档: ${filePath}`)
  
  try {
    const response = await documentApi.load(filePath)
    if (response.data.code === 200) {
      if (!loadedDocuments.value.includes(filePath)) {
        loadedDocuments.value.push(filePath)
      }
      addLog('success', `文档加载成功: ${filePath}`)
      ElMessage.success('文档加载成功')
    } else {
      addLog('error', `加载文档失败: ${response.data.message}`)
      ElMessage.error('加载文档失败')
    }
  } catch (error: any) {
    console.error('加载文档失败:', error)
    addLog('error', `加载文档失败: ${filePath}`)
    ElMessage.error('加载文档失败')
  } finally {
    loadingDocument.value = null
  }
}

const loadAllDocuments = async () => {
  if (documents.value.length === 0) {
    ElMessage.warning('没有可加载的文档')
    return
  }
  
  loadingAll.value = true
  addLog('info', '开始批量加载所有文档到向量库...')
  
  let successCount = 0
  let failCount = 0
  
  for (const doc of documents.value) {
    try {
      const response = await documentApi.load(doc)
      if (response.data.code === 200) {
        if (!loadedDocuments.value.includes(doc)) {
          loadedDocuments.value.push(doc)
        }
        successCount++
        addLog('success', `[${successCount}/${documents.value.length}] 加载成功: ${doc}`)
      } else {
        failCount++
        addLog('error', `加载失败: ${doc} - ${response.data.message}`)
      }
    } catch (error: any) {
      failCount++
      addLog('error', `加载异常: ${doc}`)
    }
  }
  
  addLog('info', `批量加载完成，成功: ${successCount}, 失败: ${failCount}`)
  ElMessage.success(`批量加载完成，成功: ${successCount}`)
  loadingAll.value = false
}

refreshDocuments()
</script>

<style scoped>
.documents-container {
  height: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 16px;
  font-weight: 600;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.info-panel {
  margin-bottom: 20px;
}

.file-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.file-name {
  font-family: 'Consolas', 'Monaco', monospace;
}

.log-area {
  height: 300px;
  overflow-y: auto;
  background-color: #1e1e1e;
  border-radius: 4px;
  padding: 12px;
}

.no-logs {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100%;
}

.log-list {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.log-item {
  display: flex;
  gap: 8px;
  font-family: 'Consolas', 'Monaco', monospace;
  font-size: 13px;
}

.log-time {
  color: #6e7681;
  flex-shrink: 0;
}

.log-content {
  flex: 1;
  word-break: break-all;
}

.log-info .log-content {
  color: #dcdcaa;
}

.log-success .log-content {
  color: #4ec9b0;
}

.log-error .log-content {
  color: #f48771;
}
</style>
