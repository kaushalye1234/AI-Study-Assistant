package com.studyassistant.ai_study_assistant.service;

import com.studyassistant.ai_study_assistant.dto.GeminiRequest;
import com.studyassistant.ai_study_assistant.dto.GeminiResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class ChatService {

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.url}")
    private String apiUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    public String getAiResponse(String userMessage) {
        String url = apiUrl + "?key=" + apiKey;

        GeminiRequest requestBody = new GeminiRequest(userMessage);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<GeminiRequest> entity = new HttpEntity<>(requestBody, headers);

        ResponseEntity<GeminiResponse> response =
                restTemplate.postForEntity(url, entity, GeminiResponse.class);

        GeminiResponse body = response.getBody();

        if (body == null || body.getCandidates() == null || body.getCandidates().isEmpty()) {
            throw new RuntimeException("No response from Gemini API");
        }

        return body.getCandidates()
                .get(0)
                .getContent()
                .getParts()
                .get(0)
                .getText();
    }
}