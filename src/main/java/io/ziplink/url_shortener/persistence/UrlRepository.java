package io.ziplink.url_shortener.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data repository for URL mappings. */
public interface UrlRepository extends JpaRepository<UrlEntity, Long> {
}
