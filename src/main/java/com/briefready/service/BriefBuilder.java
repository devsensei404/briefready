package com.briefready.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.briefready.decision.Status;
import com.briefready.web.Item;

@Component
public class BriefBuilder {

    private static final String TO_BE_CONFIRMED = "To be confirmed";

    public String brief(String original, List<Item> items) {
        StringBuilder brief = new StringBuilder();
        brief.append("Project brief (draft)\n\n");
        brief.append("Original request:\n\"").append(original).append("\"\n\n");
        for (Item item : items) {
            brief.append(item.topic()).append(": ").append(briefDetail(item)).append("\n");
        }
        return brief.toString().trim();
    }

    public List<String> checklist(List<Item> items) {
        List<String> checklist = new ArrayList<>();
        for (Item item : items) {
            String detail = item.status() == Status.CONFIRMED && item.quote() != null
                    ? oneLine(item.quote())
                    : TO_BE_CONFIRMED;
            checklist.add(item.topic() + ": " + detail);
        }
        return checklist;
    }

    private String briefDetail(Item item) {
        if (item.quote() == null) {
            return TO_BE_CONFIRMED;
        }
        String quoted = "\"" + oneLine(item.quote()) + "\"";
        if (item.status() == Status.CONFIRMED) {
            return quoted;
        }
        return TO_BE_CONFIRMED + " (client wrote: " + quoted + ")";
    }

    private String oneLine(String text) {
        return text.trim().replaceAll("\\s+", " ");
    }
}