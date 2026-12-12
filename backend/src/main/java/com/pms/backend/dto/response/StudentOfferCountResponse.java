
package com.pms.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentOfferCountResponse {

    private Long studentId;
    private String rollNumber;
    private String branch;
    private long verifiedOffers;
}
