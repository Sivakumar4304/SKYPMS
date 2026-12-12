
import api from "./api";

export const placementStatisticsService = {
    getStatistics: async () => {
        const response = await api.get("/statistics/placements");
        return response.data;
    },
};

export default placementStatisticsService;
