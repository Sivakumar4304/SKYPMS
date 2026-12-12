
package com.pms.backend.controller;

import com.pms.backend.dto.request.OfferLetterRequest;
import com.pms.backend.dto.request.OfferLetterReviewRequest;
import com.pms.backend.dto.response.OfferLetterResponse;
import com.pms.backend.service.OfferLetterService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/offers")
@RequiredArgsConstructor
public class OfferLetterController {

    private final OfferLetterService offerLetterService;

    // Student submits an offer letter PDF
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<OfferLetterResponse> submitOffer(
            @Valid @ModelAttribute OfferLetterRequest request,
            @RequestPart("file") MultipartFile file) {

        OfferLetterResponse response =
                offerLetterService.submitOffer(request, file);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Student views their own offer letters
    @GetMapping("/my")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<List<OfferLetterResponse>> getMyOffers() {
        return ResponseEntity.ok(offerLetterService.getMyOffers());
    }

    // Student views one of their own offer letters
    @GetMapping("/my/{id}")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<OfferLetterResponse> getMyOfferById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                offerLetterService.getMyOfferById(id));
    }

    // Admin views all offer letters
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<OfferLetterResponse>> getAllOffers() {
        return ResponseEntity.ok(offerLetterService.getAllOffers());
    }

    // Admin verifies or rejects an offer letter
    @PatchMapping("/{id}/review")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<OfferLetterResponse> reviewOffer(
            @PathVariable Long id,
            @Valid @RequestBody OfferLetterReviewRequest request) {

        return ResponseEntity.ok(
                offerLetterService.reviewOffer(id, request));
    }
}
