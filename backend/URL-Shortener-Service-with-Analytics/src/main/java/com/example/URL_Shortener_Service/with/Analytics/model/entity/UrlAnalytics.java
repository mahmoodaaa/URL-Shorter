package com.example.URL_Shortener_Service.with.Analytics.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * UrlAnalytics Entity - tracks each click on a shortened URL
 * Stores detailed information about who clicked, when, and from where
 */
@Entity
@Table(name = "url_analytics", indexes = {
        @Index(name = "idx_url_id", columnList = "url_id"),
        @Index(name = "idx_clicked_at", columnList = "clickedAt")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UrlAnalytics {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "url_id", nullable = false)
    @ToString.Exclude
    private Url url;

    // IP and Location Information
    @Column(nullable = false, length = 45)
    private String ipAddress;

    @Column(length = 100)
    private String country;

    @Column(length = 100)
    private String city;

    @Column(length = 50)
    private String region;

    private Double latitude;

    private Double longitude;

    // Device and Browser Information
    @Column(length = 200)
    private String userAgent;

    @Column(length = 50)
    private String deviceType;

    @Column(length = 100)
    private String browser;

    @Column(length = 100)
    private String operatingSystem;

    // Referrer Information
    @Column(length = 500)
    private String referrer; // Where the user came from (e.g., Google, Facebook, Direct)

    @Column(length = 100)
    private String referrerDomain;

    // Timestamp
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime clickedAt;
}

