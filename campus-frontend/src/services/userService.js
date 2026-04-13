import api from './api';

export const userAPI = {
  // Get current user profile
  getProfile: () => api.get('/user/me'),
  
  // Update user profile
  updateProfile: (data) => api.put('/user/update', data),
  
  // Get all users (admin only)
  getAllUsers: () => api.get('/admin/users'),
  
  // Get user by ID (admin only)
  getUserById: (id) => api.get(`/admin/users/${id}`),
  
  // Update user status (admin only)
  updateUserStatus: (userId, active) => api.put(`/admin/users/${userId}/status`, { active }),
  
  // Delete user (admin only)
  deleteUser: (userId) => api.delete(`/admin/users/${userId}`),
  
  // Change password
  changePassword: (oldPassword, newPassword) => api.post('/user/change-password', { oldPassword, newPassword }),
  
  // Upload profile picture
  uploadProfilePicture: (file) => {
    const formData = new FormData();
    formData.append('file', file);
    return api.post('/user/upload-profile-picture', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    });
  }
};