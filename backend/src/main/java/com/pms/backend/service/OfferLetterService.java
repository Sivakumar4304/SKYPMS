
package com.pms.backend.service;

import com.pms.backend.dto.request.OfferLetterRequest;
import com.pms.backend.dto.request.OfferLetterReviewRequest;
import com.pms.backend.dto.response.OfferLetterResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface OfferLetterService {

    OfferLetterResponse submitOffer(
            OfferLetterRequest request,
            MultipartFile file
    );

    List<OfferLetterResponse> getMyOffers();

    OfferLetterResponse getMyOfferById(Long offerId);

    List<OfferLetterResponse> getAllOffers();

    OfferLetterResponse reviewOffer(
            Long offerId,
            OfferLetterReviewRequest request
    );
}
