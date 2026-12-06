package com.briefready.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class QuoteCheckerTest {

    private final QuoteChecker checker = new QuoteChecker();

    @Test
    void findsExactQuote() {
        assertEquals("modern", checker.find("Build a modern website quickly", "modern"));
    }

    @Test
    void ignoresCapitalsAndReturnsOriginalText() {
        assertEquals("MODERN", checker.find("Build a MODERN website", "modern"));
    }

    @Test
    void ignoresExtraSpacesAndLineBreaks() {
        assertEquals("within   a\nweek", checker.find("finish within   a\nweek please", "within a week"));
    }

    @Test
    void returnsNullWhenQuoteIsNotInText() {
        assertNull(checker.find("Build a website", "mobile app"));
    }

    @Test
    void returnsNullForNullBlankOrTooShortQuote() {
        assertNull(checker.find("Build a website", null));
        assertNull(checker.find("Build a website", "   "));
        assertNull(checker.find("Build a website", "a"));
    }

    @Test
    void treatsSpecialCharactersAsPlainText() {
        assertEquals("$5 (approx)", checker.find("Cost is $5 (approx) only", "$5 (approx)"));
    }
}