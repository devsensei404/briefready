package com.briefready.web;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.briefready.service.ReviewService;

@RestController
public class ReviewController {

    private static final int MAX_CHARS = 4000;

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PostMapping("/api/review")
    public ReviewResponse review(@RequestBody ReviewRequest body) {
        String text = cleanText(body.request());
        return reviewService.review(text);
    }

    private String cleanText(String raw) {
        String text = raw == null ? "" : raw.trim();
        if (text.isEmpty()) {
            throw new BadRequestException("EMPTY_REQUEST", "Please paste a project request.");
        }
        if (text.length() > MAX_CHARS) {
            throw new BadRequestException("TOO_LONG",
                    "The request is too long. The limit is " + MAX_CHARS + " characters.");
        }
        return text;
    }
}