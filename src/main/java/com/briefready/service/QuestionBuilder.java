package com.briefready.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Component;

import com.briefready.decision.Decision;
import com.briefready.decision.Status;
import com.briefready.web.Item;
import com.briefready.web.Question;

@Component
public class QuestionBuilder {

    private static final int MAX_QUESTIONS = 8;

    public List<Question> questions(List<Item> items) {
        List<Question> questions = new ArrayList<>();
        for (Item item : items) {
            Question question = questionFor(item);
            if (question != null) {
                questions.add(question);
            }
        }
        questions.sort(Comparator.comparing(Question::priority));
        if (questions.size() > MAX_QUESTIONS) {
            return new ArrayList<>(questions.subList(0, MAX_QUESTIONS));
        }
        return questions;
    }

    private Question questionFor(Item item) {
        if (item.status() == Status.CONFIRMED) {
            return null;
        }
        Decision decision = Decision.fromLabel(item.topic());
        if (decision == null) {
            return null;
        }
        String text = decision.question();
        if (item.status() == Status.UNCLEAR && item.quote() != null) {
            text = "You wrote \"" + oneLine(item.quote()) + "\". " + text;
        }
        return new Question(decision.priority(), text);
    }

    private String oneLine(String text) {
        return text.trim().replaceAll("\\s+", " ");
    }
}