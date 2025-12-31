package com.example.URL_Shortener_Service.with.Analytics.repository;

import com.example.URL_Shortener_Service.with.Analytics.model.entity.Url;
import com.example.URL_Shortener_Service.with.Analytics.model.entity.UrlAnalytics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;


@Repository
public interface UrlAnalyticsRepository extends JpaRepository<UrlAnalytics, Long> {


    List<UrlAnalytics> findByUrlOrderByClickedAtDesc(Url url);

    List<UrlAnalytics> findTop10ByUrlOrderByClickedAtDesc(Url url);

    Long countByUrl(Url url);

    List<UrlAnalytics> findByUrlAndClickedAtBetween(Url url, LocalDateTime start, LocalDateTime end);

    @Query("SELECT a.country, COUNT(a) FROM UrlAnalytics a WHERE a.url = :url GROUP BY a.country ORDER BY COUNT(a) DESC")
    List<Object[]> countClicksByCountry(@Param("url") Url url);

    @Query("SELECT a.city, COUNT(a) FROM UrlAnalytics a WHERE a.url = :url GROUP BY a.city ORDER BY COUNT(a) DESC")
    List<Object[]> countClicksByCity(@Param("url") Url url);

    @Query("SELECT a.deviceType, COUNT(a) FROM UrlAnalytics a WHERE a.url = :url GROUP BY a.deviceType ORDER BY COUNT(a) DESC")
    List<Object[]> countClicksByDevice(@Param("url") Url url);

    @Query("SELECT a.browser, COUNT(a) FROM UrlAnalytics a WHERE a.url = :url GROUP BY a.browser ORDER BY COUNT(a) DESC")
    List<Object[]> countClicksByBrowser(@Param("url") Url url);

    @Query("SELECT a.operatingSystem, COUNT(a) FROM UrlAnalytics a WHERE a.url = :url GROUP BY a.operatingSystem ORDER BY COUNT(a) DESC")
    List<Object[]> countClicksByOS(@Param("url") Url url);

    @Query("SELECT a.referrerDomain, COUNT(a) FROM UrlAnalytics a WHERE a.url = :url GROUP BY a.referrerDomain ORDER BY COUNT(a) DESC")
    List<Object[]> countClicksByReferrer(@Param("url") Url url);

    @Query("SELECT CAST(a.clickedAt AS date), COUNT(a) FROM UrlAnalytics a WHERE a.url = :url GROUP BY CAST(a.clickedAt AS date) ORDER BY CAST(a.clickedAt AS date) DESC")
    List<Object[]> countClicksByDate(@Param("url") Url url);
}

