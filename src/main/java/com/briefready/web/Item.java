package com.briefready.web;

import com.briefready.decision.Status;

public record Item(int id, String topic, Status status, String quote, String note) {
}