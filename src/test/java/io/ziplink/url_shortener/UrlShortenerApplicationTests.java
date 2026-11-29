package io.ziplink.url_shortener;

import io.ziplink.url_shortener.persistence.UrlEntity;
import io.ziplink.url_shortener.persistence.UrlRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.SpringApplication;
import org.mockito.MockedStatic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:url-shortener-test;DB_CLOSE_DELAY=-1;MODE=MySQL",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class UrlShortenerApplicationTests {
    @Autowired
    private UrlRepository urlRepository;

    @Test
    void mainDelegatesToSpringBoot() {
        String[] args = {};
        try (MockedStatic<SpringApplication> springApplication = org.mockito.Mockito.mockStatic(SpringApplication.class)) {
            UrlShortenerApplication.main(args);
            springApplication.verify(() -> SpringApplication.run(UrlShortenerApplication.class, args));
        }
    }

    @Test
    void applicationStartsAndPersistsUrlMappings() {
        UrlEntity saved = urlRepository.saveAndFlush(new UrlEntity("https://example.com"));

        assertNotNull(saved.getId());
        UrlEntity loaded = urlRepository.findById(saved.getId()).orElseThrow();
        assertEquals("https://example.com", loaded.getLongUrl());
    }
}
