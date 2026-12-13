import axiosClient from './axiosClient';

export const attendanceApi = {
  submitSession: (payload) => axiosClient.post('/attendance/sessions', payload).then((r) => r.data),
  correctSession: (sessionId, payload) =>
    axiosClient.put(`/attendance/sessions/${sessionId}`, payload).then((r) => r.data),
  getSessions: (params) => axiosClient.get('/attendance/sessions', { params }).then((r) => r.data),
  getSessionById: (sessionId) => axiosClient.get(`/attendance/sessions/${sessionId}`).then((r) => r.data),
};
