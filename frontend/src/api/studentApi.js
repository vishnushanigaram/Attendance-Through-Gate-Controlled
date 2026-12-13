import axiosClient from './axiosClient';

export const studentApi = {
  list: (params) => axiosClient.get('/students', { params }).then((r) => r.data),
  getById: (id) => axiosClient.get(`/students/${id}`).then((r) => r.data),
  create: (payload) => axiosClient.post('/students', payload).then((r) => r.data),
  update: (id, payload) => axiosClient.put(`/students/${id}`, payload).then((r) => r.data),
  remove: (id) => axiosClient.delete(`/students/${id}`),
};
