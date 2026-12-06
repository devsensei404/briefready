package com.briefready.service;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Component;

@Component
public class QuoteChecker {

    private static final int MIN_LENGTH = 2;

    public String find(String original, String quote) {
        if (original == null || quote == null) {
            return null;
        }
        String trimmed = quote.trim();
        if (trimmed.length() < MIN_LENGTH) {
            return null;
        }
        Matcher matcher = buildPattern(trimmed).matcher(original);
        return matcher.find() ? matcher.group() : null;
    }

    private Pattern buildPattern(String quote) {
        String[] words = quote.split("\\s+");
        StringBuilder regex = new StringBuilder();
        for (int i = 0; i < words.length; i++) {
            if (i > 0) {
                regex.append("\\s+");
            }
            regex.append(Pattern.quote(words[i]));
        }
        return Pattern.compile(regex.toString(), Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    }
}