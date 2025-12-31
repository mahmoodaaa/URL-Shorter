package com.example.URL_Shortener_Service.with.Analytics.service;

import com.example.URL_Shortener_Service.with.Analytics.model.dto.response.UrlAnalyticsSummaryResponse;
import com.example.URL_Shortener_Service.with.Analytics.model.entity.Url;
import com.example.URL_Shortener_Service.with.Analytics.model.entity.User;
import jakarta.servlet.http.HttpServletRequest;


public interface IUrlAnalyticsService {

    void trackClick(Url url, HttpServletRequest request);

    UrlAnalyticsSummaryResponse getAnalyticsSummary(Long urlId, User user);
}

