package com.ahmadanka.bookmark_service.model;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "bookmarks",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "url"}))
public class Bookmark {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private String userId;

    @Column(nullable = false, length = 2000)
    private String url;

    private Instant createdAt = Instant.now();

    protected Bookmark() {}   // JPA creates objects through this when it loads rows

    public Bookmark(String userId, String url) {
        this.userId = userId;
        this.url = url;
    }

    public Long getId() { return id; }
    public String getUserId() { return userId; }
    public String getUrl() { return url; }
    public Instant getCreatedAt() { return createdAt; }
}
