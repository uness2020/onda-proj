import axios from 'axios';

// Create axios instance with default config
const api = axios.create({
  baseURL: 'http://localhost:8081',
  timeout: 10000,
});

// Add request interceptor to include auth token
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// Add response interceptor to handle auth errors
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token');
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

const apiService = {
  // Equipment endpoints
  equipment: {
    getAll: (params) => api.get('/api/equipment', { params }),
    getById: (id) => api.get(`/api/equipment/${id}`),
    getByAssetTag: (assetTag) => api.get(`/api/equipment/asset-tag/${assetTag}`),
    getByStatus: (status) => api.get(`/api/equipment/status/${status}`),
    getByCategory: (categoryId) => api.get(`/api/equipment/category/${categoryId}`),
    search: (params) => api.get('/api/equipment/search', { params }),
    create: (data) => api.post('/api/equipment', data),
    update: (id, data) => api.put(`/api/equipment/${id}`, data),
    assign: (id, userId) => api.post(`/api/equipment/${id}/assign/${userId}`),
    unassign: (id) => api.post(`/api/equipment/${id}/unassign`),
    delete: (id) => api.delete(`/api/equipment/${id}`),
    getStats: () => api.get('/api/equipment/stats'),
    getWarrantyExpiring: (days) => api.get(`/api/equipment/warranty/expiring?days=${days}`),
    getExpiredWarranty: () => api.get('/equipment/warranty/expired')
  },

  // Categories endpoints
  categories: {
    getAll: () => api.get('/api/categories'),
    getById: (id) => api.get(`/api/categories/${id}`),
    search: (q) => api.get(`/api/categories/search?q=${q}`),
    create: (data) => api.post('/api/categories', data),
    update: (id, data) => api.put(`/api/categories/${id}`, data),
    delete: (id) => api.delete(`/api/categories/${id}`)
  },

  // Forums endpoints
  forums: {
    getAll: () => api.get('/api/forums'),
    getById: (id) => api.get(`/api/forums/${id}`),
    create: (data) => api.post('/api/forums', data),
    postReply: (id, data) => api.post(`/api/forums/${id}/messages`, data),
  },

  // Users endpoints
  users: {
    getAll: (params) => api.get('/api/users', { params }),
    getById: (id) => api.get(`/api/users/${id}`),
    getByRole: (role) => api.get(`/api/users/role/${role}`),
    search: (params) => api.get('/api/users/search', { params }),
    create: (data) => api.post('/api/users', data),
    update: (id, data) => api.put(`/api/users/${id}`, data),
    delete: (id) => api.delete(`/api/users/${id}`),
    changePassword: (id, data) => api.put(`/api/users/${id}/password`, data)
  },

  // Dashboard endpoints
  dashboard: {
    getStats: () => api.get('/api/dashboard/stats'),
    getAlerts: () => api.get('/api/dashboard/alerts'),
    getWarrantyAlerts: () => api.get('/api/dashboard/warranty-alerts'),
    getExpiredWarranty: () => api.get('/api/dashboard/expired-warranty'),
    getTrends: () => api.get('/api/dashboard/trends'),
    getEquipmentByCategory: () => api.get('/api/dashboard/equipment-by-category')
  },

  // Stock movements endpoints
  stock: {
    getAll: (params) => api.get('/api/stock', { params }),
    getById: (id) => api.get(`/api/stock/${id}`),
    getByEquipment: (equipmentId) => api.get(`/api/stock/equipment/${equipmentId}`),
    getByType: (type) => api.get(`/api/stock/type/${type}`),
    search: (params) => api.get('/api/stock/search', { params }),
    recordEntry: (data) => api.post('/api/stock/entry', data),
    recordExit: (data) => api.post('/api/stock/exit', data),
    recordTransfer: (data) => api.post('/api/stock/transfer', data),
    recordAssignment: (data) => api.post('/api/stock/assignment', data),
    recordReturn: (data) => api.post('/api/stock/return', data),
    delete: (id) => api.delete(`/api/stock/${id}`)
  },

  // Notifications endpoints
  notifications: {
    getAll: (params) => api.get('/api/notifications', { params }),
    getUnread: () => api.get('/api/notifications/unread'),
    getUnreadCount: () => api.get('/api/notifications/unread-count'),
    markAsRead: (id) => api.put(`/api/notifications/${id}/read`),
    markAllAsRead: () => api.put('/api/notifications/mark-all-read'),
    delete: (id) => api.delete(`/api/notifications/${id}`),
    getNotifications: (page = 0, size = 10) => api.get(`/api/notifications?page=${page}&size=${size}`),
    markNotificationAsRead: (id) => api.put(`/api/notifications/${id}/read`),
    markAllNotificationsAsRead: () => api.put('/api/notifications/mark-all-read'),
    getUnreadNotificationCount: () => api.get('/api/notifications/unread-count'),
  },

  // File Upload and Attachments
  files: {
    uploadFile: (formData, onUploadProgress) => {
      return api.post('/files/upload', formData, {
        headers: {
          'Content-Type': 'multipart/form-data',
        },
        onUploadProgress,
      });
    },
    downloadFile: (id) => {
      return api.get(`/files/${id}`, {
        responseType: 'blob',
      });
    },
    getAttachmentsByEntity: (entityType, entityId, page = 0, size = 10) => {
      return api.get(`/files/entity/${entityType}/${entityId}?page=${page}&size=${size}`);
    },
    getAllAttachments: (page = 0, size = 10) => {
      return api.get(`/files?page=${page}&size=${size}`);
    },
    deleteAttachment: (id) => api.delete(`/files/${id}`),
    getAttachmentInfo: (id) => api.get(`/files/info/${id}`),
  },

  // Attachments endpoints (alias for files with equipment-specific methods)
  attachments: {
    upload: (formData) => {
      return api.post('/api/files/upload', formData, {
        headers: {
          'Content-Type': 'multipart/form-data',
        },
      });
    },
    getByEquipment: (equipmentId) => api.get(`/api/files/entity/EQUIPMENT/${equipmentId}`),
    delete: (id) => api.delete(`/api/files/${id}`),
    download: (id) => api.get(`/api/files/${id}`, { responseType: 'blob' }),
  },

  // Equipment History
  equipmentHistory: {
    getEquipmentHistory: (equipmentId, page = 0, size = 10) => {
      return api.get(`/equipment-history/equipment/${equipmentId}?page=${page}&size=${size}`);
    },
    getAllHistory: (page = 0, size = 10) => {
      return api.get(`/equipment-history?page=${page}&size=${size}`);
    },
    getHistoryByUser: (username, page = 0, size = 10) => {
      return api.get(`/equipment-history/user/${username}?page=${page}&size=${size}`);
    },
    getHistoryByAction: (action, page = 0, size = 10) => {
      return api.get(`/equipment-history/action/${action}?page=${page}&size=${size}`);
    },
    getRecentEquipmentHistory: (equipmentId, limit = 5) => {
      return api.get(`/equipment-history/equipment/${equipmentId}/recent?limit=${limit}`);
    },
    getRecentSystemHistory: (limit = 10) => {
      return api.get(`/equipment-history/recent?limit=${limit}`);
    },
  },
};

export const login = (credentials) => {
  return api.post('/auth/login', credentials);
};

export const signup = (userData) => {
  return api.post('/auth/signup', userData);
};

export default apiService;
