import api from './api';

export const eventAPI = {
  createEvent: (data) => api.post('/events', data),
  getAllEvents: (page = 0, size = 10) => api.get(`/events?page=${page}&size=${size}`),
  getUpcomingEvents: (page = 0, size = 10) => api.get(`/events/upcoming?page=${page}&size=${size}`),
  getEventById: (id) => api.get(`/events/${id}`),
  registerForEvent: (id, data) => api.post(`/events/${id}/register`, data),
  cancelRegistration: (id) => api.delete(`/events/${id}/register`),
  getMyRegistrations: (page = 0, size = 10) => api.get(`/events/my-registrations?page=${page}&size=${size}`)
};