package com.briefready.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.briefready.decision.Priority;
import com.briefready.decision.Status;
import com.briefready.web.Item;
import com.briefready.web.Question;
import com.briefready.web.ReviewResponse;
import com.briefready.web.VagueTerm;

@Service
public class ReviewService {

    public ReviewResponse review(String text) {
        List<Item> items = List.of(
                new Item(1, "Pages or screens", Status.MISSING, null, "The number of pages is not stated."),
                new Item(2, "Style or design", Status.UNCLEAR, "modern", "Style is not defined."),
                new Item(3, "Deliverable", Status.CONFIRMED, "Build a modern website", "A website is requested."));

        List<VagueTerm> vagueTerms = List.of(
                new VagueTerm("modern", "modern", "No style or examples given."),
                new VagueTerm("quickly", "quickly", "No date or duration given."));

        String brief = "Project brief (draft)\n\nDeadline: To be confirmed\nPages or screens: To be confirmed";

        List<String> checklist = List.of(
                "Deliverable: a website",
                "Pages or screens: To be confirmed");

        List<Question> questions = List.of(
                new Question(Priority.HIGH, "Which pages or screens are needed, and how many?"),
                new Question(Priority.MEDIUM,
                        "You wrote \"modern\". Can you share examples or brand details for the look you want?"));

        return new ReviewResponse(text, items, vagueTerms, brief, checklist, questions);
    }
}