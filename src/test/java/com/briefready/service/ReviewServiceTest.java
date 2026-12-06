package com.briefready.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.briefready.ai.Finding;
import com.briefready.ai.GeminiClient;
import com.briefready.ai.GeminiResult;
import com.briefready.ai.VagueFinding;
import com.briefready.decision.Status;
import com.briefready.web.Item;
import com.briefready.web.ReviewResponse;

class ReviewServiceTest {

    private ReviewService serviceReturning(GeminiResult fakeAnswer) {
        GeminiClient fakeClient = new GeminiClient("test-key", "test-model") {
            @Override
            public GeminiResult analyse(String requestText) {
                return fakeAnswer;
            }
        };
        return new ReviewService(fakeClient, new QuoteChecker(), new BriefBuilder(), new QuestionBuilder());
    }

    private Item itemFor(ReviewResponse response, String topic) {
        return response.items().stream()
                .filter(item -> item.topic().equals(topic))
                .findFirst()
                .orElseThrow();
    }

    @Test
    void madeUpQuoteBecomesMissing() {
        GeminiResult fake = new GeminiResult(
                List.of(new Finding("Deliverable", Status.CONFIRMED, "mobile app", "invented")),
                List.of());
        ReviewResponse response = serviceReturning(fake).review("Build a website");

        Item deliverable = itemFor(response, "Deliverable");
        assertEquals(Status.MISSING, deliverable.status());
        assertNull(deliverable.quote());
    }

    @Test
    void alwaysReturnsTwelveItemsWithMissingFirst() {
        GeminiResult fake = new GeminiResult(
                List.of(new Finding("Deliverable", Status.CONFIRMED, "website", "ok")),
                List.of());
        ReviewResponse response = serviceReturning(fake).review("Build a website");

        assertEquals(12, response.items().size());
        assertEquals(Status.MISSING, response.items().get(0).status());
        assertEquals("Deliverable", response.items().get(11).topic());
        assertEquals(1, response.items().get(0).id());
        assertEquals(12, response.items().get(11).id());
    }

    @Test
    void quoteIsReturnedAsWrittenInTheRequest() {
        GeminiResult fake = new GeminiResult(
                List.of(new Finding("Deliverable", Status.CONFIRMED, "website", "ok")),
                List.of());
        ReviewResponse response = serviceReturning(fake).review("Build a WEBSITE");

        assertEquals("WEBSITE", itemFor(response, "Deliverable").quote());
    }

    @Test
    void confirmedQuoteFlaggedAsVagueBecomesUnclear() {
        GeminiResult fake = new GeminiResult(
                List.of(new Finding("Style or design", Status.CONFIRMED, "modern", "ok")),
                List.of(new VagueFinding("modern", "modern", "subjective")));
        ReviewResponse response = serviceReturning(fake).review("Build a modern website");

        assertEquals(Status.UNCLEAR, itemFor(response, "Style or design").status());
    }
}