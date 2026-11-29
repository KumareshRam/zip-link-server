package io.ziplink.url_shortener.service;

import io.ziplink.url_shortener.persistence.UrlEntity;
import io.ziplink.url_shortener.persistence.UrlRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UrlServiceTest {
    private static final Duration CACHE_TTL = Duration.ofHours(24);

    private final UrlRepository urlRepository = mock(UrlRepository.class);
    private final StringRedisTemplate redisTemplate = mock(StringRedisTemplate.class);
    private final ValueOperations<String, String> valueOperations = mock(ValueOperations.class);
    private final UrlService urlService = new UrlService(urlRepository, redisTemplate, CACHE_TTL);

    @BeforeEach
    void setUp() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
    }

    @Test
    void createPersistsUrlAndReturnsBase62Id() {
        when(urlRepository.save(any(UrlEntity.class))).thenAnswer(invocation -> {
            UrlEntity entity = invocation.getArgument(0);
            ReflectionTestUtils.setField(entity, "id", 62L);
            return entity;
        });

        assertEquals("10", urlService.create(" https://example.com/path "));
        verify(urlRepository).save(any(UrlEntity.class));
    }

    @Test
    void createAcceptsHttpUrls() {
        when(urlRepository.save(any(UrlEntity.class))).thenAnswer(invocation -> {
            UrlEntity entity = invocation.getArgument(0);
            ReflectionTestUtils.setField(entity, "id", 1L);
            return entity;
        });

        assertEquals("1", urlService.create("http://example.com"));
    }

    @Test
    void createRejectsMalformedAndUnsupportedUrls() {
        ResponseStatusException malformed = assertThrows(ResponseStatusException.class,
                () -> urlService.create("not a url"));
        ResponseStatusException unsupported = assertThrows(ResponseStatusException.class,
                () -> urlService.create("ftp://example.com/file"));
        ResponseStatusException missingHost = assertThrows(ResponseStatusException.class,
                () -> urlService.create("https:/example.com"));

        assertEquals(HttpStatus.BAD_REQUEST, malformed.getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST, unsupported.getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST, missingHost.getStatusCode());
        verify(urlRepository, never()).save(any(UrlEntity.class));
    }

    @Test
    void resolveReturnsCachedUrlWithoutQueryingDatabase() {
        when(valueOperations.get("url:7")).thenReturn("https://cached.example");

        assertEquals("https://cached.example", urlService.resolve("7"));
        verify(urlRepository, never()).findById(7L);
    }

    @Test
    void resolveLoadsMysqlOnCacheMissAndPopulatesRedis() {
        when(valueOperations.get("url:7")).thenReturn(null);
        when(urlRepository.findById(7L)).thenReturn(Optional.of(urlEntity(7L, "https://db.example")));

        assertEquals("https://db.example", urlService.resolve("7"));
        verify(valueOperations).set("url:7", "https://db.example", CACHE_TTL);
    }

    @Test
    void resolveFallsBackToMysqlWhenRedisReadAndWriteFail() {
        when(valueOperations.get("url:7")).thenThrow(new RedisConnectionFailureException("Redis is down"));
        when(urlRepository.findById(7L)).thenReturn(Optional.of(urlEntity(7L, "https://db.example")));
        doThrow(new RedisConnectionFailureException("Redis is down"))
                .when(valueOperations).set("url:7", "https://db.example", CACHE_TTL);

        assertEquals("https://db.example", urlService.resolve("7"));
    }

    @Test
    void resolveReturnsNotFoundForInvalidCodeOrMissingId() {
        when(valueOperations.get("url:!")).thenReturn(null);
        when(valueOperations.get("url:g7")).thenReturn(null);
        when(urlRepository.findById(999L)).thenReturn(Optional.empty());

        ResponseStatusException invalidCode = assertThrows(ResponseStatusException.class,
                () -> urlService.resolve("!"));
        ResponseStatusException missingId = assertThrows(ResponseStatusException.class,
                () -> urlService.resolve("g7"));

        assertEquals(HttpStatus.NOT_FOUND, invalidCode.getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND, missingId.getStatusCode());
    }

    private UrlEntity urlEntity(long id, String longUrl) {
        UrlEntity entity = new UrlEntity(longUrl);
        ReflectionTestUtils.setField(entity, "id", id);
        return entity;
    }
}
