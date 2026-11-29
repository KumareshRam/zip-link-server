package io.ziplink.url_shortener.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

/** JPA entity for a stored long URL and its database-generated identifier. */
@Entity
@Table(name = "urls")
public class UrlEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Lob
    @Column(name = "long_url", nullable = false, columnDefinition = "TEXT")
    private String longUrl;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected UrlEntity() {
    }

    /**
     * Creates a URL row before its database ID and timestamps are generated.
     *
     * @param longUrl destination URL
     */
    public UrlEntity(String longUrl) {
        this.longUrl = longUrl;
    }

    /** @return database-generated primary key */
    public Long getId() {
        return id;
    }

    /** @return stored destination URL */
    public String getLongUrl() {
        return longUrl;
    }
}
