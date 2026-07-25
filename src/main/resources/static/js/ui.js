/**
 * Page Pulse - UI Render & Interaction Library
 */

const PLACEHOLDER = '--';

export const PagePulseUI = {
    elements: {},

    init() {
        this.elements = {
            analyzeForm: document.getElementById('analyze-form'),
            urlInput: document.getElementById('url-input'),
            inputWrapper: document.getElementById('input-wrapper'),
            urlError: document.getElementById('url-error'),
            analyzeBtn: document.getElementById('analyze-btn'),
            loadingSpinner: document.getElementById('loading-spinner'),
            errorCard: document.getElementById('error-card'),
            errorMessage: document.getElementById('error-message'),
            retryBtn: document.getElementById('retry-btn'),
            resultsCard: document.getElementById('results-card'),
            resultTargetUrlText: document.getElementById('result-target-url-text'),
            metricStatusValue: document.getElementById('metric-status-value'),
            metricStatusBox: document.getElementById('metric-status-box'),
            metricTimeValue: document.getElementById('metric-time-value'),
            metricH1Value: document.getElementById('metric-h1-value'),
            metricAltValue: document.getElementById('metric-alt-value'),
            metricWordsValue: document.getElementById('metric-words-value'),
            detailTitle: document.getElementById('detail-title'),
            detailDescription: document.getElementById('detail-description'),
            copyBtn: document.getElementById('copy-btn'),
            copyBtnText: document.getElementById('copy-btn-text')
        };
    },

    ensureInit() {
        if (!this.elements.analyzeForm) {
            this.init();
        }
    },

    showLoading() {
        this.ensureInit();
        this.clearValidationError();
        this.clearPreviousResults();

        this.elements.loadingSpinner.classList.remove('hidden');
        this.setFormBusy(true);
    },

    hideLoading() {
        this.ensureInit();
        this.elements.loadingSpinner.classList.add('hidden');
        this.setFormBusy(false);
    },

    setFormBusy(isBusy) {
        const { analyzeForm, analyzeBtn } = this.elements;
        if (analyzeForm) {
            analyzeForm.setAttribute('aria-busy', String(isBusy));
        }
        if (analyzeBtn) {
            analyzeBtn.disabled = isBusy;
            analyzeBtn.classList.toggle('disabled', isBusy);
            analyzeBtn.setAttribute('aria-busy', String(isBusy));
        }
    },

    showValidationError(message) {
        this.ensureInit();
        this.hideLoading();
        this.clearPreviousResults();

        const { urlInput, urlError, inputWrapper } = this.elements;
        if (urlInput) {
            urlInput.setAttribute('aria-invalid', 'true');
            urlInput.focus();
        }
        if (inputWrapper) {
            inputWrapper.classList.add('is-invalid');
        }
        if (urlError) {
            urlError.textContent = message;
            urlError.classList.remove('hidden');
        }
    },

    clearValidationError() {
        this.ensureInit();
        const { urlInput, urlError, inputWrapper } = this.elements;
        if (urlInput) {
            urlInput.removeAttribute('aria-invalid');
        }
        if (inputWrapper) {
            inputWrapper.classList.remove('is-invalid');
        }
        if (urlError) {
            urlError.textContent = '';
            urlError.classList.add('hidden');
        }
    },

    displayResults(data, fallbackUrl = '') {
        this.ensureInit();
        this.hideLoading();
        this.clearValidationError();

        if (this.elements.errorCard) {
            this.elements.errorCard.classList.add('hidden');
        }

        const targetUrl = data.targetUrl || fallbackUrl || this.elements.urlInput?.value || 'N/A';

        if (this.elements.resultTargetUrlText) {
            this.elements.resultTargetUrlText.textContent = targetUrl;
        }

        if (this.elements.metricStatusValue) {
            const status = data.status ?? 200;
            this.elements.metricStatusValue.textContent = String(status);
            this.applyStatusStyle(status);
        }

        if (this.elements.metricTimeValue) {
            this.elements.metricTimeValue.textContent = `${data.responseTime ?? 0} ms`;
        }

        if (this.elements.metricH1Value) {
            this.elements.metricH1Value.textContent = String(data.h1Count ?? 0);
        }

        if (this.elements.metricAltValue) {
            this.elements.metricAltValue.textContent = String(data.imagesWithoutAlt ?? 0);
        }

        if (this.elements.metricWordsValue) {
            const wordCount = data.wordCount ?? 0;
            this.elements.metricWordsValue.textContent = Number(wordCount).toLocaleString();
        }

        if (this.elements.detailTitle) {
            this.elements.detailTitle.textContent = data.title || '(No page title tag found)';
        }

        if (this.elements.detailDescription) {
            this.elements.detailDescription.textContent = data.metaDescription || '(No meta description tag found)';
        }

        this.elements.resultsCard.classList.remove('hidden');
        this.elements.resultsCard.focus({ preventScroll: true });
    },

    applyStatusStyle(status) {
        const { metricStatusValue, metricStatusBox } = this.elements;
        const statusClasses = ['is-success', 'is-warning', 'is-error'];

        metricStatusValue?.classList.remove(...statusClasses);
        metricStatusBox?.classList.remove(...statusClasses);

        if (status >= 200 && status < 300) {
            metricStatusValue?.classList.add('is-success');
            metricStatusBox?.classList.add('is-success');
        } else if (status >= 400 && status < 500) {
            metricStatusValue?.classList.add('is-warning');
            metricStatusBox?.classList.add('is-warning');
        } else if (status >= 500 || status === 0) {
            metricStatusValue?.classList.add('is-error');
            metricStatusBox?.classList.add('is-error');
        }
    },

    displayError(message, focusTarget = 'error') {
        this.ensureInit();
        this.hideLoading();

        if (this.elements.resultsCard) {
            this.elements.resultsCard.classList.add('hidden');
        }

        if (this.elements.errorMessage) {
            this.elements.errorMessage.textContent = message || 'An unexpected error occurred during page analysis.';
        }

        this.elements.errorCard.classList.remove('hidden');

        if (focusTarget === 'input') {
            this.elements.urlInput?.focus();
        } else {
            this.elements.errorCard.focus({ preventScroll: true });
        }
    },

    clearPreviousResults() {
        this.ensureInit();

        if (this.elements.errorCard) {
            this.elements.errorCard.classList.add('hidden');
        }
        if (this.elements.resultsCard) {
            this.elements.resultsCard.classList.add('hidden');
        }

        if (this.elements.resultTargetUrlText) {
            this.elements.resultTargetUrlText.textContent = PLACEHOLDER;
        }
        if (this.elements.metricStatusValue) {
            this.elements.metricStatusValue.textContent = PLACEHOLDER;
            this.elements.metricStatusValue.classList.remove('is-success', 'is-warning', 'is-error');
        }
        if (this.elements.metricStatusBox) {
            this.elements.metricStatusBox.classList.remove('is-success', 'is-warning', 'is-error');
        }
        if (this.elements.metricTimeValue) {
            this.elements.metricTimeValue.textContent = `${PLACEHOLDER} ms`;
        }
        if (this.elements.metricH1Value) {
            this.elements.metricH1Value.textContent = PLACEHOLDER;
        }
        if (this.elements.metricAltValue) {
            this.elements.metricAltValue.textContent = PLACEHOLDER;
        }
        if (this.elements.metricWordsValue) {
            this.elements.metricWordsValue.textContent = PLACEHOLDER;
        }
        if (this.elements.detailTitle) {
            this.elements.detailTitle.textContent = PLACEHOLDER;
        }
        if (this.elements.detailDescription) {
            this.elements.detailDescription.textContent = PLACEHOLDER;
        }
    },

    async copyResultsToClipboard(data) {
        if (!data) {
            return false;
        }

        const textSummary = [
            'Page Pulse Analysis Report',
            `URL: ${data.targetUrl || 'N/A'}`,
            `Status: ${data.status ?? 'N/A'}`,
            `Response Time: ${data.responseTime ?? 0} ms`,
            `Title: ${data.title || 'N/A'}`,
            `Meta Description: ${data.metaDescription || 'N/A'}`,
            `H1 Headings: ${data.h1Count ?? 0}`,
            `Missing Alt Images: ${data.imagesWithoutAlt ?? 0}`,
            `Visible Word Count: ${data.wordCount ?? 0}`
        ].join('\n');

        try {
            if (navigator.clipboard?.writeText) {
                await navigator.clipboard.writeText(textSummary);
                return true;
            }

            return this.fallbackCopy(textSummary);
        } catch (error) {
            console.error('Clipboard copy failed:', error);
            return this.fallbackCopy(textSummary);
        }
    },

    fallbackCopy(text) {
        const textarea = document.createElement('textarea');
        textarea.value = text;
        textarea.setAttribute('readonly', '');
        textarea.style.position = 'fixed';
        textarea.style.left = '-9999px';
        document.body.appendChild(textarea);
        textarea.select();

        try {
            return document.execCommand('copy');
        } catch {
            return false;
        } finally {
            document.body.removeChild(textarea);
        }
    },

    showCopyFeedback(success) {
        this.ensureInit();
        const { copyBtnText } = this.elements;
        if (!copyBtnText) {
            return;
        }

        if (this._copyFeedbackTimer) {
            clearTimeout(this._copyFeedbackTimer);
        }

        const originalText = 'Copy Report';
        copyBtnText.textContent = success ? 'Copied!' : 'Copy failed';
        copyBtnText.classList.toggle('copy-feedback', success);

        this._copyFeedbackTimer = setTimeout(() => {
            copyBtnText.textContent = originalText;
            copyBtnText.classList.remove('copy-feedback');
            this._copyFeedbackTimer = null;
        }, 2000);
    }
};
