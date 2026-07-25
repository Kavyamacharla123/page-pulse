/**
 * Page Pulse - Runtime Configuration
 * Single source of truth for API connectivity settings.
 * Keeps the fetch layer decoupled from deployment environment.
 */

const API_BASE_META = document.querySelector('meta[name="pagepulse-api-base"]');

export const AppConfig = Object.freeze({
    API_BASE_URL: API_BASE_META?.content?.trim() || '/api',
    DEFAULT_TIMEOUT_MS: 12000
});
