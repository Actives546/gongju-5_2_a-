package com.example.qakb.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class QaService {

    private final ChatModel chatModel;
    private final VectorStore vectorStore;
    private final ChatClient chatClient;

    private static final String SYSTEM_PROMPT = """
            你是一个专业的技术助手。请根据用户的问题和提供的上下文信息来回答问题。
            
            回答规则：
            1. 只使用上下文中提供的信息来回答问题
            2. 如果上下文中没有相关信息，请如实告知"我没有找到相关信息"
            3. 回答要简洁、准确、专业
            4. 如果上下文包含多个相关信息，请综合整理后回答
            5. 请用中文回答问题
            
            上下文信息：
            {context}
            """;

    public Map<String, Object> askQuestion(String question, int topK) {
        log.info("收到问题: {}, topK: {}", question, topK);

        List<Document> relevantDocs = vectorStore.similaritySearch(
                SearchRequest.query(question)
                        .withTopK(topK)
        );

        log.info("检索到 {} 个相关文档", relevantDocs.size());

        String context = buildContext(relevantDocs);
        log.debug("构建的上下文: {}", context);

        String answer = generateAnswer(question, context);

        Map<String, Object> result = new HashMap<>();
        result.put("question", question);
        result.put("answer", answer);
        result.put("sources", extractSources(relevantDocs));
        result.put("contextCount", relevantDocs.size());

        return result;
    }

    private String buildContext(List<Document> documents) {
        return documents.stream()
                .map(doc -> {
                    String source = doc.getMetadata().getOrDefault("source", "unknown").toString();
                    return String.format("【来源: %s】%s", source, doc.getText());
                })
                .collect(Collectors.joining("\n\n---\n\n"));
    }

    private List<Map<String, String>> extractSources(List<Document> documents) {
        return documents.stream()
                .map(doc -> {
                    Map<String, String> source = new HashMap<>();
                    source.put("filename", doc.getMetadata().getOrDefault("filename", "unknown").toString());
                    source.put("source", doc.getMetadata().getOrDefault("source", "unknown").toString());
                    return source;
                })
                .distinct()
                .collect(Collectors.toList());
    }

    private String generateAnswer(String question, String context) {
        List<Message> messages = new ArrayList<>();
        
        String systemPromptWithContext = SYSTEM_PROMPT.replace("{context}", context);
        messages.add(new SystemMessage(systemPromptWithContext));
        messages.add(new UserMessage(question));

        ChatResponse response = chatClient.prompt()
                .messages(messages)
                .call()
                .chatResponse();

        String answer = response.getResult().getOutput().getText();
        log.info("生成回答完成");
        
        return answer;
    }
}
