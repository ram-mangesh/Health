package com.recoverai.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class AIService {

    private final WebClient webClient;

    // List of Ollama nodes provided by user
    private final List<AINode> nodes = new ArrayList<>();

    public AIService(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.build();
        initializeNodes();
    }

    private void initializeNodes() {
        // Adding priority nodes from your list
        nodes.add(new AINode("114.33.97.89:11434", "llama3.2-vision:11b", true));
        nodes.add(new AINode("114.33.97.89:11434", "pixtral-12b", true));
        nodes.add(new AINode("130.34.83.45:11434", "gemma-3-27b-it-Q4_K_M:latest", false));
        nodes.add(new AINode("217.81.141.133:11434", "deepseek-r1:latest", false));
        nodes.add(new AINode("173.225.104.146:11434", "qwen3:14b", false));
        nodes.add(new AINode("195.201.147.106:11434", "smollm2:135m", false));
    }

    public Mono<String> analyzeWound(String base64Image) {
        String prompt = "Analyze this medical wound image. Identify signs of infection (redness, pus, swelling). " +
                "Rate the urgency as HIGH, MEDIUM, or LOW. Provide a simplified explanation for the patient.";
        
        return callOllamaWithFallback(prompt, base64Image, true);
    }

    public Mono<String> simplifyBill(String billText, String base64Image) {
        StringBuilder promptBuilder = new StringBuilder();
        promptBuilder.append("Analyze this medical bill and provide a plain English summary for the patient.\n\n");
        promptBuilder.append("INSTRUCTIONS:\n");
        promptBuilder.append("- List every charge and explain what it means in simple terms.\n");
        promptBuilder.append("- Identify the total amount due.\n");
        promptBuilder.append("- Flag any duplicate or suspicious charges clearly.\n\n");
        
        if (billText != null && !billText.toLowerCase().contains("failed") && !billText.trim().isEmpty()) {
            promptBuilder.append("TEXT CONTENT:\n").append(billText).append("\n\n");
        }
        
        log.info("Preparing bill simplification prompt. Text length: {}, Vision: {}", 
            (billText != null ? billText.length() : 0), (base64Image != null));
        
        return callOllamaWithFallback(promptBuilder.toString(), base64Image, base64Image != null);
    }

    public Mono<String> analyzeMedicalDocument(String text, String base64Image) {
        String prompt = "Analyze this medical document (image and extracted text provided). " +
                "1. Simplify any complex medical terms for the patient. " +
                "2. Identify all medications, their dosages, and schedules clearly. " +
                "3. Identify any urgent instructions or follow-ups. " +
                "Text content: " + text;
        
        return callOllamaWithFallback(prompt, base64Image, base64Image != null);
    }

    public Mono<String> analyzeSentiment(String text) {
        String prompt = "Analyze the emotional tone of this journal entry. " +
                "Respond with ONLY the overall sentiment (Positive, Negative, or Neutral) " +
                "followed by a short piece of encouraging advice for the patient.\n\n" +
                "Entry: " + text;
        
        return callOllamaWithFallback(prompt, null, false);
    }

    public Mono<String> askNurseRavi(String question) {
        String prompt = "You are 'Ravi', a friendly and compassionate AI Nurse. Your goal is to help patients with minor illnesses, recovery tips, and medication reminders. " +
                "IMPORTANT: If the user describes severe symptoms (chest pain, heavy bleeding, unconsciousness), tell them to call an ambulance (102) immediately. " +
                "Keep your answers concise, empathetic, and professional. " +
                "Patient Question: " + question;
        
        return callOllamaWithFallback(prompt, null, false);
    }

    public Mono<String> analyzeEnvironment(String base64Image) {
        String prompt = "Analyze this image of a patient's recovery environment/room. " +
                "1. Score the cleanliness from 1-10. " +
                "2. Identify any hazards (tripping risks, unsanitary items). " +
                "3. Provide 3 specific tips to improve the environment for better recovery.";
        
        return callOllamaWithFallback(prompt, base64Image, true);
    }

    private Mono<String> callOllamaWithFallback(String prompt, String base64Image, boolean needsVision) {
        return reactor.core.publisher.Flux.fromIterable(nodes)
                .filter(node -> !needsVision || node.isVisionCapable)
                .concatMap(node -> {
                    log.info("Attempting AI request on node: {} with model: {}", node.address, node.model);
                    return webClient.post()
                            .uri("http://" + node.address + "/api/generate")
                            .bodyValue(Map.of(
                                    "model", node.model,
                                    "prompt", prompt,
                                    "stream", false,
                                    "images", base64Image != null ? List.of(base64Image) : List.of()
                            ))
                            .retrieve()
                            .bodyToMono(Map.class)
                            .map(response -> {
                                if (response != null && response.containsKey("response")) {
                                    return (String) response.get("response");
                                }
                                throw new RuntimeException("Invalid AI response structure");
                            })
                            .timeout(java.time.Duration.ofSeconds(300)) // Increased to 5 minutes for Vision models
                            .doOnSuccess(res -> log.info("AI Success from node: {}", node.address))
                            .onErrorResume(e -> {
                                log.warn("Node {} failed: {}. Moving to next node...", node.address, e.getMessage());
                                return Mono.empty();
                            });
                })
                .next() // Take the first successful response
                .switchIfEmpty(Mono.just("AI analysis is currently unavailable. Our medical team has been notified."));
    }

    private static class AINode {
        String address;
        String model;
        boolean isVisionCapable;

        AINode(String address, String model, boolean isVisionCapable) {
            this.address = address;
            this.model = model;
            this.isVisionCapable = isVisionCapable;
        }
    }
}
