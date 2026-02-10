package com.example.bfhl.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

@Service
public class AiService {

    @Value("${gemini.api.key}")
    private String apiKey;

    private final WebClient webClient = WebClient.create();

    public String askAI(String question) {

        String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-pro:generateContent?key=" + apiKey;

        Map<String, Object> requestBody = Map.of(
            "contents", new Object[]{
                Map.of("parts", new Object[]{
                    Map.of("text", question)
                })
            }
        );

        return webClient.post()
                .uri(url)
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(Map.class)
                .map(res -> {
                    try {
                        return ((Map)((Map)((Map)((java.util.List)res.get("candidates")).get(0))
                                .get("content"))
                                .get("parts"))
                                .get(0)
                                .toString()
                                .split(" ")[0];
                    } catch (Exception e) {
                        return "Unknown";
                    }
                })
                .block();
    }
}
