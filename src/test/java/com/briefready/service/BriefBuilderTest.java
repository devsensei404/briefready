package com.briefready.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.briefready.decision.Status;
import com.briefready.web.Item;

class BriefBuilderTest {

    private final BriefBuilder builder = new BriefBuilder();

    private List<Item> sampleItems() {
        return List.of(
                new Item(1, "Deliverable", Status.CONFIRMED, "website", "note"),
                new Item(2, "Deadline", Status.UNCLEAR, "quickly", "note"),
                new Item(3, "Budget", Status.MISSING, null, "note"));
    }

    @Test
    void briefIncludesTheOriginalRequest() {
        String brief = builder.brief("Build a website quickly", sampleItems());
        assertTrue(brief.contains("\"Build a website quickly\""));
    }

    @Test
    void confirmedItemShowsTheClientQuote() {
        String brief = builder.brief("text", sampleItems());
        assertTrue(brief.contains("Deliverable: \"website\""));
    }

    @Test
    void unclearItemShowsToBeConfirmedWithTheQuote() {
        String brief = builder.brief("text", sampleItems());
        assertTrue(brief.contains("Deadline: To be confirmed (client wrote: \"quickly\")"));
    }

    @Test
    void missingItemShowsToBeConfirmed() {
        String brief = builder.brief("text", sampleItems());
        assertTrue(brief.contains("Budget: To be confirmed"));
    }

    @Test
    void checklistUsesTheQuoteOnlyForConfirmedItems() {
        List<String> checklist = builder.checklist(sampleItems());
        assertEquals(List.of(
                "Deliverable: website",
                "Deadline: To be confirmed",
                "Budget: To be confirmed"), checklist);
    }
}