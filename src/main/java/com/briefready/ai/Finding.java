package com.briefready.ai;

import com.briefready.decision.Status;

public record Finding(String topic, Status status, String quote, String note) {
}