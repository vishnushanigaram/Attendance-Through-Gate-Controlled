import axiosClient from './axiosClient';

export const studentPortalApi = {
  getDashboard: () => axiosClient.get('/student/dashboard').then((r) => r.data),
  getHistory: (params) => axiosClient.get('/student/attendance', { params }).then((r) => r.data),
  getSummary: () => axiosClient.get('/student/attendance/summary').then((r) => r.data),
};

export const reportApi = {
  getDailyReport: (date) =>
    axiosClient.get('/reports/daily', { params: date ? { date } : {} }).then((r) => r.data),
  getClassReport: (classId) => axiosClient.get(`/reports/class/${classId}`).then((r) => r.data),
  getStudentReport: (studentId) => axiosClient.get(`/reports/student/${studentId}`).then((r) => r.data),
};
