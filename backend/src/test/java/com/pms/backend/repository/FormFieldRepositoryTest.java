package com.pms.backend.repository;

import com.pms.backend.entity.*;
import com.pms.backend.enums.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class FormFieldRepositoryTest {

    @Autowired
    private FormFieldRepository formFieldRepository;

    @Autowired
    private FormRepository formRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private PlacementDriveRepository driveRepository;

    @Test
    void findByFormIdOrderByDisplayOrderTest() {

        Company company = companyRepository.save(
                Company.builder()
                        .name("Google")
                        .build()
        );

        PlacementDrive drive = driveRepository.save(
                PlacementDrive.builder()
                        .company(company)
                        .role("Java Developer")
                        .jobPackage("10 LPA")
                        .deadline(LocalDateTime.now().plusDays(10))
                        .eligibleBranches(List.of(Branch.AIML))
                        .build()
        );

        Form form = formRepository.save(
                Form.builder()
                        .title("Application Form")
                        .placementDrive(drive)
                        .build()
        );

        FormField field = formFieldRepository.save(
                FormField.builder()
                        .form(form)
                        .label("Full Name")
                        .fieldType(FieldType.TEXT)
                        .displayOrder(1)
                        .build()
        );

        List<FormField> result =
                formFieldRepository.findByFormIdOrderByDisplayOrder(
                        form.getId());

        assertEquals(1, result.size());
        assertEquals(field.getId(), result.get(0).getId());
    }
}