package com.recoverai.ai;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class GeminiAIService {
    
    @Value("${ai.gemini.api-key}")
    private String apiKey;
    
    @Value("${ai.gemini.base-url}")
    private String baseUrl;
    
    private final WebClient webClient;
    
    public GeminiAIService() {
        this.webClient = WebClient.builder().build();
    }
    
    @SuppressWarnings("unchecked")
    public String analyzeText(String text) {
        try {
            String endpoint = baseUrl + "/models/gemini-pro:generateContent?key=" + apiKey;
            
            Map<String, Object> requestBody = new HashMap<>();
            Map<String, Object> content = new HashMap<>();
            content.put("parts", List.of(Map.of("text", text)));
            requestBody.put("contents", List.of(content));
            
            Map<String, Object> response = webClient.post()
                    .uri(endpoint)
                    .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
            
            return extractTextFromResponse(response);
            
        } catch (Exception e) {
            System.err.println("Gemini AI error: " + e.getMessage());
            return "AI analysis unavailable";
        }
    }
    
    public String analyzeSentiment(String text) {
        String prompt = "Analyze the sentiment and emotional tone of the following text. " +
                "Provide: 1) Overall sentiment (positive/negative/neutral), " +
                "2) Emotional indicators, " +
                "3) Any concerning mental health signals, " +
                "4) Supportive recommendations.\n\nText: " + text;
        
        return analyzeText(prompt);
    }
    
    public String analyzeMedicalDocument(String extractedText) {
        String prompt = "Analyze this medical document and extract:\n" +
                "1. Key diagnoses\n" +
                "2. Prescribed medications and dosages\n" +
                "3. Important medical findings\n" +
                "4. Follow-up instructions\n" +
                "5. Any red flags or critical notes\n\n" +
                "Document text:\n" + extractedText;
        
        return analyzeText(prompt);
    }
    
    public String simplifyMedicalBill(String billText) {
        String prompt = "Simplify this medical bill for a patient. Explain:\n" +
                "1. What each charge is for in plain language\n" +
                "2. Total amount and breakdown\n" +
                "3. What insurance covered vs patient responsibility\n" +
                "4. Any potential errors or unusual charges\n" +
                "5. Money-saving tips or appeals potential\n\n" +
                "Bill details:\n" + billText;
        
        return analyzeText(prompt);
    }
    
    public String analyzeWoundImage(String imageDescription) {
        String prompt = "Based on this wound description, provide:\n" +
                "1. Healing status assessment\n" +
                "2. Signs of infection or complications\n" +
                "3. Recommendations for wound care\n" +
                "4. Whether medical attention is needed\n\n" +
                "Description: " + imageDescription;
        
        return analyzeText(prompt);
    }
    
    public String analyzeMotionForm(String exerciseType, String detectedIssues) {
        String prompt = "Analyze this physical therapy exercise session:\n" +
                "Exercise: " + exerciseType + "\n" +
                "Detected issues: " + detectedIssues + "\n\n" +
                "Provide:\n" +
                "1. Form correction advice\n" +
                "2. Safety recommendations\n" +
                "3. Progressive improvement suggestions\n" +
                "4. Modifications for better performance";
        
        return analyzeText(prompt);
    }
    
    @SuppressWarnings("unchecked")
    private String extractTextFromResponse(Map<String, Object> response) {
        try {
            if (response == null) {
                return "No response from AI";
            }
            
            List<Map<String, Object>> candidates = (List<Map<String, Object>>) response.get("candidates");
            if (candidates == null || candidates.isEmpty()) {
                return "No AI response generated";
            }
            
            Map<String, Object> firstCandidate = candidates.get(0);
            Map<String, Object> content = (Map<String, Object>) firstCandidate.get("content");
            if (content == null) {
                return "Invalid AI response format";
            }
            
            List<Map<String, Object>> parts = (List<Map<String, Object>>) content.get("parts");
            if (parts == null || parts.isEmpty()) {
                return "No text in AI response";
            }
            
            Map<String, Object> firstPart = parts.get(0);
            String text = (String) firstPart.get("text");
            
            return text != null ? text.trim() : "Empty AI response";
            
        } catch (Exception e) {
            System.err.println("Error extracting AI response: " + e.getMessage());
            return "Error processing AI response";
        }
    }
}
