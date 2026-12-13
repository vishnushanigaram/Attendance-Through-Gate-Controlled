import axiosClient from './axiosClient';

export const academicApi = {
  getFaculty: () => axiosClient.get('/faculty').then((r) => r.data),
  createFaculty: (payload) => axiosClient.post('/faculty', payload).then((r) => r.data),
  getClasses: () => axiosClient.get('/classes').then((r) => r.data),
  createClass: (payload) => axiosClient.post('/classes', payload).then((r) => r.data),
  enrollStudent: (classId, studentId) => axiosClient.post(`/classes/${classId}/students/${studentId}`),
  getSubjects: (classId) =>
    axiosClient.get('/subjects', { params: classId ? { classId } : {} }).then((r) => r.data),
  createSubject: (payload) => axiosClient.post('/subjects', payload).then((r) => r.data),
  getAssignments: () => axiosClient.get('/assignments').then((r) => r.data),
  createAssignment: (payload) => axiosClient.post('/assignments', payload).then((r) => r.data),
};
