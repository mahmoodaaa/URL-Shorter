import apiClient from './api.service';
import { API_ENDPOINTS } from '../config/api.config';

/**
 * User Service
 */
class UserService {
  /**
   * Get current user profile
   */
  async getProfile() {
    return await apiClient.get(API_ENDPOINTS.USERS.PROFILE);
  }

  /**
   * Update user profile
   */
  async updateProfile(data) {
    return await apiClient.put(API_ENDPOINTS.USERS.UPDATE_PROFILE, data);
  }

  /**
   * Change password
   */
  async changePassword(data) {
    return await apiClient.put(API_ENDPOINTS.USERS.CHANGE_PASSWORD, data);
  }

  /**
   * Delete account
   */
  async deleteAccount() {
    return await apiClient.delete(API_ENDPOINTS.USERS.DELETE_ACCOUNT);
  }

  /**
   * Get all users (Admin only)
   */
  async getAllUsers() {
    return await apiClient.get(API_ENDPOINTS.USERS.ALL_USERS);
  }

  /**
   * Get user by ID (Admin only)
   */
  async getUserById(id) {
    return await apiClient.get(API_ENDPOINTS.USERS.USER_BY_ID(id));
  }

  /**
   * Toggle user status (Admin only)
   */
  async toggleUserStatus(id, isActive) {
    return await apiClient.patch(
      `${API_ENDPOINTS.USERS.TOGGLE_STATUS(id)}?isActive=${isActive}`
    );
  }
}

export default new UserService();

