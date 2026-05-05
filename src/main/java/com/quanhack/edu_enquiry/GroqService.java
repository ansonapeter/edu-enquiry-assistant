package com.quanhack.edu_enquiry;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class GroqService {

    @Value("${groq.api.key}")
    private String apiKey;

    private final WebClient webClient = WebClient.builder()
            .baseUrl("https://api.groq.com")
            .build();

    private final ObjectMapper objectMapper = new ObjectMapper();

    public String askGroq(String userQuestion) {

        String systemPrompt = "You are a helpful enquiry assistant for EduTech Academy, an online learning institution. "
                + "You help students with: Course information (Web Development, Data Science, AI/ML, Java Full Stack), "
                + "Fees and payment plans (courses range from 15000 to 50000 rupees), "
                + "Admission process and eligibility, Duration and schedule of courses, "
                + "Placement support and career guidance. "
                + "Keep responses friendly, concise and helpful. "
                + "Always end by asking if they would like to enroll or need more info.";

        String requestBody = "{"
                + "\"model\": \"llama-3.3-70b-versatile\","
                + "\"messages\": ["
                + "  {\"role\": \"system\", \"content\": \"" + systemPrompt.replace("\"", "\\\"") + "\"},"
                + "  {\"role\": \"user\", \"content\": \"" + userQuestion.replace("\"", "\\\"").replace("\n", "\\n") + "\"}"
                + "],"
                + "\"max_tokens\": 500"
                + "}";

        try {
            String response = webClient.post()
                    .uri("/openai/v1/chat/completions")
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            // Parse JSON properly using Jackson
            JsonNode root = objectMapper.readTree(response);
            String content = root
                    .path("choices")
                    .get(0)
                    .path("message")
                    .path("content")
                    .asText();

            return content;

        } catch (Exception e) {
            return "Thank you for your enquiry! Please contact us at info@edutech.com for more details.";
        }
    }
}