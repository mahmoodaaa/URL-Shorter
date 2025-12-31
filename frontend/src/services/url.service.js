import apiClient from './api.service';
import { API_ENDPOINTS } from '../config/api.config';

/**
 * URL Service
 */
class UrlService {
  /**
   * Create short URL
   */
  async createShortUrl(data) {
    return await apiClient.post(API_ENDPOINTS.URLS.CREATE, data);
  }

  /**
   * Get user's URLs
   */
  async getMyUrls() {
    return await apiClient.get(API_ENDPOINTS.URLS.MY_URLS);
  }

  /**
   * Get URL by ID
   */
  async getUrlById(id) {
    return await apiClient.get(API_ENDPOINTS.URLS.BY_ID(id));
  }

  /**
   * Deactivate URL
   */
  async deactivateUrl(id) {
    return await apiClient.delete(API_ENDPOINTS.URLS.DEACTIVATE(id));
  }

  /**
   * Get URL analytics
   */
  async getUrlAnalytics(id) {
    return await apiClient.get(API_ENDPOINTS.ANALYTICS.URL_ANALYTICS(id));
  }

  /**
   * Get location statistics
   */
  async getLocationStats(id) {
    return await apiClient.get(API_ENDPOINTS.ANALYTICS.LOCATION_STATS(id));
  }

  /**
   * Get device statistics
   */
  async getDeviceStats(id) {
    return await apiClient.get(API_ENDPOINTS.ANALYTICS.DEVICE_STATS(id));
  }
}

export default new UrlService();

