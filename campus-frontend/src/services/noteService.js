import api from './api';

export const noteAPI = {
  uploadNote: (formData) => {
    // Don't set Content-Type header - let browser set it with boundary
    return api.post('/notes/upload', formData, {
      headers: { 
        'Content-Type': 'multipart/form-data'
      },
      timeout: 60000  // Longer timeout for file upload
    });
  },
  
  getAllNotes: (page = 0, size = 10, sortBy = 'createdAt') => {
    return api.get(`/notes?page=${page}&size=${size}&sortBy=${sortBy}`);
  },
  
  getNoteById: (id) => {
    return api.get(`/notes/${id}`);
  },
  
  downloadNote: (id) => {
    return api.post(`/notes/${id}/download`);
  },
  
  rateNote: (id, rating, review) => {
    return api.post(`/notes/${id}/rate`, { rating, review });
  },
  
  searchNotes: (query, page = 0, size = 10) => {
    return api.get(`/notes/search?q=${query}&page=${page}&size=${size}`);
  },
  
  getNotesByDepartment: (department, page = 0, size = 10) => {
    return api.get(`/notes/department/${department}?page=${page}&size=${size}`);
  }
};