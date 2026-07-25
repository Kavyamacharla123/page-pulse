package com.digitalheroes.pagepulse.util;

import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;

/**
 * Utility for accurately counting visible words in a parsed HTML document,
 * excluding scripts, styles, metadata, and HTML tags.
 */
public class WordCounter {

    private WordCounter() {
        // Private constructor to prevent instantiation of utility class
    }

    /**
     * Extracts visible text from the document body and calculates the total word count.
     *
     * @param document Parsed Jsoup Document
     * @return Total visible word count
     */
    public static int countVisibleWords(Document document) {
        if (document == null) {
            return 0;
        }

        // Clone document to avoid mutating original DOM
        Document cloneDoc = document.clone();

        // Remove script, style, noscript, svg, and nav elements to isolate main content
        cloneDoc.select("script, style, noscript, svg, iframe, option").remove();

        Element body = cloneDoc.body();
        if (body == null) {
            return 0;
        }

        // Extract visible text stripped of all HTML tags and unrendered content
        String visibleText = body.text();
        if (visibleText.trim().isEmpty()) {
            return 0;
        }

        // Split by whitespace characters (spaces, tabs, newlines)
        String[] words = visibleText.trim().split("\\s+");

        int count = 0;
        for (String word : words) {
            // Strip punctuation surrounding words and check if meaningful word characters remain
            String cleanWord = word.replaceAll("^[^\\p{L}\\p{N}]+|[^\\p{L}\\p{N}]+$", "");
            if (!cleanWord.isEmpty()) {
                count++;
            }
        }

        return count;
    }
}
