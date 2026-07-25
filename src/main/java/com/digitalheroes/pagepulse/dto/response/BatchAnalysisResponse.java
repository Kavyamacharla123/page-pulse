package com.digitalheroes.pagepulse.dto.response;

import java.util.List;

public record BatchAnalysisResponse(
        int totalProcessed,
        int successCount,
        int failureCount,
        List<PageAnalysisResponse> results
) {
}
