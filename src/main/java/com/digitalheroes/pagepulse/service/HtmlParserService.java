package com.digitalheroes.pagepulse.service;

import com.digitalheroes.pagepulse.dto.response.AnalyzeResponse;
import com.digitalheroes.pagepulse.util.UrlValidator;
import com.digitalheroes.pagepulse.util.WordCounter;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Connection;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;

/**
 * Service responsible for fetching HTML web pages via Jsoup, measuring performance latency,
 * and parsing DOM metadata, headings, image accessibility attributes, and word counts.
 */
@Slf4j
@Service
public class HtmlParserService {

    private static final String DEFAULT_USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36 PagePulse/1.0";

    @Value("${pagepulse.scraper.default-timeout-ms:5000}")
    private int defaultTimeoutMs;

    /**
     * Connects to target URL, measures network latency, and parses page content into an AnalyzeResponse.
     *
     * @param url Target web page URL
     * @return Formatted AnalyzeResponse DTO
     */
    public AnalyzeResponse parsePage(String url) {
        return parsePage(url, defaultTimeoutMs);
    }

    /**
     * Connects to target URL with a custom timeout, measures network latency, and parses page content.
     *
     * @param url Target web page URL
     * @param timeoutMs Timeout in milliseconds
     * @return Formatted AnalyzeResponse DTO
     */
    public AnalyzeResponse parsePage(String url, int timeoutMs) {
        UrlValidator.validate(url);

        log.info("Initiating HTML fetch and analysis for URL: {}", url);
        long startTime = System.currentTimeMillis();

        try {
            Connection.Response response = Jsoup.connect(url)
                    .userAgent(DEFAULT_USER_AGENT)
                    .timeout(timeoutMs)
                    .followRedirects(true)
                    .ignoreHttpErrors(true)
                    .execute();

            long responseTime = System.currentTimeMillis() - startTime;
            int statusCode = response.statusCode();

            log.info("Fetched URL: {} | Status: {} | Latency: {}ms", url, statusCode, responseTime);

            Document document = response.parse();

            String title = extractTitle(document);
            String metaDescription = extractMetaDescription(document);
            int h1Count = extractH1Count(document);
            int imagesWithoutAlt = extractImagesMissingAlt(document);
            int wordCount = WordCounter.countVisibleWords(document);

            return AnalyzeResponse.builder()
                    .targetUrl(url)
                    .status(statusCode)
                    .responseTime(responseTime)
                    .title(title)
                    .metaDescription(metaDescription)
                    .h1Count(h1Count)
                    .imagesWithoutAlt(imagesWithoutAlt)
                    .wordCount(wordCount)
                    .build();

        } catch (IOException e) {
            long responseTime = System.currentTimeMillis() - startTime;
            log.error("Failed to fetch/parse URL: {} after {}ms. Error: {}", url, responseTime, e.getMessage());
            throw new RuntimeException("Failed to fetch web page content: " + e.getMessage(), e);
        }
    }

    private String extractTitle(Document document) {
        if (document == null) return "";
        String title = document.title();
        if (title != null && !title.trim().isEmpty()) {
            return title.trim();
        }
        Element titleTag = document.selectFirst("title");
        return titleTag != null ? titleTag.text().trim() : "";
    }

    private String extractMetaDescription(Document document) {
        if (document == null) return "";

        // Check standard <meta name="description" content="...">
        Element metaDesc = document.selectFirst("meta[name=description i], meta[name=Description]");
        if (metaDesc != null && metaDesc.hasAttr("content")) {
            return metaDesc.attr("content").trim();
        }

        // Fallback to OpenGraph description <meta property="og:description" content="...">
        Element ogDesc = document.selectFirst("meta[property=og:description]");
        if (ogDesc != null && ogDesc.hasAttr("content")) {
            return ogDesc.attr("content").trim();
        }

        return "";
    }

    private int extractH1Count(Document document) {
        if (document == null) return 0;
        return document.select("h1").size();
    }

    private int extractImagesMissingAlt(Document document) {
        if (document == null) return 0;
        Elements images = document.select("img");
        int count = 0;
        for (Element img : images) {
            if (!img.hasAttr("alt") || img.attr("alt").trim().isEmpty()) {
                count++;
            }
        }
        return count;
    }
}
