import api from './api';

export const adminAPI = {
  // Dashboard Stats
  getStats: () => api.get('/admin/stats'),
  
  // User Management
  getAllUsers: () => api.get('/admin/users'),
  getUserById: (id) => api.get(`/admin/users/${id}`),
  toggleUserStatus: (userId, active) => api.put(`/admin/users/${userId}/status`, { active }),
  
  // Note Management
  getAllNotes: () => api.get('/admin/notes'),
  approveNote: (noteId) => api.put(`/admin/notes/${noteId}/approve`),
  deleteNote: (noteId) => api.delete(`/admin/notes/${noteId}`),
  
  // Complaint Management
  getAllComplaints: () => api.get('/admin/complaints'),
  resolveComplaint: (complaintId) => api.put(`/admin/complaints/${complaintId}/resolve`),
  
  // Event Management
  getAllEvents: () => api.get('/admin/events'),
  deleteEvent: (eventId) => api.delete(`/admin/events/${eventId}`),
};