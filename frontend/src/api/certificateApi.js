import api from './axios'

export const certificateApi = {
    getAll: () => api.get('/certificates'),
    getByTeacher: (teacherId) => api.get(`/certificates/teacher/${teacherId}`),
    create: (data) => api.post('/certificates', data),
    update: (id, data) => api.put(`/certificates/${id}`, data),
    delete: (id) => api.delete(`/certificates/${id}`),
    togglePrivacy: (id) => api.patch(`/certificates/${id}/privacy`),
    uploadFile: (id, file) => {
        const form = new FormData()
        form.append('file', file)
        return api.post(`/certificates/${id}/upload`, form, {
            headers: { 'Content-Type': 'multipart/form-data' }
        })
    },
}
