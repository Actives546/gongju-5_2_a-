import axios from 'axios'

const apiClient = axios.create({
  baseURL: '/api',
  timeout: 60000,
  headers: {
    'Content-Type': 'application/json'
  }
})

export interface QaRequest {
  question: string
  topK?: number
}

export interface QaResponse {
  code: number
  message: string
  data: {
    question: string
    answer: string
    sources: Array<{
      filename: string
      source: string
    }>
    contextCount: number
  }
}

export interface Result<T> {
  code: number
  message: string
  data: T
}

export const qaApi = {
  ask: (request: QaRequest) => {
    return apiClient.post<QaResponse>('/qa/ask', request)
  },
  
  test: () => {
    return apiClient.get<Result<string>>('/qa/test')
  }
}

export const documentApi = {
  list: () => {
    return apiClient.get<Result<string[]>>('/documents/list')
  },
  
  load: (filePath: string) => {
    return apiClient.post<Result<any>>(`/documents/load/${encodeURIComponent(filePath)}`)
  },
  
  loadAll: () => {
    return apiClient.post<Result<any>>('/documents/load-all')
  }
}

export default apiClient
