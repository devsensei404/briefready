package com.briefready.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.briefready.ai.Finding;
import com.briefready.ai.GeminiClient;
import com.briefready.ai.GeminiResult;
import com.briefready.ai.VagueFinding;
import com.briefready.decision.Decision;
import com.briefready.decision.Status;
import com.briefready.web.Item;
import com.briefready.web.ReviewResponse;
import com.briefready.web.VagueTerm;

@Service
public class ReviewService {

    private static final String NOT_MENTIONED = "This is not mentioned in the request.";
    private static final String QUOTE_NOT_FOUND = "No matching text was found in the request.";
    private static final String VAGUE_WORDING = "The wording is vague, so this needs to be confirmed.";

    private final GeminiClient geminiClient;
    private final QuoteChecker quoteChecker;
    private final BriefBuilder briefBuilder;
    private final QuestionBuilder questionBuilder;

    public ReviewService(GeminiClient geminiClient, QuoteChecker quoteChecker,
                         BriefBuilder briefBuilder, QuestionBuilder questionBuilder) {
        this.geminiClient = geminiClient;
        this.quoteChecker = quoteChecker;
        this.briefBuilder = briefBuilder;
        this.questionBuilder = questionBuilder;
    }

    public ReviewResponse review(String text) {
        GeminiResult result = geminiClient.analyse(text);
        List<VagueTerm> vagueTerms = checkedVagueTerms(text, result.vagueTerms());
        List<Item> items = checkedItems(text, result.findings(), vagueTerms);
        return new ReviewResponse(
                text,
                sortForDisplay(items),
                vagueTerms,
                briefBuilder.brief(text, items),
                briefBuilder.checklist(items),
                questionBuilder.questions(items));
    }

    private List<Item> checkedItems(String text, List<Finding> findings, List<VagueTerm> vagueTerms) {
        Set<String> flaggedAsVague = new HashSet<>();
        for (VagueTerm vague : vagueTerms) {
            flaggedAsVague.add(vague.quote().toLowerCase());
            flaggedAsVague.add(vague.term().toLowerCase());
        }
        List<Item> items = new ArrayList<>();
        for (Decision decision : Decision.values()) {
            items.add(buildItem(text, decision, findFinding(findings, decision), flaggedAsVague));
        }
        return items;
    }

    private Finding findFinding(List<Finding> findings, Decision decision) {
        for (Finding finding : findings) {
            if (finding != null && decision.label().equalsIgnoreCase(clean(finding.topic()))) {
                return finding;
            }
        }
        return null;
    }

    private Item buildItem(String text, Decision decision, Finding finding, Set<String> flaggedAsVague) {
        if (finding == null || finding.status() == null) {
            return missingItem(decision, NOT_MENTIONED);
        }
        if (finding.status() == Status.MISSING) {
            return missingItem(decision, noteOrDefault(finding.note(), NOT_MENTIONED));
        }
        String quote = quoteChecker.find(text, finding.quote());
        if (quote == null) {
            return missingItem(decision, QUOTE_NOT_FOUND);
        }
        Status status = finding.status();
        String note = noteOrDefault(finding.note(), "");
        if (status == Status.CONFIRMED && flaggedAsVague.contains(quote.toLowerCase())) {
            status = Status.UNCLEAR;
            note = VAGUE_WORDING;
        }
        return new Item(0, decision.label(), status, quote, note);
    }

    private Item missingItem(Decision decision, String note) {
        return new Item(0, decision.label(), Status.MISSING, null, note);
    }

    private List<VagueTerm> checkedVagueTerms(String text, List<VagueFinding> found) {
        List<VagueTerm> terms = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (VagueFinding vague : found) {
            if (vague == null) {
                continue;
            }
            String quote = quoteChecker.find(text, vague.quote());
            if (quote == null) {
                quote = quoteChecker.find(text, vague.term());
            }
            if (quote == null || !seen.add(quote.toLowerCase())) {
                continue;
            }
            String term = clean(vague.term()).isEmpty() ? quote : clean(vague.term());
            terms.add(new VagueTerm(term, quote, noteOrDefault(vague.why(), "")));
        }
        return terms;
    }

    private List<Item> sortForDisplay(List<Item> items) {
        List<Item> sorted = new ArrayList<>(items);
        sorted.sort(Comparator.comparingInt(item -> rank(item.status())));
        List<Item> numbered = new ArrayList<>();
        for (int i = 0; i < sorted.size(); i++) {
            Item item = sorted.get(i);
            numbered.add(new Item(i + 1, item.topic(), item.status(), item.quote(), item.note()));
        }
        return numbered;
    }

    private int rank(Status status) {
        return switch (status) {
            case MISSING -> 0;
            case UNCLEAR -> 1;
            case CONFIRMED -> 2;
        };
    }

    private String noteOrDefault(String note, String fallback) {
        return clean(note).isEmpty() ? fallback : clean(note);
    }

    private String clean(String text) {
        return text == null ? "" : text.trim();
    }
}