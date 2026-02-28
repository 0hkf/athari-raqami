import api from './axios'

export const evaluationApi = {
    add: (data) => api.post('/evaluations', data),
    update: (id, data) => api.put(`/evaluations/${id}`, data),
    getByCertificate: (certId) => api.get(`/evaluations/certificate/${certId}`),
}

export const notificationApi = {
    getAll: () => api.get('/notifications'),
    getUnread: () => api.get('/notifications/unread-count'),
    markRead: (id) => api.patch(`/notifications/${id}/read`),
    markAllRead: () => api.patch('/notifications/read-all'),
}

export const searchApi = {
    teachers: (q) => api.get(`/search/teachers?q=${q}`),
    schools: (q) => api.get(`/search/schools?q=${q}`),
    schoolTeachers: (name) => api.get(`/search/schools/${encodeURIComponent(name)}/teachers`),
}
