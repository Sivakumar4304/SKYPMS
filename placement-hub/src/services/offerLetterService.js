
import api from "./api";

export const offerLetterService = {
    // Student submits an offer letter PDF
    submit: (formData) =>
        api.post("/api/offers", formData),

    // Student views their own offer letters
    getMyOffers: () =>
        api.get("/api/offers/my"),

    // Student views a specific offer letter
    getMyOfferById: (offerId) =>
        api.get(`/api/offers/my/${offerId}`),

    // Admin views all offer letters
    getAll: () =>
        api.get("/api/offers"),

    // Admin verifies or rejects an offer letter
    review: (offerId, data) =>
        api.patch(`/api/offers/${offerId}/review`, data),
};
