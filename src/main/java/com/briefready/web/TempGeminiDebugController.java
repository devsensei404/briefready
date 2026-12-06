package com.briefready.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.briefready.ai.GeminiClient;
import com.briefready.ai.GeminiResult;

// TEMPORARY: delete this file in Part 5, before deploying.
@RestController
public class TempGeminiDebugController {

    private final GeminiClient geminiClient;

    public TempGeminiDebugController(GeminiClient geminiClient) {
        this.geminiClient = geminiClient;
    }

    @GetMapping("/api/debug/gemini")
    public GeminiResult debug(@RequestParam String text) {
        return geminiClient.analyse(text);
    }
}