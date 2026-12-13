import axiosClient from './axiosClient';

export const gateApi = {
  recordEntry: (payload) => axiosClient.post('/gate/entry', payload).then((r) => r.data),
  recordExit: (payload) => axiosClient.post('/gate/exit', payload).then((r) => r.data),
  getPresentStudents: (params) => axiosClient.get('/gate/present-students', { params }).then((r) => r.data),
  getExitedStudents: (params) => axiosClient.get('/gate/exited-students', { params }).then((r) => r.data),
  getHistory: (params) => axiosClient.get('/gate/history', { params }).then((r) => r.data),
  getStudentHistory: (studentCode, params) =>
    axiosClient.get(`/gate/student/${encodeURIComponent(studentCode)}/history`, { params }).then((r) => r.data),
  getDailyStats: (date) =>
    axiosClient.get('/gate/stats', { params: date ? { date } : {} }).then((r) => r.data),
};
