package com.example.digitalforum.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.*;

@Service
public class AiService {
    @Value("${ai.api-key:}") private String apiKey;
    @Value("${ai.api-url:https://ark.cn-beijing.volces.com/api/v3/chat/completions}") private String apiUrl;
    @Value("${ai.model:}") private String model;

    private final RestTemplate restTemplate = new RestTemplate();
    private final Map<String, String> cache = new java.util.concurrent.ConcurrentHashMap<>();

    public String summarize(String title, String content) {
        if (apiKey == null || apiKey.isBlank() || model == null || model.isBlank()) return "AI摘要功能未配置，请在application.yml中设置ai.api-key和ai.model";
        String cacheKey = title + "|" + content.substring(0, Math.min(content.length(), 100));
        if (cache.containsKey(cacheKey)) return cache.get(cacheKey);

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            String prompt = "请用100字以内总结以下帖子内容，只输出摘要文字：\n标题：" + title + "\n内容：" + content.substring(0, Math.min(content.length(), 500));
            Map<String, Object> message = Map.of("role", "user", "content", prompt);
            Map<String, Object> body = Map.of(
                "model", model,
                "messages", List.of(message),
                "max_tokens", 200
            );

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
            ResponseEntity<Map> response = restTemplate.postForEntity(apiUrl, request, Map.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                List choices = (List) response.getBody().get("choices");
                if (choices != null && !choices.isEmpty()) {
                    Map choice = (Map) choices.get(0);
                    Map msg = (Map) choice.get("message");
                    String summary = (String) msg.get("content");
                    cache.put(cacheKey, summary);
                    return summary;
                }
            }
        } catch (Exception e) {
            return "AI摘要生成失败：" + e.getMessage();
        }
        return "AI摘要生成失败";
    }
}
