import axiosClient from './axiosClient';

export const facultyApi = {
  getAssignedClasses: () => axiosClient.get('/faculty/classes').then((r) => r.data),
  getClassStudents: (classId) => axiosClient.get(`/faculty/classes/${classId}/students`).then((r) => r.data),
};
