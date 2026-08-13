package com.hotel.fooddelivery.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hotel.fooddelivery.dto.MessageItem;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

/**
 * Replaces GeminiService. Talks to the local Python FoodBot model (Flask,
 * see the /generate and /title routes in app.py) instead of the Gemini API.
 *
 * Unlike Gemini, this model is not a general-purpose LLM with tool-calling -
 * it owns its own menu/cart/ordering logic end-to-end, keyed by sessionId.
 * So Spring's job here is just to relay the latest user message + sessionId
 * and hand back whatever text the model replies with; there is no
 * function-calling round trip to orchestrate on this side anymore.
 */
@Service
public class ModelService {

    @Value("${model.api.url}")
    private String generateUrl;

    @Value("${model.api.title-url}")
    private String titleUrl;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * sessionId is what keys the model's per-session cart/state, so it must
     * always be sent - not just the message text.
     */
    public String getReply(Long sessionId, List<MessageItem> history) {
        if (history == null || history.isEmpty()) {
            throw new RuntimeException("No message to send to the model.");
        }
        String lastUserMessage = history.get(history.size() - 1).getContent();

        Map<String, Object> body = Map.of(
                "sessionId", String.valueOf(sessionId),
                "message", lastUserMessage
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<String> response =
                    restTemplate.postForEntity(generateUrl, request, String.class);
            JsonNode root = objectMapper.readTree(response.getBody());

            if (root.has("error")) {
                throw new RuntimeException("Model returned an error: " + root.path("error").asText());
            }
            return root.path("reply").asText();
        } catch (Exception e) {
            throw new RuntimeException(
                "Failed to reach the local model API at " + generateUrl + ". " +
                "Is the Python Flask server running (python app.py)? Error: " + e.getMessage(), e);
        }
    }

    /**
     * Heuristic title, generated locally by the Python model's /title route
     * (no LLM call - it's just the first few words of the message).
     */
    public String generateTitle(String firstMessage) {
        Map<String, Object> body = Map.of("message", firstMessage);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<String> response =
                    restTemplate.postForEntity(titleUrl, request, String.class);
            JsonNode root = objectMapper.readTree(response.getBody());
            String title = root.path("title").asText();
            return (title == null || title.isBlank())
                    ? fallbackTitle(firstMessage)
                    : title;
        } catch (Exception e) {
            return fallbackTitle(firstMessage);
        }
    }

    private String fallbackTitle(String firstMessage) {
        if (firstMessage == null) return "New Chat";
        return firstMessage.length() > 30 ? firstMessage.substring(0, 30) + "..." : firstMessage;
    }
}
