package com.minicommerce.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.minicommerce.dto.AnalyticsSummaryResponse;
import com.minicommerce.dto.InsightResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class GeminiService {

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.url}")
    private String apiUrl;

    private final AnalyticsService analyticsService;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final RestTemplate restTemplate = new RestTemplate();

    public InsightResponse generateInsight() {
        AnalyticsSummaryResponse summary = analyticsService.getSummary();
        String prompt = buildPrompt(summary);

        try {
            // Build request body (OpenAI-compatible format)
            Map<String, Object> message = new HashMap<>();
            message.put("role", "user");
            message.put("content", prompt);

            List<Map<String, Object>> messages = new ArrayList<>();
            messages.add(message);

            Map<String, Object> body = new HashMap<>();
            body.put("model", "llama-3.3-70b-versatile");
            body.put("messages", messages);
            body.put("max_tokens", 512);

            // Set headers with Bearer token
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

            ResponseEntity<String> response = restTemplate.postForEntity(apiUrl, entity, String.class);

            if (!response.getStatusCode().is2xxSuccessful()) {
                return new InsightResponse("Gagal generate insight. API error: " + response.getStatusCode());
            }

            // Parse OpenAI-compatible response: choices[0].message.content
            JsonNode root = objectMapper.readTree(response.getBody());
            String insight = root
                    .path("choices")
                    .get(0)
                    .path("message")
                    .path("content")
                    .asText("Insight tidak tersedia.");

            return new InsightResponse(insight);

        } catch (Exception e) {
            return new InsightResponse("Error saat menghubungi Groq: " + e.getMessage());
        }
    }

    // MUE

    // HEHE
    private String buildPrompt(AnalyticsSummaryResponse summary) {
        return String.format(
            "Kamu adalah business analyst. Berikan insight singkat (3-4 kalimat) dalam Bahasa Indonesia " +
            "berdasarkan data penjualan berikut:\n" +
            "- Total Revenue: Rp %s\n" +
            "- Total Orders: %d transaksi\n" +
            "- Produk Terlaris: %s\n\n" +
            "Berikan rekomendasi actionable untuk meningkatkan penjualan. " +
            "Tulis langsung tanpa header atau bullet point.",
            summary.getTotalRevenue() != null ? summary.getTotalRevenue().toPlainString() : "0",
            summary.getTotalOrders() != null ? summary.getTotalOrders() : 0,
            summary.getTopProduct() != null ? summary.getTopProduct() : "belum ada data"
        );
    }
}
