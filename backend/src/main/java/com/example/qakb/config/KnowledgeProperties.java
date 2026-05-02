package com.example.qakb.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

@Data
@Component
@ConfigurationProperties(prefix = "app.knowledge")
public class KnowledgeProperties {
    
    private String docPath;
    private List<String> supportedTypes;
}
