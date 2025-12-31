/**
 * API Configuration
 * 
 * Environment variables are loaded from .env file
 * - VITE_API_BASE_URL: Backend API base URL
 * - VITE_ADMIN_SECRET_KEY: Admin registration secret key
 * - VITE_SHORT_URL_BASE: Short URL base for display
 */
export const API_CONFIG = {
  BASE_URL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api',
  SHORT_URL_BASE: import.meta.env.VITE_SHORT_URL_BASE || 'http://localhost:8080',
  TIMEOUT: 30000,
  HEADERS: {
    'Content-Type': 'application/json',
  },
};

export const ADMIN_SECRET_KEY = import.meta.env.VITE_ADMIN_SECRET_KEY || '0000';

export const APP_ENV = import.meta.env.VITE_APP_ENV || 'development';

/**
 * API Endpoints
 */
export const API_ENDPOINTS = {
  // Authentication
  AUTH: {
    REGISTER: '/auth/register',
    LOGIN: '/auth/login',
    REFRESH: '/auth/refresh',
    LOGOUT: '/auth/logout',
  },
  
  // Users
  USERS: {
    PROFILE: '/users/me',
    UPDATE_PROFILE: '/users/me',
    CHANGE_PASSWORD: '/users/me/password',
    DELETE_ACCOUNT: '/users/me',
    ALL_USERS: '/users',
    USER_BY_ID: (id) => `/users/${id}`,
    TOGGLE_STATUS: (id) => `/users/${id}/status`,
  },
  
  // URLs
  URLS: {
    CREATE: '/urls',
    MY_URLS: '/urls',
    BY_ID: (id) => `/urls/${id}`,
    DEACTIVATE: (id) => `/urls/${id}`,
  },
  
  // Analytics
  ANALYTICS: {
    URL_ANALYTICS: (id) => `/analytics/urls/${id}`,
    LOCATION_STATS: (id) => `/analytics/urls/${id}/location-stats`,
    DEVICE_STATS: (id) => `/analytics/urls/${id}/device-stats`,
  },
};

