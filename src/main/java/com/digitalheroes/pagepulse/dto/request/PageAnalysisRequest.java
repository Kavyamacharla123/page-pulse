package com.digitalheroes.pagepulse.dto.request;

import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.URL;

public record PageAnalysisRequest(
        @NotBlank(message = "URL cannot be blank")
        @URL(message = "URL must be a valid HTTP or HTTPS web address")
        String url,

        Boolean includeLinks,
        Boolean includeImages,
        Integer timeoutMs
) {
    public PageAnalysisRequest {
        if (includeLinks == null) includeLinks = true;
        if (includeImages == null) includeImages = true;
        if (timeoutMs == null || timeoutMs <= 0) timeoutMs = 5000;
    }
}
