package com.digitalheroes.pagepulse.util;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WordCounterTest {

    @Test
    @DisplayName("Empty HTML: Should return 0 for empty or null HTML documents")
    void testEmptyHtml() {
        Document emptyDoc = Jsoup.parse("<html><body></body></html>");
        assertEquals(0, WordCounter.countVisibleWords(emptyDoc));
        assertEquals(0, WordCounter.countVisibleWords(null));
    }

    @Test
    @DisplayName("Normal HTML: Should accurately count visible words in standard HTML document")
    void testNormalHtml() {
        String html = """
                <!DOCTYPE html>
                <html>
                <body>
                    <h1>Page Pulse Heading</h1>
                    <p>This is a clean, normal paragraph of text.</p>
                </body>
                </html>
                """;
        Document doc = Jsoup.parse(html);
        int wordCount = WordCounter.countVisibleWords(doc);
        // "Page Pulse Heading This is a clean normal paragraph of text" = 11 words
        assertEquals(11, wordCount);
    }

    @Test
    @DisplayName("Large HTML: Should efficiently count words in a large HTML document")
    void testLargeHtml() {
        StringBuilder largeHtmlBuilder = new StringBuilder("<html><body>");
        for (int i = 0; i < 500; i++) {
            largeHtmlBuilder.append("<p>Paragraph item number ").append(i).append(" with test content.</p>");
        }
        largeHtmlBuilder.append("</body></html>");

        Document doc = Jsoup.parse(largeHtmlBuilder.toString());
        int wordCount = WordCounter.countVisibleWords(doc);
        assertTrue(wordCount >= 3000, "Large HTML word count should correctly process thousands of words");
    }

    @Test
    @DisplayName("Ignore Scripts: Should ignore inline and external JavaScript blocks")
    void testIgnoreScripts() {
        String htmlWithScript = """
                <html>
                <head>
                    <script type="text/javascript">
                        var hiddenScriptVariable = "This script contains many words that must be completely ignored by WordCounter";
                        function doSomething() { alert('Hello'); }
                    </script>
                </head>
                <body>
                    <p>Visible content only</p>
                </body>
                </html>
                """;
        Document doc = Jsoup.parse(htmlWithScript);
        int wordCount = WordCounter.countVisibleWords(doc);
        assertEquals(3, wordCount); // "Visible content only"
    }

    @Test
    @DisplayName("Ignore Styles: Should ignore inline and header CSS style blocks")
    void testIgnoreStyles() {
        String htmlWithStyle = """
                <html>
                <head>
                    <style>
                        body { margin: 0; padding: 0; background-color: #ffffff; font-family: Arial, sans-serif; }
                        h1 { color: #333333; font-size: 24px; text-transform: uppercase; }
                    </style>
                </head>
                <body>
                    <h1>Dashboard Title</h1>
                </body>
                </html>
                """;
        Document doc = Jsoup.parse(htmlWithStyle);
        int wordCount = WordCounter.countVisibleWords(doc);
        assertEquals(2, wordCount); // "Dashboard Title"
    }
}
