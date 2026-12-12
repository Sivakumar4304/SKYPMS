import api from "./api";

export const interviewService = {

    schedule: (data) =>
        api.post("/api/interviews", data),

    getById: (interviewId) =>
        api.get(`/api/interviews/${interviewId}`),

    getByStudent: (studentId) =>
        api.get(`/api/interviews/student/${studentId}`),

    getByDrive: (driveId) =>
        api.get(`/api/interviews/drive/${driveId}`),

    update: (interviewId, data) =>
        api.put(`/api/interviews/${interviewId}`, data),

    cancel: (interviewId) =>
        api.put(`/api/interviews/${interviewId}/cancel`),
};