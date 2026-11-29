package io.ziplink.url_shortener.api;

/**
 * Response body containing a newly created short code and its URL.
 *
 * @param shortCode Base62 code for the stored URL
 * @param shortUrl absolute short URL clients can use
 */
public record CreateUrlResponse(String shortCode, String shortUrl) {
}
