package com.digitalheroes.pagepulse.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record BatchAnalysisRequest(
        @NotEmpty(message = "Batch requests list cannot be empty")
        @Size(max = 5, message = "Maximum 5 URLs allowed per batch request")
        List<@Valid PageAnalysisRequest> requests
) {
}
