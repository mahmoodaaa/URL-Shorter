package com.example.URL_Shortener_Service.with.Analytics.repository;

import com.example.URL_Shortener_Service.with.Analytics.model.entity.Url;
import com.example.URL_Shortener_Service.with.Analytics.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface UrlRepository extends JpaRepository<Url, Long> {

    Optional<Url> findByShortCode(String shortCode);

    Optional<Url> findByCustomAlias(String customAlias);

    Boolean existsByShortCode(String shortCode);

    Boolean existsByCustomAlias(String customAlias);

    List<Url> findByUserOrderByCreatedAtDesc(User user);

    List<Url> findByUserAndIsActiveOrderByCreatedAtDesc(User user, Boolean isActive);
}

