package io.ziplink.url_shortener.api;

import io.ziplink.url_shortener.service.UrlService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

/** HTTP endpoints for creating short URLs and redirecting to their destinations. */
@RestController
public class UrlController {
    private final UrlService urlService;

    /**
     * Creates the controller with its URL application service.
     *
     * @param urlService service that creates and resolves URL mappings
     */
    public UrlController(UrlService urlService) {
        this.urlService = urlService;
    }

    /**
     * Creates a short code for a validated destination URL.
     *
     * @param request request containing the destination URL
     * @return a created response with the short code and URL
     */
    @PostMapping("/api/v1/urls")
    public ResponseEntity<CreateUrlResponse> create(@Valid @RequestBody CreateUrlRequest request) {
        String shortCode = urlService.create(request.longUrl());
        URI shortUrl = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/{shortCode}")
                .buildAndExpand(shortCode)
                .toUri();
        return ResponseEntity.created(shortUrl).body(new CreateUrlResponse(shortCode, shortUrl.toString()));
    }

    /**
     * Redirects a short code to its destination URL.
     *
     * @param shortCode Base62 code identifying a stored URL
     * @return a temporary redirect response
     */
    @GetMapping("/{shortCode}")
    public ResponseEntity<Void> redirect(@PathVariable String shortCode) {
        URI destination = URI.create(urlService.resolve(shortCode));
        return ResponseEntity.status(HttpStatus.FOUND)
                .header(HttpHeaders.LOCATION, destination.toASCIIString())
                .build();
    }
}
