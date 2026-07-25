/**
 * Page Pulse - API Service Layer
 */

const API_BASE_URL = '/api';
const DEFAULT_TIMEOUT_MS = 12000;

class ApiError extends Error {
    constructor(message, status = 0, details = null) {
        super(message);
        this.name = 'ApiError';
        this.status = status;
        this.details = details;
    }
}

export const PagePulseAPI = {
    async analyzeUrl(targetUrl, timeoutMs = DEFAULT_TIMEOUT_MS) {
        const endpoint = `${API_BASE_URL}/analyze`;
        const controller = new AbortController();
        const timeoutId = setTimeout(() => controller.abort(), timeoutMs);

        try {
            const response = await fetch(endpoint, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'Accept': 'application/json'
                },
                body: JSON.stringify({ url: targetUrl }),
                signal: controller.signal
            });

            clearTimeout(timeoutId);

            let responseData;
            const contentType = response.headers.get('content-type');
            if (contentType && contentType.includes('application/json')) {
                responseData = await response.json();
            } else {
                responseData = { message: await response.text() };
            }

            if (!response.ok) {
                throw new ApiError(
                    responseData.message || `Request failed with status code ${response.status}`,
                    response.status,
                    responseData
                );
            }

            return responseData;
        } catch (error) {
            clearTimeout(timeoutId);

            if (error instanceof ApiError) {
                throw error;
            }

            if (error.name === 'AbortError') {
                throw new ApiError('Request timeout: Target server took too long to respond.', 504);
            }

            throw new ApiError(
                'Network connection failed. Please check your internet connection or server availability.',
                0
            );
        }
    }
};
