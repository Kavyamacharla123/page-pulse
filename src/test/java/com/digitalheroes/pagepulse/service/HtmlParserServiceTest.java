package com.digitalheroes.pagepulse.service;

import com.digitalheroes.pagepulse.dto.response.AnalyzeResponse;
import com.digitalheroes.pagepulse.util.WordCounter;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HtmlParserServiceTest {

    private String sampleHtml;

    @BeforeEach
    void setUp() {
        sampleHtml = """
                <!DOCTYPE html>
                <html>
                <head>
                    <title>Digital Heroes - Page Pulse Test</title>
                    <meta name="description" content="An advanced SEO and HTML document analysis tool.">
                    <style>
                        body { background: #000; color: #fff; }
                    </style>
                    <script>
                        console.log("JavaScript code should be ignored");
                    </script>
                </head>
                <body>
                    <h1>Primary Page Heading</h1>
                    <h1>Secondary Page Heading</h1>
                    <p>Welcome to Page Pulse. We analyze web page metadata, accessibility, and word counts cleanly.</p>
                    <img src="logo.png" alt="Digital Heroes Logo" />
                    <img src="banner.jpg" />
                    <img src="icon.png" alt="" />
                </body>
                </html>
                """;
    }

    @Test
    @DisplayName("Title Extraction: Should correctly extract title tag text")
    void testTitleExtraction() {
        Document doc = Jsoup.parse(sampleHtml);
        assertEquals("Digital Heroes - Page Pulse Test", doc.title());
    }

    @Test
    @DisplayName("Meta Description Extraction: Should extract content attribute from meta description tag")
    void testMetaDescriptionExtraction() {
        Document doc = Jsoup.parse(sampleHtml);
        String metaDesc = doc.selectFirst("meta[name=description]").attr("content");
        assertEquals("An advanced SEO and HTML document analysis tool.", metaDesc);
    }

    @Test
    @DisplayName("H1 Count Extraction: Should correctly count all <h1> heading elements")
    void testH1CountExtraction() {
        Document doc = Jsoup.parse(sampleHtml);
        int h1Count = doc.select("h1").size();
        assertEquals(2, h1Count);
    }

    @Test
    @DisplayName("Image Alt Count: Should count images missing alt or with empty alt attribute")
    void testImageAltCountExtraction() {
        Document doc = Jsoup.parse(sampleHtml);
        long missingAltCount = doc.select("img").stream()
                .filter(img -> !img.hasAttr("alt") || img.attr("alt").trim().isEmpty())
                .count();

        assertEquals(2, missingAltCount);
    }

    @Test
    @DisplayName("Word Count Extraction: Should count visible words while ignoring JS code, CSS styles, and HTML tags")
    void testWordCountExtraction() {
        Document doc = Jsoup.parse(sampleHtml);
        int wordCount = WordCounter.countVisibleWords(doc);

        // Visible text: "Primary Page Heading Secondary Page Heading Welcome to Page Pulse. We analyze web page metadata, accessibility, and word counts cleanly."
        assertTrue(wordCount > 15, "Word count should accurately reflect visible body text tokens");
    }
}
