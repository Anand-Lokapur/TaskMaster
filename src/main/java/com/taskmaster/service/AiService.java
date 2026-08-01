package com.taskmaster.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class AiService {

    @Value("${app.ai.enabled:false}")
    private boolean enabled;

    public String generateTaskDescription(String input) {
        if (!enabled || input == null || input.isBlank()) {
            return "Generated task description: " + input;
        }
        return "AI-generated description for: " + input;
    }

    public String summarize(String text) {
        if (text == null || text.isBlank()) {
            return "";
        }
        if (text.length() <= 120) {
            return text;
        }
        return text.substring(0, 117) + "...";
    }
}