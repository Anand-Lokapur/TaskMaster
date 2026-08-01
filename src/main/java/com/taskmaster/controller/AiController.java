package com.taskmaster.controller;

import com.taskmaster.service.AiService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
public class AiController {

    private final AiService aiService;

    @PostMapping("/generate-description")
    public ResponseEntity<Map<String, String>> generateDescription(@RequestParam String input) {
        return ResponseEntity.ok(Map.of("description", aiService.generateTaskDescription(input)));
    }

    @PostMapping("/summarize")
    public ResponseEntity<Map<String, String>> summarize(@RequestParam String text) {
        return ResponseEntity.ok(Map.of("summary", aiService.summarize(text)));
    }
}