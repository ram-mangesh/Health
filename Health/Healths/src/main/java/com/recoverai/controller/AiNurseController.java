package com.recoverai.controller;

import com.recoverai.service.AIService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.Map;

@RestController
@RequestMapping("/api/ai-nurse")
@CrossOrigin(origins = "*")
public class AiNurseController {

    @Autowired
    private AIService aiService;

    @PostMapping("/ask")
    @PreAuthorize("isAuthenticated()")
    public Mono<ResponseEntity<Map<String, String>>> askRavi(@RequestBody Map<String, String> request) {
        String question = request.get("question");
        if (question == null || question.isEmpty()) {
            return Mono.just(ResponseEntity.badRequest().body(Map.of("response", "Question cannot be empty")));
        }

        return aiService.askNurseRavi(question)
                .map(response -> ResponseEntity.ok(Map.of("response", response)));
    }
}
