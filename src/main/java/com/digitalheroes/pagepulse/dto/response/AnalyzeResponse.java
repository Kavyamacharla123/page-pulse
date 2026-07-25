package com.digitalheroes.pagepulse.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnalyzeResponse {

    private String targetUrl;
    private int status;
    private long responseTime;
    private String title;
    private String metaDescription;
    private int h1Count;
    private int imagesWithoutAlt;
    private int wordCount;
}
