
import api from "./api";

const BASE_URL = "/api/admin/reports";

export const adminReportService = {
    getPlacementSummary: async () => {
        const response = await api.get(`${BASE_URL}/placements`);
        return response.data;
    },

    getApplications: async () => {
        const response = await api.get(`${BASE_URL}/applications`);
        return response.data;
    },

    getDrives: async () => {
        const response = await api.get(`${BASE_URL}/drives`);
        return response.data;
    },

    downloadReport: async (type, format) => {
        return api.get(`${BASE_URL}/export/${type}/${format}`, {
            responseType: "blob",
        });
    },
};

export default adminReportService;
