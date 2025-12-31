package com.example.URL_Shortener_Service.with.Analytics.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Url Entity - represents a shortened URL
 * Stores the original long URL and its shortened code
 */
@Entity
@Table(name = "urls", indexes = {
        @Index(name = "idx_short_code", columnList = "shortCode"),
        @Index(name = "idx_user_id", columnList = "user_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Url {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 2048)
    private String originalUrl;

    @Column(nullable = false, unique = true, length = 20)
    private String shortCode;

    @Column(length = 100)
    private String customAlias; // Optional custom name chosen by user

    @Column(length = 500)
    private String title; // Optional title/description

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @ToString.Exclude
    private User user;

    @Column(nullable = false)
    private Long clickCount = 0L;

    @Column(nullable = false)
    private Boolean isActive = true;

    private LocalDateTime expiresAt; // Optional expiration date

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // One URL can have many analytics records
    @OneToMany(mappedBy = "url", cascade = CascadeType.ALL, orphanRemoval = true)
    @ToString.Exclude
    private List<UrlAnalytics> analytics = new ArrayList<>();

    /**
     * Check if URL is expired
     */
    public boolean isExpired() {
        return expiresAt != null && LocalDateTime.now().isAfter(expiresAt);
    }

    /**
     * Increment click count
     */
    public void incrementClickCount() {
        this.clickCount++;
    }
}

