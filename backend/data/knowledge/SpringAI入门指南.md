# Spring AI 入门指南

## 什么是 Spring AI？

Spring AI 是 Spring 官方推出的 AI 应用开发框架，旨在简化 AI 应用的开发过程。它提供了与主流 AI 模型（如 OpenAI、Ollama、Anthropic 等）的集成，以及向量存储、文档处理等核心功能。

## 核心概念

### 1. ChatModel（聊天模型）
ChatModel 是 Spring AI 中与 AI 大语言模型交互的核心接口。

```java
@Service
public class ChatService {
    
    @Autowired
    private ChatModel chatModel;
    
    public String chat(String message) {
        return chatModel.call(message);
    }
}
```

### 2. EmbeddingModel（嵌入模型）
EmbeddingModel 用于将文本转换为向量表示（嵌入向量），这是实现语义搜索的基础。

```java
@Service
public class EmbeddingService {
    
    @Autowired
    private EmbeddingModel embeddingModel;
    
    public List<Double> embed(String text) {
        return embeddingModel.embed(text);
    }
}
```

### 3. VectorStore（向量存储）
VectorStore 用于存储和检索向量数据，实现语义相似度搜索。

Spring AI 支持多种向量数据库：
- **Chroma**：轻量级本地向量数据库
- **Pinecone**：云原生向量数据库
- **Milvus**：开源向量数据库
- **Redis**：支持向量扩展

### 4. Document（文档）
Document 是 Spring AI 中处理文档的核心类，包含内容和元数据。

```java
// 创建文档
Document doc = new Document("这是文档内容");

// 添加元数据
doc.getMetadata().put("source", "example.md");
doc.getMetadata().put("author", "admin");

// 文档分块
List<Document> chunks = new TokenTextSplitter().apply(List.of(doc));
```

## 完整示例：RAG 应用

### 什么是 RAG？

RAG（Retrieval-Augmented Generation，检索增强生成）是一种结合信息检索和文本生成的技术。它首先从知识库中检索相关信息，然后将这些信息作为上下文提供给 LLM，从而生成更准确、更相关的回答。

### 实现步骤

1. **文档加载**：读取本地文档
2. **文档分块**：将长文档分割成小块
3. **向量化**：将文本块转换为向量
4. **存储**：将向量存储到向量数据库
5. **检索**：根据用户问题检索相关文档块
6. **生成**：将检索到的上下文与问题一起发送给 LLM 生成回答

### 代码实现

```java
@Service
@RequiredArgsConstructor
public class RagService {

    private final ChatModel chatModel;
    private final VectorStore vectorStore;
    private final TokenTextSplitter textSplitter = new TokenTextSplitter();

    public void loadDocument(String filePath) throws IOException {
        File file = new File(filePath);
        String content = Files.readString(file.toPath());
        
        Document document = new Document(content);
        document.getMetadata().put("source", file.getName());
        
        List<Document> chunks = textSplitter.apply(List.of(document));
        vectorStore.add(chunks);
    }

    public String askQuestion(String question) {
        List<Document> relevantDocs = vectorStore.similaritySearch(
            SearchRequest.query(question).withTopK(3)
        );
        
        String context = relevantDocs.stream()
            .map(Document::getText)
            .collect(Collectors.joining("\n\n"));
        
        String systemPrompt = """
            你是一个专业的技术助手。请根据用户的问题和提供的上下文信息来回答问题。
            
            上下文信息：
            {context}
            """.replace("{context}", context);
        
        return chatClient.prompt()
            .system(systemPrompt)
            .user(question)
            .call()
            .content();
    }
}
```

## 常用配置

### Ollama 配置

```yaml
spring:
  ai:
    ollama:
      base-url: http://localhost:11434
      chat:
        options:
          model: qwen2.5:7b
          temperature: 0.7
      embedding:
        options:
          model: nomic-embed-text
```

### OpenAI 配置

```yaml
spring:
  ai:
    openai:
      api-key: sk-your-api-key
      chat:
        options:
          model: gpt-3.5-turbo
          temperature: 0.7
```

### Chroma 配置

```yaml
chroma:
  client:
    host: localhost
    port: 8000
```

## ChatClient 的使用

ChatClient 是 Spring AI 提供的一个流式构建器风格的 API，用于与 ChatModel 进行更灵活的交互。

### 基础使用

```java
@Service
public class AdvancedChatService {
    
    private final ChatClient chatClient;
    
    public AdvancedChatService(ChatModel chatModel) {
        this.chatClient = ChatClient.builder(chatModel).build();
    }
    
    public String simpleChat(String message) {
        return chatClient.prompt()
            .user(message)
            .call()
            .content();
    }
    
    public String chatWithSystemPrompt(String message) {
        return chatClient.prompt()
            .system("你是一个专业的Java开发工程师，请用专业的技术语言回答问题。")
            .user(message)
            .call()
            .content();
    }
    
    public ChatResponse getFullResponse(String message) {
        return chatClient.prompt()
            .user(message)
            .call()
            .chatResponse();
    }
}
```

### 流式响应

```java
@Service
public class StreamChatService {
    
    private final ChatClient chatClient;
    
    public Flux<String> streamChat(String message) {
        return chatClient.prompt()
            .user(message)
            .stream()
            .content();
    }
}
```

## 文档处理

### 支持的文档格式

Spring AI 支持多种文档格式的读取：
- **TextReader**：纯文本文件（.txt）
- **PdfReader**：PDF 文件（.pdf）
- **JsonReader**：JSON 文件（.json）
- **MarkdownDocumentReader**：Markdown 文件

### 示例：读取 PDF

```java
@Service
public class PdfDocumentService {
    
    public List<Document> loadPdf(String filePath) {
        PdfReader pdfReader = new PdfReader(new FileSystemResource(filePath));
        return pdfReader.get();
    }
    
    public void loadPdfToVectorStore(String filePath, VectorStore vectorStore) {
        List<Document> documents = loadPdf(filePath);
        
        TokenTextSplitter splitter = new TokenTextSplitter();
        List<Document> chunks = splitter.apply(documents);
        
        vectorStore.add(chunks);
    }
}
```

## 最佳实践

### 1. 文档分块策略

- **块大小**：建议 200-500 tokens
- **重叠**：保持块之间 10-20% 的重叠，确保上下文完整

```java
TokenTextSplitter splitter = new TokenTextSplitter(
    400,  // 默认块大小
    50,   // 最小块大小
    0.1   // 重叠比例
);
```

### 2. 元数据管理

为每个文档块添加有意义的元数据，便于后续筛选和溯源：

```java
Document doc = new Document(content);
doc.getMetadata().put("source", fileName);
doc.getMetadata().put("category", "technical");
doc.getMetadata().put("chunk_index", chunkIndex);
doc.getMetadata().put("total_chunks", totalChunks);
```

### 3. 检索策略

- **Top-K**：根据问题复杂度调整，一般 3-5 个相关文档
- **相似度阈值**：设置最低相似度分数，过滤不相关结果

```java
SearchRequest request = SearchRequest.query(question)
    .withTopK(3)
    .withSimilarityThreshold(0.7);
```
