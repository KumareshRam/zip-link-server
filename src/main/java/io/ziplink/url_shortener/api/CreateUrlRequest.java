package io.ziplink.url_shortener.api;

import jakarta.validation.constraints.NotBlank;

/**
 * Request body for creating a short URL.
 *
 * @param longUrl absolute destination URL to shorten
 */
public record CreateUrlRequest(@NotBlank String longUrl) {
}
