package com.briefready.decision;

public enum Decision {
    DELIVERABLE("Deliverable", Priority.HIGH,
            "what is to be built or delivered",
            "What exactly should be delivered?"),
    PAGES("Pages or screens", Priority.HIGH,
            "the pages, screens or sections needed",
            "Which pages or screens are needed, and how many?"),
    FEATURES("Features", Priority.HIGH,
            "what the product must be able to do",
            "What must it be able to do? Please list the main features."),
    CONTENT("Content", Priority.HIGH,
            "who provides the text, images, logo or data",
            "Who will provide the text, images and other content, and by when?"),
    DEADLINE("Deadline", Priority.HIGH,
            "a date or time limit",
            "What is the exact deadline, and are there milestones?"),
    DONE("Definition of done", Priority.HIGH,
            "how we will know the work is finished and accepted",
            "How will we know the work is finished and accepted?"),
    BUDGET("Budget", Priority.MEDIUM,
            "payment, budget or cost",
            "What is the budget, and how will payment work?"),
    STYLE("Style or design", Priority.MEDIUM,
            "the look, brand or examples to follow",
            "Can you share examples or brand details for the look you want?"),
    PLATFORMS("Platforms and devices", Priority.MEDIUM,
            "web, mobile, browsers or devices",
            "Which devices or platforms should it work on?"),
    APPROVER("Approver and contact", Priority.MEDIUM,
            "who approves the work and who answers questions",
            "Who approves the work, and who is the contact person?"),
    HOSTING("Hosting and domain", Priority.LOW,
            "where it is hosted, domain, accounts",
            "Who handles hosting and the domain?"),
    REVISIONS("Revisions and support", Priority.LOW,
            "how many changes are included, support after delivery",
            "How many rounds of changes are included, and is support needed after delivery?");

    private final String label;
    private final Priority priority;
    private final String meaning;
    private final String question;

    Decision(String label, Priority priority, String meaning, String question) {
        this.label = label;
        this.priority = priority;
        this.meaning = meaning;
        this.question = question;
    }

    public String label() {
        return label;
    }

    public Priority priority() {
        return priority;
    }

    public String meaning() {
        return meaning;
    }

    public String question() {
        return question;
    }

    public static Decision fromLabel(String label) {
        if (label == null) {
            return null;
        }
        for (Decision decision : values()) {
            if (decision.label.equalsIgnoreCase(label.trim())) {
                return decision;
            }
        }
        return null;
    }
}