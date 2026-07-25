/**
 * Page Pulse - Client-Side URL Validation
 */

export const UrlValidator = {
    sanitizeUrl(url) {
        return url ? url.trim() : '';
    },

    validateUrl(rawUrl) {
        const sanitizedUrl = this.sanitizeUrl(rawUrl);

        if (!sanitizedUrl) {
            return {
                isValid: false,
                message: 'URL cannot be empty or blank.',
                sanitizedUrl: ''
            };
        }

        if (/\s/.test(sanitizedUrl)) {
            return {
                isValid: false,
                message: 'URL cannot contain spaces or whitespace characters.',
                sanitizedUrl
            };
        }

        const lowerUrl = sanitizedUrl.toLowerCase();
        if (!lowerUrl.startsWith('http://') && !lowerUrl.startsWith('https://')) {
            return {
                isValid: false,
                message: 'URL must begin with http:// or https:// protocol scheme.',
                sanitizedUrl
            };
        }

        try {
            const parsedUrl = new URL(sanitizedUrl);

            if (!parsedUrl.hostname || parsedUrl.hostname.trim() === '') {
                return {
                    isValid: false,
                    message: 'URL must contain a valid domain host name.',
                    sanitizedUrl
                };
            }

            return {
                isValid: true,
                message: '',
                sanitizedUrl
            };
        } catch {
            return {
                isValid: false,
                message: 'Malformed URL structure. Please enter a valid web address.',
                sanitizedUrl
            };
        }
    },

    isValidUrl(url) {
        return this.validateUrl(url).isValid;
    }
};
