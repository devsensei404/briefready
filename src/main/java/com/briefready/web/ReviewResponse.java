package com.briefready.web;

import java.util.List;

public record ReviewResponse(String original, List<Item> items, List<VagueTerm> vagueTerms,
                             String brief, List<String> checklist, List<Question> questions) {
}