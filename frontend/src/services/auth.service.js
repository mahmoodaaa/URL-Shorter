import apiClient from './api.service';
import { API_ENDPOINTS } from '../config/api.config';

/**
 * Authentication Service
 */
class AuthService {
  /**
   * Register new user
   */
  async register(userData) {
    const response = await apiClient.post(API_ENDPOINTS.AUTH.REGISTER, userData);
    if (response.success && response.data) {
      this.setAuthData(response.data);
    }
    return response;
  }

  /**
   * Register new admin
   */
  async registerAdmin(userData, adminSecretKey) {
    const response = await apiClient.post(API_ENDPOINTS.AUTH.REGISTER, {
      ...userData,
      adminSecretKey,
    });
    if (response.success && response.data) {
      this.setAuthData(response.data);
    }
    return response;
  }

  /**
   * Login user
   */
  async login(credentials) {
    const response = await apiClient.post(API_ENDPOINTS.AUTH.LOGIN, credentials);
    if (response.success && response.data) {
      this.setAuthData(response.data);
    }
    return response;
  }

  /**
   * Logout user
   */
  async logout() {
    try {
      await apiClient.post(API_ENDPOINTS.AUTH.LOGOUT);
    } catch (error) {
      console.error('Logout error:', error);
    } finally {
      this.clearAuthData();
    }
  }

  /**
   * Refresh access token
   */
  async refreshToken() {
    const refreshToken = localStorage.getItem('refreshToken');
    const response = await apiClient.post(API_ENDPOINTS.AUTH.REFRESH, {
      refreshToken,
    });
    if (response.success && response.data) {
      this.setAuthData(response.data);
    }
    return response;
  }

  /**
   * Set authentication data in localStorage
   */
  setAuthData(data) {
    localStorage.setItem('accessToken', data.accessToken);
    localStorage.setItem('refreshToken', data.refreshToken);
    localStorage.setItem('user', JSON.stringify(data.user));
  }

  /**
   * Clear authentication data
   */
  clearAuthData() {
    localStorage.removeItem('accessToken');
    localStorage.removeItem('refreshToken');
    localStorage.removeItem('user');
  }

  /**
   * Get current user from localStorage
   */
  getCurrentUser() {
    const userStr = localStorage.getItem('user');
    return userStr ? JSON.parse(userStr) : null;
  }

  /**
   * Check if user is authenticated
   */
  isAuthenticated() {
    return !!localStorage.getItem('accessToken');
  }

  /**
   * Check if user is admin
   */
  isAdmin() {
    const user = this.getCurrentUser();
    return user?.role === 'ADMIN';
  }
}

export default new AuthService();

