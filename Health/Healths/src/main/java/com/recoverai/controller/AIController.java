package com.recoverai.controller;

import com.recoverai.service.AIService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.Map;

@RestController
@RequestMapping("/api/ai")
@CrossOrigin(origins = "*")
public class AIController {

    @Autowired
    private AIService aiService;

    @PostMapping("/analyze-sentiment")
    public Mono<ResponseEntity<Map<String, String>>> analyzeSentiment(@RequestBody Map<String, String> request) {
        String text = request.get("text");
        if (text == null || text.isEmpty()) {
            return Mono.just(ResponseEntity.badRequest().body(Map.of("error", "Text cannot be empty")));
        }

        return aiService.analyzeSentiment(text)
                .map(response -> ResponseEntity.ok(Map.of("sentiment", response)));
    }
}
