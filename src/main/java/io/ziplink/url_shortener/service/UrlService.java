package io.ziplink.url_shortener.service;

import io.ziplink.url_shortener.persistence.UrlEntity;
import io.ziplink.url_shortener.persistence.UrlRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.time.Duration;

/** Implements URL validation, persistence, short-code conversion, and Redis-backed lookup. */
@Service
public class UrlService {
    private static final String CACHE_KEY_PREFIX = "url:";
    private static final Logger logger = LoggerFactory.getLogger(UrlService.class);

    private final UrlRepository urlRepository;
    private final StringRedisTemplate redisTemplate;
    private final Duration cacheTtl;

    /**
     * Creates the URL service with database and cache dependencies.
     *
     * @param urlRepository persistent URL mapping store
     * @param redisTemplate Redis operations for URL caching
     * @param cacheTtl time-to-live for cached URL mappings
     */
    public UrlService(UrlRepository urlRepository, StringRedisTemplate redisTemplate,
                      @Value("${app.cache.url-ttl:24h}") Duration cacheTtl) {
        this.urlRepository = urlRepository;
        this.redisTemplate = redisTemplate;
        this.cacheTtl = cacheTtl;
    }

    /**
     * Creates and persists a short URL.
     *
     * @param rawUrl destination URL supplied by the client
     * @return Base62 encoding of the generated database ID
     */
    public String create(String rawUrl) {
        URI url = parseUrl(rawUrl);
        if (url.getHost() == null || !("http".equalsIgnoreCase(url.getScheme())
                || "https".equalsIgnoreCase(url.getScheme()))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "URL must be an absolute HTTP or HTTPS URL");
        }

        UrlEntity saved = urlRepository.save(new UrlEntity(url.toASCIIString()));
        return ShortCode.encode(saved.getId());
    }

    /**
     * Resolves a short code, checking Redis before querying MySQL.
     *
     * @param shortCode Base62 code supplied by the client
     * @return the destination URL
     */
    public String resolve(String shortCode) {
        String cacheKey = CACHE_KEY_PREFIX + shortCode;
        try {
            String cachedUrl = redisTemplate.opsForValue().get(cacheKey);
            if (cachedUrl != null) {
                return cachedUrl;
            }
        } catch (DataAccessException exception) {
            logger.error("Redis URL lookup failed; falling back to MySQL", exception);
        }

        long id;
        try {
            id = ShortCode.decode(shortCode);
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Short URL not found");
        }

        String longUrl = urlRepository.findById(id)
                .map(UrlEntity::getLongUrl)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Short URL not found"));

        try {
            redisTemplate.opsForValue().set(cacheKey, longUrl, cacheTtl);
        } catch (DataAccessException exception) {
            logger.error("Redis URL cache write failed", exception);
        }
        return longUrl;
    }

    /**
     * Parses a URL string and returns a client error when it is malformed.
     *
     * @param rawUrl untrusted URL string
     * @return parsed URI
     */
    private URI parseUrl(String rawUrl) {
        try {
            return URI.create(rawUrl.trim());
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid URL");
        }
    }
}
