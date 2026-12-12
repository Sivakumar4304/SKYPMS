package com.pms.backend.dto.request;

import com.pms.backend.enums.Gender;
import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UpdateStudentRequest {

    private String phoneNumber;

    private LocalDate dateOfBirth;

    private Gender gender;

    private List<String> skills;

    private String githubUrl;

    private String linkedinUrl;

    private String portfolioUrl;
}