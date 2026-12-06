package com.briefready.ai;

import java.util.List;

public record GeminiResult(List<Finding> findings, List<VagueFinding> vagueTerms) {
}