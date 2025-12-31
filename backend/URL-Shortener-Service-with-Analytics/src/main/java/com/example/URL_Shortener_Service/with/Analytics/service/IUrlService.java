package com.example.URL_Shortener_Service.with.Analytics.service;

import com.example.URL_Shortener_Service.with.Analytics.model.dto.request.CreateUrlRequest;
import com.example.URL_Shortener_Service.with.Analytics.model.dto.response.UrlResponse;
import com.example.URL_Shortener_Service.with.Analytics.model.entity.Url;
import com.example.URL_Shortener_Service.with.Analytics.model.entity.User;

import java.util.List;


public interface IUrlService {

    UrlResponse createShortUrl(CreateUrlRequest request, User user);

    Url getUrlByShortCode(String shortCode);

    List<UrlResponse> getUserUrls(User user);

    UrlResponse getUrlById(Long urlId, User user);

    void deleteUrl(Long urlId, User user);

    void incrementClickCount(Url url);
}

