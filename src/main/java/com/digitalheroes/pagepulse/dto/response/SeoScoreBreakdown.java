package com.digitalheroes.pagepulse.dto.response;

import java.util.List;

public record SeoScoreBreakdown(
        int totalScore,
        List<String> passedChecks,
        List<String> warnings,
        List<String> errors
) {
}
