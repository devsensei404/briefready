package com.briefready.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.briefready.decision.Decision;
import com.briefready.decision.Priority;
import com.briefready.decision.Status;
import com.briefready.web.Item;
import com.briefready.web.Question;

class QuestionBuilderTest {

    private final QuestionBuilder builder = new QuestionBuilder();

    private Item item(Decision decision, Status status, String quote) {
        return new Item(1, decision.label(), status, quote, "note");
    }

    @Test
    void confirmedItemGivesNoQuestion() {
        List<Question> questions = builder.questions(List.of(item(Decision.DELIVERABLE, Status.CONFIRMED, "website")));
        assertTrue(questions.isEmpty());
    }

    @Test
    void missingItemUsesTheDecisionQuestion() {
        List<Question> questions = builder.questions(List.of(item(Decision.BUDGET, Status.MISSING, null)));
        assertEquals(1, questions.size());
        assertEquals(Decision.BUDGET.question(), questions.get(0).text());
        assertEquals(Priority.MEDIUM, questions.get(0).priority());
    }

    @Test
    void unclearItemStartsWithYouWrote() {
        List<Question> questions = builder.questions(List.of(item(Decision.DEADLINE, Status.UNCLEAR, "quickly")));
        assertEquals("You wrote \"quickly\". " + Decision.DEADLINE.question(), questions.get(0).text());
        assertEquals(Priority.HIGH, questions.get(0).priority());
    }

    @Test
    void questionsAreSortedHighFirst() {
        List<Question> questions = builder.questions(List.of(
                item(Decision.HOSTING, Status.MISSING, null),
                item(Decision.DEADLINE, Status.MISSING, null),
                item(Decision.BUDGET, Status.MISSING, null)));
        assertEquals(List.of(Priority.HIGH, Priority.MEDIUM, Priority.LOW),
                questions.stream().map(Question::priority).toList());
    }

    @Test
    void keepsAtMostEightQuestions() {
        List<Item> allMissing = new ArrayList<>();
        for (Decision decision : Decision.values()) {
            allMissing.add(item(decision, Status.MISSING, null));
        }
        List<Question> questions = builder.questions(allMissing);
        assertEquals(8, questions.size());
        assertEquals(Priority.HIGH, questions.get(0).priority());
    }
}