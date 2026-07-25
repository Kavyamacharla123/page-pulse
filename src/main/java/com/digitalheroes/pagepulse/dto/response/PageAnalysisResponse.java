package com.digitalheroes.pagepulse.dto.response;

import java.time.LocalDateTime;
import java.util.List;

public record PageAnalysisResponse(
        String targetUrl,
        int httpStatusCode,
        long responseTimeMs,
        String title,
        String metaDescription,
        String canonicalUrl,
        String openGraphTitle,
        String openGraphImage,
        List<HeadingDetail> headings,
        List<LinkDetail> links,
        List<ImageDetail> images,
        SeoScoreBreakdown seoScore,
        LocalDateTime analyzedAt
) {
}
