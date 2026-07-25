/**
 * Page Pulse - Main Application Entry Point
 */

import { UrlValidator } from './validator.js';
import { PagePulseAPI } from './api.js';
import { PagePulseUI } from './ui.js';

let lastAnalysisData = null;
let lastSubmittedUrl = '';

function initApp() {
    PagePulseUI.init();

    const form = document.getElementById('analyze-form');
    form?.addEventListener('submit', handleFormSubmit);

    document.getElementById('copy-btn')?.addEventListener('click', handleCopyReport);
    document.getElementById('retry-btn')?.addEventListener('click', handleRetry);

    PagePulseUI.elements.urlInput?.addEventListener('input', () => {
        PagePulseUI.clearValidationError();
    });
}

function handleFormSubmit(event) {
    event.preventDefault();

    const urlInput = PagePulseUI.elements.urlInput;
    const rawUrl = urlInput?.value ?? '';
    const validation = UrlValidator.validateUrl(rawUrl);

    if (!validation.isValid) {
        PagePulseUI.showValidationError(validation.message);
        return;
    }

    if (urlInput && urlInput.value !== validation.sanitizedUrl) {
        urlInput.value = validation.sanitizedUrl;
    }

    executeAnalysis(validation.sanitizedUrl);
}

async function executeAnalysis(targetUrl) {
    lastSubmittedUrl = targetUrl;
    PagePulseUI.showLoading();

    try {
        const responseData = await PagePulseAPI.analyzeUrl(targetUrl);
        lastAnalysisData = {
            ...responseData,
            targetUrl: responseData.targetUrl || targetUrl
        };

        PagePulseUI.displayResults(lastAnalysisData, targetUrl);
    } catch (error) {
        lastAnalysisData = null;
        PagePulseUI.displayError(error.message || 'Failed to complete page analysis.');
    }
}

async function handleCopyReport() {
    if (!lastAnalysisData) {
        return;
    }

    const success = await PagePulseUI.copyResultsToClipboard(lastAnalysisData);
    PagePulseUI.showCopyFeedback(success);
}

function handleRetry() {
    if (lastSubmittedUrl) {
        executeAnalysis(lastSubmittedUrl);
        return;
    }

    PagePulseUI.elements.urlInput?.focus();
}

if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', initApp);
} else {
    initApp();
}
