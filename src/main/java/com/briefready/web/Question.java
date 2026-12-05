package com.briefready.web;

import com.briefready.decision.Priority;

public record Question(Priority priority, String text) {
}